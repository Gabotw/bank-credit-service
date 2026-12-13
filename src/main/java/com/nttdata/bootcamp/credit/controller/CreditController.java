package com.nttdata.bootcamp.credit.controller;

import com.nttdata.bootcamp.credit.dto.ChargeRequest;
import com.nttdata.bootcamp.credit.dto.CreditBalanceResponse;
import com.nttdata.bootcamp.credit.dto.CreditMovementResponse;
import com.nttdata.bootcamp.credit.dto.CreditRequest;
import com.nttdata.bootcamp.credit.dto.CreditResponse;
import com.nttdata.bootcamp.credit.dto.CreditSummaryResponse;
import com.nttdata.bootcamp.credit.dto.CreditUpdateRequest;
import com.nttdata.bootcamp.credit.dto.PaymentRequest;
import com.nttdata.bootcamp.credit.service.CreditOperationService;
import com.nttdata.bootcamp.credit.service.CreditService;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.Single;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Endpoints REST reactivos (RxJava) de créditos y tarjetas de crédito. */
@RestController
@RequestMapping("/api/v1/credits")
@RequiredArgsConstructor
public class CreditController {

  private final CreditService creditService;
  private final CreditOperationService operationService;

  /** Lista todos los créditos. */
  @GetMapping
  public Flowable<CreditResponse> findAll() {
    return creditService.findAll();
  }

  /** Obtiene un crédito por id. */
  @GetMapping("/{id}")
  public Single<CreditResponse> findById(@PathVariable String id) {
    return creditService.findById(id);
  }

  /** Lista los créditos de un cliente. */
  @GetMapping("/customer/{customerId}")
  public Flowable<CreditResponse> findByCustomer(@PathVariable String customerId) {
    return creditService.findByCustomer(customerId);
  }

  /** Resumen crediticio del cliente (usado por account-service). */
  @GetMapping("/customer/{customerId}/summary")
  public Single<CreditSummaryResponse> summary(@PathVariable String customerId) {
    return creditService.getSummary(customerId);
  }

  /** Otorga un crédito o tarjeta. */
  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public Single<CreditResponse> create(@Valid @RequestBody CreditRequest request) {
    return creditService.create(request);
  }

  /** Actualiza la línea de la tarjeta y/o la fecha de pago. */
  @PutMapping("/{id}")
  public Single<CreditResponse> update(
      @PathVariable String id, @Valid @RequestBody CreditUpdateRequest request) {
    return creditService.update(id, request);
  }

  /** Elimina un crédito sin deuda. */
  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public Completable delete(@PathVariable String id) {
    return creditService.delete(id);
  }

  /** Saldo del producto. */
  @GetMapping("/{id}/balance")
  public Single<CreditBalanceResponse> balance(@PathVariable String id) {
    return creditService.getBalance(id);
  }

  /** Movimientos del producto. */
  @GetMapping("/{id}/movements")
  public Flowable<CreditMovementResponse> movements(@PathVariable String id) {
    return operationService.findMovements(id);
  }

  /** Paga el crédito (titular o tercero). */
  @PostMapping("/{id}/payments")
  @ResponseStatus(HttpStatus.CREATED)
  public Single<CreditMovementResponse> pay(
      @PathVariable String id, @Valid @RequestBody PaymentRequest request) {
    return operationService.pay(id, request);
  }

  /** Carga un consumo a la tarjeta de crédito. */
  @PostMapping("/{id}/charges")
  @ResponseStatus(HttpStatus.CREATED)
  public Single<CreditMovementResponse> charge(
      @PathVariable String id, @Valid @RequestBody ChargeRequest request) {
    return operationService.charge(id, request);
  }
}
