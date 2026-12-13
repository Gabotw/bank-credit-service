package com.nttdata.bootcamp.credit.service;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

import com.nttdata.bootcamp.credit.client.CustomerClient;
import com.nttdata.bootcamp.credit.client.CustomerInfo;
import com.nttdata.bootcamp.credit.config.CreditProperties;
import com.nttdata.bootcamp.credit.dto.ChargeRequest;
import com.nttdata.bootcamp.credit.dto.PaymentRequest;
import com.nttdata.bootcamp.credit.exception.BusinessRuleException;
import com.nttdata.bootcamp.credit.exception.ResourceNotFoundException;
import com.nttdata.bootcamp.credit.model.Credit;
import com.nttdata.bootcamp.credit.model.CreditMovement;
import com.nttdata.bootcamp.credit.model.CreditMovementType;
import com.nttdata.bootcamp.credit.model.CreditType;
import com.nttdata.bootcamp.credit.repository.CreditMovementRepository;
import com.nttdata.bootcamp.credit.repository.CreditRepository;
import com.nttdata.bootcamp.credit.support.TestData;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.Maybe;
import io.reactivex.rxjava3.core.Single;
import java.math.BigDecimal;
import java.util.stream.IntStream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CreditOperationServiceImplTest {

  @Mock private CreditRepository creditRepository;
  @Mock private CreditMovementRepository movementRepository;
  @Mock private CustomerClient customerClient;

  private CreditOperationServiceImpl service;

  @BeforeEach
  void setUp() {
    service = new CreditOperationServiceImpl(creditRepository, movementRepository, customerClient,
        new CreditProperties(), TestData.CLOCK);
    lenient().when(creditRepository.save(any(Credit.class)))
        .thenAnswer(inv -> Single.just(inv.getArgument(0, Credit.class)));
    lenient().when(movementRepository.save(any(CreditMovement.class)))
        .thenAnswer(inv -> Single.just(inv.getArgument(0, CreditMovement.class)));
  }

  private Credit stub(Credit credit) {
    lenient().when(creditRepository.findById(credit.getId())).thenReturn(Maybe.just(credit));
    return credit;
  }

  @Test
  void ownerPaysLoan() {
    stub(TestData.credit("1", "p1", CreditType.PERSONAL_LOAN, "1000", "1000", TestData.TODAY));

    service.pay("1", PaymentRequest.builder().amount(new BigDecimal("400")).build())
        .test()
        .assertValue(m -> m.getBalanceAfter().compareTo(new BigDecimal("600")) == 0
            && "p1".equals(m.getPayerCustomerId()) && m.getType() == CreditMovementType.PAYMENT);
  }

  @Test
  void thirdPartyPaysAndFullPaymentClearsDueDate() {
    Credit loan = stub(TestData.credit("1", "p1", CreditType.PERSONAL_LOAN, "1000", "100",
        TestData.TODAY));
    when(customerClient.findById("p2"))
        .thenReturn(Single.just(new CustomerInfo("p2", "PERSONAL", "STANDARD")));

    service.pay("1", PaymentRequest.builder().amount(new BigDecimal("100")).payerCustomerId("p2")
            .build())
        .test()
        .assertValue(m -> "p2".equals(m.getPayerCustomerId()) && m.getBalanceAfter().signum() == 0);
    org.assertj.core.api.Assertions.assertThat(loan.getDueDate()).isNull();
  }

  @Test
  void paymentValidations() {
    stub(TestData.credit("1", "p1", CreditType.PERSONAL_LOAN, "1000", "100", TestData.TODAY));
    stub(TestData.credit("2", "p1", CreditType.CREDIT_CARD, "1000", "0", null));
    when(creditRepository.findById("x")).thenReturn(Maybe.empty());

    service.pay("1", PaymentRequest.builder().amount(new BigDecimal("500")).build())
        .test().assertError(BusinessRuleException.class);
    service.pay("2", PaymentRequest.builder().amount(BigDecimal.ONE).build())
        .test().assertError(BusinessRuleException.class);
    service.pay("x", PaymentRequest.builder().amount(BigDecimal.ONE).build())
        .test().assertError(ResourceNotFoundException.class);
  }

  @Test
  void chargeSetsDueDateAndRespectsLimit() {
    stub(TestData.credit("1", "p1", CreditType.CREDIT_CARD, "1000", "0", null));

    service.charge("1", new ChargeRequest(new BigDecimal("300"), "Supermercado"))
        .test()
        .assertValue(m -> m.getBalanceAfter().compareTo(new BigDecimal("300")) == 0
            && "Supermercado".equals(m.getDescription()));
    service.charge("1", new ChargeRequest(new BigDecimal("800"), null))
        .test()
        .assertError(BusinessRuleException.class);
  }

  @Test
  void chargeRejectedForLoansAndOverdueCards() {
    stub(TestData.credit("1", "p1", CreditType.PERSONAL_LOAN, "1000", "100", TestData.TODAY));
    stub(TestData.credit("2", "p1", CreditType.CREDIT_CARD, "1000", "100",
        TestData.TODAY.minusDays(1)));

    service.charge("1", new ChargeRequest(BigDecimal.ONE, null))
        .test().assertError(BusinessRuleException.class);
    service.charge("2", new ChargeRequest(BigDecimal.ONE, null))
        .test().assertError(BusinessRuleException.class);
  }

  @Test
  void movementsAndLastTenCardMovements() {
    stub(TestData.credit("1", "p1", CreditType.CREDIT_CARD, "1000", "0", null));
    stub(TestData.credit("2", "p1", CreditType.PERSONAL_LOAN, "1000", "0", null));
    CreditMovement[] twelve = IntStream.range(0, 12)
        .mapToObj(i -> CreditMovement.builder().id("m" + i).creditId("1")
            .type(CreditMovementType.CHARGE).amount(BigDecimal.ONE).build())
        .toArray(CreditMovement[]::new);
    when(movementRepository.findByCreditIdOrderByCreatedAtDesc("1"))
        .thenAnswer(inv -> Flowable.fromArray(twelve));

    service.findMovements("1").test().assertValueCount(12);
    service.lastCardMovements("1").test().assertValueCount(10);
    service.lastCardMovements("2").test().assertError(BusinessRuleException.class);
  }
}
