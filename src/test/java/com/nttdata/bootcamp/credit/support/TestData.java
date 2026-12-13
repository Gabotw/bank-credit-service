package com.nttdata.bootcamp.credit.support;

import com.nttdata.bootcamp.credit.model.Credit;
import com.nttdata.bootcamp.credit.model.CreditType;
import com.nttdata.bootcamp.credit.policy.BusinessLoanPolicy;
import com.nttdata.bootcamp.credit.policy.CreditCardPolicy;
import com.nttdata.bootcamp.credit.policy.CreditPolicyFactory;
import com.nttdata.bootcamp.credit.policy.PersonalLoanPolicy;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;

/** Datos de prueba compartidos. */
public final class TestData {

  /** Reloj fijo: 15 de diciembre de 2026. */
  public static final Clock CLOCK =
      Clock.fixed(Instant.parse("2026-12-15T10:00:00Z"), ZoneOffset.UTC);
  public static final LocalDate TODAY = LocalDate.of(2026, 12, 15);

  private TestData() {}

  /** Fábrica con las tres estrategias reales. */
  public static CreditPolicyFactory policyFactory() {
    return new CreditPolicyFactory(
        List.of(new PersonalLoanPolicy(), new BusinessLoanPolicy(), new CreditCardPolicy()));
  }

  /** Crédito de prueba. */
  public static Credit credit(String id, String customerId, CreditType type, String amount,
      String debt, LocalDate dueDate) {
    return Credit.builder()
        .id(id)
        .creditNumber("N" + id)
        .customerId(customerId)
        .type(type)
        .creditAmount(new BigDecimal(amount))
        .outstandingBalance(new BigDecimal(debt))
        .dueDate(dueDate)
        .createdAt(LocalDateTime.of(2026, 12, 10, 9, 0))
        .build();
  }
}
