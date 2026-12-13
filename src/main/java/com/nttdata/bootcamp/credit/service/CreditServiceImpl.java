package com.nttdata.bootcamp.credit.service;

import com.nttdata.bootcamp.credit.client.CustomerClient;
import com.nttdata.bootcamp.credit.client.CustomerInfo;
import com.nttdata.bootcamp.credit.config.CreditProperties;
import com.nttdata.bootcamp.credit.dto.CreditBalanceResponse;
import com.nttdata.bootcamp.credit.dto.CreditRequest;
import com.nttdata.bootcamp.credit.dto.CreditResponse;
import com.nttdata.bootcamp.credit.dto.CreditSummaryResponse;
import com.nttdata.bootcamp.credit.dto.CreditUpdateRequest;
import com.nttdata.bootcamp.credit.exception.BusinessRuleException;
import com.nttdata.bootcamp.credit.exception.ResourceNotFoundException;
import com.nttdata.bootcamp.credit.mapper.CreditMapper;
import com.nttdata.bootcamp.credit.model.Credit;
import com.nttdata.bootcamp.credit.model.CreditMovement;
import com.nttdata.bootcamp.credit.model.CreditMovementType;
import com.nttdata.bootcamp.credit.model.CreditType;
import com.nttdata.bootcamp.credit.policy.CreditPolicy;
import com.nttdata.bootcamp.credit.policy.CreditPolicyFactory;
import com.nttdata.bootcamp.credit.repository.CreditMovementRepository;
import com.nttdata.bootcamp.credit.repository.CreditRepository;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.Single;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/** Implementación reactiva (RxJava 3) de la gestión de créditos. */
@Slf4j
@Service
@RequiredArgsConstructor
public class CreditServiceImpl implements CreditService {

  private final CreditRepository creditRepository;
  private final CreditMovementRepository movementRepository;
  private final CustomerClient customerClient;
  private final CreditPolicyFactory policyFactory;
  private final CreditProperties properties;
  private final CreditNumberGenerator numberGenerator;
  private final Clock clock;

  @Override
  public Flowable<CreditResponse> findAll() {
    return creditRepository.findAll().map(this::toResponse);
  }

  @Override
  public Single<CreditResponse> findById(String id) {
    return findEntity(id).map(this::toResponse);
  }

  @Override
  public Flowable<CreditResponse> findByCustomer(String customerId) {
    return creditRepository.findByCustomerId(customerId).map(this::toResponse);
  }

  @Override
  public Single<CreditResponse> create(CreditRequest request) {
    CreditPolicy policy = policyFactory.get(request.getType());
    return customerClient
        .findById(request.getCustomerId())
        .flatMap(
            customer ->
                creditRepository
                    .findByCustomerId(customer.id())
                    .toList()
                    .map(credits -> buildCredit(request, customer, credits, policy)))
        .flatMap(creditRepository::save)
        .flatMap(saved -> registerDisbursement(saved).andThen(Single.just(saved)))
        .doOnSuccess(
            c -> log.info("Crédito otorgado {} tipo={} cliente={}", c.getCreditNumber(),
                c.getType(), c.getCustomerId()))
        .map(this::toResponse);
  }

  @Override
  public Single<CreditResponse> update(String id, CreditUpdateRequest request) {
    return findEntity(id)
        .map(credit -> applyUpdate(credit, request))
        .flatMap(creditRepository::save)
        .doOnSuccess(c -> log.info("Crédito actualizado {}", c.getCreditNumber()))
        .map(this::toResponse);
  }

  @Override
  public Completable delete(String id) {
    return findEntity(id)
        .flatMapCompletable(
            credit ->
                credit.getOutstandingBalance().signum() == 0
                    ? creditRepository.delete(credit)
                    : Completable.error(
                        new BusinessRuleException("No se puede eliminar un crédito con deuda")))
        .doOnComplete(() -> log.info("Crédito eliminado id={}", id));
  }

  @Override
  public Single<CreditBalanceResponse> getBalance(String id) {
    return findEntity(id)
        .map(
            c ->
                new CreditBalanceResponse(
                    c.getCreditNumber(),
                    c.getType(),
                    c.getCreditAmount(),
                    c.getOutstandingBalance(),
                    c.availableCredit(),
                    c.getDueDate()));
  }

  @Override
  public Single<CreditSummaryResponse> getSummary(String customerId) {
    LocalDate today = LocalDate.now(clock);
    return creditRepository
        .findByCustomerId(customerId)
        .toList()
        .map(
            credits ->
                new CreditSummaryResponse(
                    customerId,
                    credits.stream().anyMatch(c -> c.getType() == CreditType.CREDIT_CARD),
                    credits.stream().anyMatch(c -> c.isOverdue(today))));
  }

  private Credit buildCredit(
      CreditRequest request, CustomerInfo customer, List<Credit> credits, CreditPolicy policy) {
    LocalDate today = LocalDate.now(clock);
    if (credits.stream().anyMatch(c -> c.isOverdue(today))) {
      throw new BusinessRuleException(
          "El cliente tiene una deuda vencida y no puede adquirir nuevos productos");
    }
    policy.validateGranting(customer, credits);
    boolean isLoan = request.getType() != CreditType.CREDIT_CARD;
    return Credit.builder()
        .creditNumber(numberGenerator.next(request.getType()))
        .customerId(customer.id())
        .customerType(customer.type())
        .type(request.getType())
        .creditAmount(request.getCreditAmount())
        .outstandingBalance(isLoan ? request.getCreditAmount() : BigDecimal.ZERO)
        .dueDate(isLoan ? today.plusDays(properties.getPaymentTermDays()) : null)
        .createdAt(LocalDateTime.now(clock))
        .build();
  }

  private Credit applyUpdate(Credit credit, CreditUpdateRequest request) {
    Optional.ofNullable(request.getCreditAmount())
        .ifPresent(
            amount -> {
              if (credit.getType() != CreditType.CREDIT_CARD) {
                throw new BusinessRuleException("Solo se puede modificar la línea de una tarjeta");
              }
              if (amount.compareTo(credit.getOutstandingBalance()) < 0) {
                throw new BusinessRuleException("La nueva línea es menor que la deuda actual");
              }
              credit.setCreditAmount(amount);
            });
    Optional.ofNullable(request.getDueDate()).ifPresent(credit::setDueDate);
    return credit;
  }

  /** Los préstamos registran el desembolso como primer movimiento. */
  private Completable registerDisbursement(Credit credit) {
    if (credit.getType() == CreditType.CREDIT_CARD) {
      return Completable.complete();
    }
    CreditMovement disbursement =
        CreditMovement.builder()
            .creditId(credit.getId())
            .type(CreditMovementType.DISBURSEMENT)
            .amount(credit.getCreditAmount())
            .balanceAfter(credit.getOutstandingBalance())
            .description("Desembolso del préstamo")
            .createdAt(credit.getCreatedAt())
            .build();
    return movementRepository.save(disbursement).ignoreElement();
  }

  private Single<Credit> findEntity(String id) {
    return creditRepository
        .findById(id)
        .switchIfEmpty(Single.error(new ResourceNotFoundException("No existe el crédito " + id)));
  }

  private CreditResponse toResponse(Credit credit) {
    return CreditMapper.toResponse(credit, LocalDate.now(clock));
  }
}
