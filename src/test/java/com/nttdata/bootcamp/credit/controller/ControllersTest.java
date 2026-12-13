package com.nttdata.bootcamp.credit.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import com.nttdata.bootcamp.credit.dto.ChargeRequest;
import com.nttdata.bootcamp.credit.dto.CreditBalanceResponse;
import com.nttdata.bootcamp.credit.dto.CreditMovementResponse;
import com.nttdata.bootcamp.credit.dto.CreditProductReport;
import com.nttdata.bootcamp.credit.dto.CreditRequest;
import com.nttdata.bootcamp.credit.dto.CreditResponse;
import com.nttdata.bootcamp.credit.dto.CreditSummaryResponse;
import com.nttdata.bootcamp.credit.dto.CreditUpdateRequest;
import com.nttdata.bootcamp.credit.dto.PaymentRequest;
import com.nttdata.bootcamp.credit.exception.BusinessRuleException;
import com.nttdata.bootcamp.credit.exception.ResourceNotFoundException;
import com.nttdata.bootcamp.credit.model.CreditType;
import com.nttdata.bootcamp.credit.service.CreditOperationService;
import com.nttdata.bootcamp.credit.service.CreditReportService;
import com.nttdata.bootcamp.credit.service.CreditService;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.Single;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.reactive.server.WebTestClient;

@WebFluxTest(controllers = {CreditController.class, CreditReportController.class})
class ControllersTest {

  @Autowired private WebTestClient web;
  @MockBean private CreditService creditService;
  @MockBean private CreditOperationService operationService;
  @MockBean private CreditReportService reportService;

  private final CreditResponse card = CreditResponse.builder().id("c1").type(CreditType.CREDIT_CARD)
      .creditAmount(BigDecimal.TEN).outstandingBalance(BigDecimal.ZERO).build();
  private final CreditMovementResponse movement =
      CreditMovementResponse.builder().id("m1").amount(BigDecimal.ONE).build();

  private CreditRequest validRequest() {
    return CreditRequest.builder().customerId("p1").type(CreditType.CREDIT_CARD)
        .creditAmount(BigDecimal.TEN).build();
  }

  @Test
  void creditCrud() {
    when(creditService.findAll()).thenReturn(Flowable.just(card));
    when(creditService.findById("c1")).thenReturn(Single.just(card));
    when(creditService.findByCustomer("p1")).thenReturn(Flowable.just(card));
    when(creditService.getSummary("p1"))
        .thenReturn(Single.just(new CreditSummaryResponse("p1", true, false)));
    when(creditService.create(any(CreditRequest.class))).thenReturn(Single.just(card));
    when(creditService.update(eq("c1"), any(CreditUpdateRequest.class)))
        .thenReturn(Single.just(card));
    when(creditService.delete("c1")).thenReturn(Completable.complete());
    when(creditService.getBalance("c1")).thenReturn(Single.just(new CreditBalanceResponse(
        "N1", CreditType.CREDIT_CARD, BigDecimal.TEN, BigDecimal.ZERO, BigDecimal.TEN, null)));

    web.get().uri("/api/v1/credits").exchange().expectStatus().isOk();
    web.get().uri("/api/v1/credits/c1").exchange().expectStatus().isOk();
    web.get().uri("/api/v1/credits/customer/p1").exchange().expectStatus().isOk();
    web.get().uri("/api/v1/credits/customer/p1/summary").exchange().expectStatus().isOk()
        .expectBody().jsonPath("$.hasCreditCard").isEqualTo(true);
    web.post().uri("/api/v1/credits").bodyValue(validRequest()).exchange()
        .expectStatus().isCreated();
    web.put().uri("/api/v1/credits/c1").bodyValue(new CreditUpdateRequest()).exchange()
        .expectStatus().isOk();
    web.delete().uri("/api/v1/credits/c1").exchange().expectStatus().isNoContent();
    web.get().uri("/api/v1/credits/c1/balance").exchange().expectStatus().isOk();
  }

  @Test
  void operations() {
    when(operationService.findMovements("c1")).thenReturn(Flowable.just(movement));
    when(operationService.pay(eq("c1"), any(PaymentRequest.class)))
        .thenReturn(Single.just(movement));
    when(operationService.charge(eq("c1"), any(ChargeRequest.class)))
        .thenReturn(Single.error(new BusinessRuleException("sin línea")));

    web.get().uri("/api/v1/credits/c1/movements").exchange().expectStatus().isOk();
    web.post().uri("/api/v1/credits/c1/payments")
        .bodyValue(PaymentRequest.builder().amount(BigDecimal.ONE).build())
        .exchange().expectStatus().isCreated();
    web.post().uri("/api/v1/credits/c1/charges").bodyValue(new ChargeRequest(BigDecimal.ONE, "x"))
        .exchange().expectStatus().isEqualTo(422);
  }

  @Test
  void validationAndNotFound() {
    when(creditService.findById("x")).thenReturn(Single.error(new ResourceNotFoundException("x")));

    web.post().uri("/api/v1/credits").bodyValue(new CreditRequest()).exchange()
        .expectStatus().isBadRequest();
    web.get().uri("/api/v1/credits/x").exchange().expectStatus().isNotFound();
  }

  @Test
  void reports() {
    when(reportService.productReport(any(LocalDate.class), any(LocalDate.class)))
        .thenReturn(Flowable.just(new CreditProductReport(CreditType.CREDIT_CARD, 1, 1,
            BigDecimal.ZERO, BigDecimal.ONE, BigDecimal.ZERO)));
    when(operationService.lastCardMovements("c1")).thenReturn(Flowable.just(movement));

    web.get().uri("/api/v1/reports/credits/products?from=2026-12-01&to=2026-12-31")
        .exchange().expectStatus().isOk();
    web.get().uri("/api/v1/reports/credits/credit-cards/c1/last-movements")
        .exchange().expectStatus().isOk();
  }
}
