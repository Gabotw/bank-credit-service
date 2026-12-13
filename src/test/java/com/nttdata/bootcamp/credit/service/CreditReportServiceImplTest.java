package com.nttdata.bootcamp.credit.service;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.nttdata.bootcamp.credit.exception.BusinessRuleException;
import com.nttdata.bootcamp.credit.model.Credit;
import com.nttdata.bootcamp.credit.model.CreditMovement;
import com.nttdata.bootcamp.credit.model.CreditMovementType;
import com.nttdata.bootcamp.credit.model.CreditType;
import com.nttdata.bootcamp.credit.repository.CreditMovementRepository;
import com.nttdata.bootcamp.credit.repository.CreditRepository;
import com.nttdata.bootcamp.credit.support.TestData;
import io.reactivex.rxjava3.core.Flowable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CreditReportServiceImplTest {

  @Mock private CreditRepository creditRepository;
  @Mock private CreditMovementRepository movementRepository;
  @InjectMocks private CreditReportServiceImpl service;

  private CreditMovement movement(String creditId, CreditMovementType type, String amount) {
    return CreditMovement.builder().creditId(creditId).type(type).amount(new BigDecimal(amount))
        .createdAt(LocalDateTime.of(2026, 12, 12, 10, 0)).build();
  }

  @Test
  void buildsReportPerProduct() {
    Credit loan = TestData.credit("1", "p1", CreditType.PERSONAL_LOAN, "1000", "800", null);
    Credit card = TestData.credit("2", "p1", CreditType.CREDIT_CARD, "500", "50", null);
    card.setCreatedAt(LocalDateTime.of(2026, 10, 1, 9, 0));
    when(creditRepository.findAll()).thenReturn(Flowable.just(loan, card));
    when(movementRepository.findByCreatedAtBetween(any(), any())).thenReturn(Flowable.just(
        movement("1", CreditMovementType.DISBURSEMENT, "1000"),
        movement("1", CreditMovementType.PAYMENT, "200"),
        movement("2", CreditMovementType.CHARGE, "50"),
        movement("zz", CreditMovementType.CHARGE, "999")));

    service.productReport(LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31))
        .test()
        .assertValueCount(3)
        .assertValueAt(0, r -> r.productsGranted() == 1 && r.movements() == 2
            && r.totalDisbursed().compareTo(new BigDecimal("1000")) == 0
            && r.totalPaid().compareTo(new BigDecimal("200")) == 0)
        .assertValueAt(1, r -> r.movements() == 0)
        .assertValueAt(2, r -> r.productsGranted() == 0
            && r.totalCharged().compareTo(new BigDecimal("50")) == 0);
  }

  @Test
  void rejectsInvertedDates() {
    service.productReport(LocalDate.of(2026, 12, 31), LocalDate.of(2026, 12, 1))
        .test()
        .assertError(BusinessRuleException.class);
  }
}
