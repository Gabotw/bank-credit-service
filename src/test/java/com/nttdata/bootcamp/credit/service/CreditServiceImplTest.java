package com.nttdata.bootcamp.credit.service;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.nttdata.bootcamp.credit.client.CustomerClient;
import com.nttdata.bootcamp.credit.client.CustomerInfo;
import com.nttdata.bootcamp.credit.config.CreditProperties;
import com.nttdata.bootcamp.credit.dto.CreditRequest;
import com.nttdata.bootcamp.credit.dto.CreditUpdateRequest;
import com.nttdata.bootcamp.credit.exception.BusinessRuleException;
import com.nttdata.bootcamp.credit.exception.ResourceNotFoundException;
import com.nttdata.bootcamp.credit.model.Credit;
import com.nttdata.bootcamp.credit.model.CreditMovement;
import com.nttdata.bootcamp.credit.model.CreditType;
import com.nttdata.bootcamp.credit.repository.CreditMovementRepository;
import com.nttdata.bootcamp.credit.repository.CreditRepository;
import com.nttdata.bootcamp.credit.support.TestData;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.Maybe;
import io.reactivex.rxjava3.core.Single;
import java.math.BigDecimal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CreditServiceImplTest {

  @Mock private CreditRepository creditRepository;
  @Mock private CreditMovementRepository movementRepository;
  @Mock private CustomerClient customerClient;
  @Mock private CreditNumberGenerator numberGenerator;

  private CreditServiceImpl service;

  @BeforeEach
  void setUp() {
    service = new CreditServiceImpl(creditRepository, movementRepository, customerClient,
        TestData.policyFactory(), new CreditProperties(), numberGenerator, TestData.CLOCK);
    lenient().when(numberGenerator.next(any())).thenReturn("4557000000000001");
    lenient().when(creditRepository.save(any(Credit.class)))
        .thenAnswer(inv -> {
          Credit c = inv.getArgument(0, Credit.class);
          if (c.getId() == null) {
            c.setId("new");
          }
          return Single.just(c);
        });
    lenient().when(movementRepository.save(any(CreditMovement.class)))
        .thenAnswer(inv -> Single.just(inv.getArgument(0, CreditMovement.class)));
  }

  private void customer(String id, String type, Credit... credits) {
    when(customerClient.findById(id)).thenReturn(Single.just(new CustomerInfo(id, type, "STANDARD")));
    when(creditRepository.findByCustomerId(id)).thenReturn(Flowable.fromArray(credits));
  }

  private CreditRequest request(String customerId, CreditType type, String amount) {
    return CreditRequest.builder().customerId(customerId).type(type)
        .creditAmount(new BigDecimal(amount)).build();
  }

  @Test
  void grantsPersonalLoanWithDebtDueDateAndDisbursement() {
    customer("p1", "PERSONAL");

    service.create(request("p1", CreditType.PERSONAL_LOAN, "1000"))
        .test()
        .assertValue(c -> c.getOutstandingBalance().compareTo(new BigDecimal("1000")) == 0
            && TestData.TODAY.plusDays(30).equals(c.getDueDate()) && !c.isOverdue());
    verify(movementRepository).save(any(CreditMovement.class));
  }

  @Test
  void grantsCreditCardWithoutDebt() {
    customer("b1", "BUSINESS");

    service.create(request("b1", CreditType.CREDIT_CARD, "5000"))
        .test()
        .assertValue(c -> c.getOutstandingBalance().signum() == 0
            && c.getAvailableCredit().compareTo(new BigDecimal("5000")) == 0
            && c.getDueDate() == null);
    verify(movementRepository, never()).save(any(CreditMovement.class));
  }

  @Test
  void rejectsSecondPersonalLoan() {
    customer("p1", "PERSONAL",
        TestData.credit("1", "p1", CreditType.PERSONAL_LOAN, "100", "50", TestData.TODAY));

    service.create(request("p1", CreditType.PERSONAL_LOAN, "1000"))
        .test()
        .assertError(BusinessRuleException.class);
  }

  @Test
  void rejectsAnyProductWithOverdueDebt() {
    customer("b1", "BUSINESS",
        TestData.credit("1", "b1", CreditType.BUSINESS_LOAN, "100", "50",
            TestData.TODAY.minusDays(1)));

    service.create(request("b1", CreditType.CREDIT_CARD, "1000"))
        .test()
        .assertError(BusinessRuleException.class);
  }

  @Test
  void summaryDetectsCardAndOverdueDebt() {
    when(creditRepository.findByCustomerId("p1")).thenReturn(Flowable.just(
        TestData.credit("1", "p1", CreditType.CREDIT_CARD, "100", "0", null),
        TestData.credit("2", "p1", CreditType.PERSONAL_LOAN, "100", "10",
            TestData.TODAY.minusDays(3))));
    when(creditRepository.findByCustomerId("p2")).thenReturn(Flowable.empty());

    service.getSummary("p1").test().assertValue(s -> s.hasCreditCard() && s.hasOverdueDebt());
    service.getSummary("p2").test().assertValue(s -> !s.hasCreditCard() && !s.hasOverdueDebt());
  }

  @Test
  void findOperationsAndBalance() {
    Credit card = TestData.credit("1", "p1", CreditType.CREDIT_CARD, "1000", "300", null);
    when(creditRepository.findAll()).thenReturn(Flowable.just(card));
    when(creditRepository.findById("1")).thenReturn(Maybe.just(card));
    when(creditRepository.findById("x")).thenReturn(Maybe.empty());
    when(creditRepository.findByCustomerId("p1")).thenReturn(Flowable.just(card));

    service.findAll().test().assertValueCount(1);
    service.findById("1").test().assertValue(c -> "1".equals(c.getId()));
    service.findById("x").test().assertError(ResourceNotFoundException.class);
    service.findByCustomer("p1").test().assertValueCount(1);
    service.getBalance("1").test()
        .assertValue(b -> b.availableCredit().compareTo(new BigDecimal("700")) == 0);
  }

  @Test
  void updateCardLimitAndDueDate() {
    Credit card = TestData.credit("1", "p1", CreditType.CREDIT_CARD, "1000", "300", null);
    Credit loan = TestData.credit("2", "p1", CreditType.PERSONAL_LOAN, "1000", "300", null);
    when(creditRepository.findById("1")).thenReturn(Maybe.just(card));
    when(creditRepository.findById("2")).thenReturn(Maybe.just(loan));

    service.update("1", new CreditUpdateRequest(new BigDecimal("2000"), TestData.TODAY))
        .test()
        .assertValue(c -> c.getCreditAmount().compareTo(new BigDecimal("2000")) == 0);
    service.update("1", new CreditUpdateRequest(new BigDecimal("100"), null))
        .test()
        .assertError(BusinessRuleException.class);
    service.update("2", new CreditUpdateRequest(new BigDecimal("5000"), null))
        .test()
        .assertError(BusinessRuleException.class);
    service.update("2", new CreditUpdateRequest(null, TestData.TODAY.minusDays(1)))
        .test()
        .assertValue(c -> c.isOverdue());
  }

  @Test
  void deleteOnlyWithoutDebt() {
    Credit paid = TestData.credit("1", "p1", CreditType.CREDIT_CARD, "1000", "0", null);
    Credit withDebt = TestData.credit("2", "p1", CreditType.CREDIT_CARD, "1000", "5", null);
    when(creditRepository.findById("1")).thenReturn(Maybe.just(paid));
    when(creditRepository.findById("2")).thenReturn(Maybe.just(withDebt));
    when(creditRepository.delete(paid)).thenReturn(Completable.complete());

    service.delete("1").test().assertComplete();
    service.delete("2").test().assertError(BusinessRuleException.class);
  }
}
