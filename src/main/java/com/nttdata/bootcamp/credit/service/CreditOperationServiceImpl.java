package com.nttdata.bootcamp.credit.service;

import com.nttdata.bootcamp.credit.client.CustomerClient;
import com.nttdata.bootcamp.credit.config.CreditProperties;
import com.nttdata.bootcamp.credit.dto.ChargeRequest;
import com.nttdata.bootcamp.credit.dto.CreditMovementResponse;
import com.nttdata.bootcamp.credit.dto.PaymentRequest;
import com.nttdata.bootcamp.credit.exception.BusinessRuleException;
import com.nttdata.bootcamp.credit.exception.ResourceNotFoundException;
import com.nttdata.bootcamp.credit.mapper.CreditMapper;
import com.nttdata.bootcamp.credit.model.Credit;
import com.nttdata.bootcamp.credit.model.CreditMovement;
import com.nttdata.bootcamp.credit.model.CreditMovementType;
import com.nttdata.bootcamp.credit.model.CreditType;
import com.nttdata.bootcamp.credit.repository.CreditMovementRepository;
import com.nttdata.bootcamp.credit.repository.CreditRepository;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.Single;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/** Implementación reactiva (RxJava 3) de pagos, consumos y movimientos de crédito. */
@Slf4j
@Service
@RequiredArgsConstructor
public class CreditOperationServiceImpl implements CreditOperationService {

  private static final int LAST_MOVEMENTS = 10;

  private final CreditRepository creditRepository;
  private final CreditMovementRepository movementRepository;
  private final CustomerClient customerClient;
  private final CreditProperties properties;
  private final Clock clock;

  @Override
  public Single<CreditMovementResponse> pay(String creditId, PaymentRequest request) {
    return findCredit(creditId)
        .flatMap(credit -> verifyPayer(credit, request).andThen(Single.just(credit)))
        .map(credit -> applyPayment(credit, request))
        .flatMap(this::persist)
        .doOnSuccess(
            m -> log.info("Pago de {} al crédito {} por {}", m.getPayerCustomerId(),
                creditId, m.getAmount()))
        .map(CreditMapper::toResponse);
  }

  @Override
  public Single<CreditMovementResponse> charge(String creditId, ChargeRequest request) {
    return findCredit(creditId)
        .map(credit -> applyCharge(credit, request))
        .flatMap(this::persist)
        .doOnSuccess(m -> log.info("Consumo en tarjeta {} por {}", creditId, m.getAmount()))
        .map(CreditMapper::toResponse);
  }

  @Override
  public Flowable<CreditMovementResponse> findMovements(String creditId) {
    return findCredit(creditId)
        .flatMapPublisher(c -> movementRepository.findByCreditIdOrderByCreatedAtDesc(c.getId()))
        .map(CreditMapper::toResponse);
  }

  @Override
  public Flowable<CreditMovementResponse> lastCardMovements(String creditId) {
    return findCredit(creditId)
        .flatMapPublisher(
            c ->
                c.getType() == CreditType.CREDIT_CARD
                    ? movementRepository.findByCreditIdOrderByCreatedAtDesc(c.getId())
                    : Flowable.<CreditMovement>error(
                        new BusinessRuleException("El producto no es una tarjeta de crédito")))
        .take(LAST_MOVEMENTS)
        .map(CreditMapper::toResponse);
  }

  /** Si paga un tercero, se valida que sea cliente del banco. */
  private Completable verifyPayer(Credit credit, PaymentRequest request) {
    String payer = request.getPayerCustomerId();
    if (payer == null || payer.equals(credit.getCustomerId())) {
      return Completable.complete();
    }
    return customerClient.findById(payer).ignoreElement();
  }

  private Movement applyPayment(Credit credit, PaymentRequest request) {
    BigDecimal debt = credit.getOutstandingBalance();
    if (debt.signum() == 0) {
      throw new BusinessRuleException("El crédito no tiene deuda pendiente");
    }
    if (request.getAmount().compareTo(debt) > 0) {
      throw new BusinessRuleException("El pago supera la deuda pendiente de " + debt);
    }
    BigDecimal newBalance = debt.subtract(request.getAmount());
    credit.setOutstandingBalance(newBalance);
    if (newBalance.signum() == 0) {
      credit.setDueDate(null);
    }
    String payer = Optional.ofNullable(request.getPayerCustomerId()).orElse(credit.getCustomerId());
    String description =
        payer.equals(credit.getCustomerId()) ? "Pago del titular" : "Pago de un tercero";
    return new Movement(credit, movement(credit, CreditMovementType.PAYMENT, request.getAmount(),
        payer, description));
  }

  private Movement applyCharge(Credit credit, ChargeRequest request) {
    LocalDate today = LocalDate.now(clock);
    if (credit.getType() != CreditType.CREDIT_CARD) {
      throw new BusinessRuleException("Solo se pueden cargar consumos a tarjetas de crédito");
    }
    if (credit.isOverdue(today)) {
      throw new BusinessRuleException("La tarjeta tiene deuda vencida");
    }
    if (request.getAmount().compareTo(credit.availableCredit()) > 0) {
      throw new BusinessRuleException(
          "El consumo supera el crédito disponible de " + credit.availableCredit());
    }
    credit.setOutstandingBalance(credit.getOutstandingBalance().add(request.getAmount()));
    if (credit.getDueDate() == null) {
      credit.setDueDate(today.plusDays(properties.getPaymentTermDays()));
    }
    return new Movement(credit, movement(credit, CreditMovementType.CHARGE, request.getAmount(),
        null, Optional.ofNullable(request.getDescription()).orElse("Consumo")));
  }

  private CreditMovement movement(
      Credit credit, CreditMovementType type, BigDecimal amount, String payer,
      String description) {
    return CreditMovement.builder()
        .creditId(credit.getId())
        .type(type)
        .amount(amount)
        .balanceAfter(credit.getOutstandingBalance())
        .payerCustomerId(payer)
        .description(description)
        .createdAt(LocalDateTime.now(clock))
        .build();
  }

  /** Guarda el crédito actualizado y luego su movimiento. */
  private Single<CreditMovement> persist(Movement result) {
    return creditRepository
        .save(result.credit())
        .flatMap(saved -> movementRepository.save(result.movement()));
  }

  private Single<Credit> findCredit(String id) {
    return creditRepository
        .findById(id)
        .switchIfEmpty(Single.error(new ResourceNotFoundException("No existe el crédito " + id)));
  }

  /** Crédito actualizado junto con el movimiento que lo modificó. */
  private record Movement(Credit credit, CreditMovement movement) {}
}
