package com.nttdata.bootcamp.credit.policy;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.nttdata.bootcamp.credit.client.CustomerInfo;
import com.nttdata.bootcamp.credit.exception.BusinessRuleException;
import com.nttdata.bootcamp.credit.model.CreditType;
import com.nttdata.bootcamp.credit.support.TestData;
import java.util.List;
import org.junit.jupiter.api.Test;

class CreditPolicyTest {

  private final CreditPolicyFactory factory = TestData.policyFactory();
  private final CustomerInfo person = new CustomerInfo("p1", "PERSONAL", "STANDARD");
  private final CustomerInfo company = new CustomerInfo("b1", "BUSINESS", "STANDARD");

  @Test
  void personalLoanOnlyOncePerPerson() {
    CreditPolicy policy = factory.get(CreditType.PERSONAL_LOAN);
    assertThat(policy).isInstanceOf(PersonalLoanPolicy.class);
    policy.validateGranting(person, List.of());
    assertThatThrownBy(() -> policy.validateGranting(person,
        List.of(TestData.credit("1", "p1", CreditType.PERSONAL_LOAN, "100", "100", null))))
        .isInstanceOf(BusinessRuleException.class);
    assertThatThrownBy(() -> policy.validateGranting(company, List.of()))
        .isInstanceOf(BusinessRuleException.class);
  }

  @Test
  void businessLoanOnlyForCompaniesAndMultiple() {
    CreditPolicy policy = factory.get(CreditType.BUSINESS_LOAN);
    policy.validateGranting(company,
        List.of(TestData.credit("1", "b1", CreditType.BUSINESS_LOAN, "100", "100", null)));
    assertThatThrownBy(() -> policy.validateGranting(person, List.of()))
        .isInstanceOf(BusinessRuleException.class);
  }

  @Test
  void creditCardForEveryone() {
    CreditPolicy policy = factory.get(CreditType.CREDIT_CARD);
    policy.validateGranting(person, List.of());
    policy.validateGranting(company, List.of());
  }

  @Test
  void factoryFailsWhenPolicyIsMissing() {
    assertThatThrownBy(() -> new CreditPolicyFactory(List.of()).get(CreditType.CREDIT_CARD))
        .isInstanceOf(IllegalStateException.class);
  }
}
