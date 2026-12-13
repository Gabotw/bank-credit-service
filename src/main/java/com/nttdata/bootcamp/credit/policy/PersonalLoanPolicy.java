package com.nttdata.bootcamp.credit.policy;

import com.nttdata.bootcamp.credit.client.CustomerInfo;
import com.nttdata.bootcamp.credit.exception.BusinessRuleException;
import com.nttdata.bootcamp.credit.model.Credit;
import com.nttdata.bootcamp.credit.model.CreditType;
import java.util.List;
import org.springframework.stereotype.Component;

/** Préstamo personal: solo personas y un único préstamo por persona. */
@Component
public class PersonalLoanPolicy implements CreditPolicy {

  @Override
  public CreditType type() {
    return CreditType.PERSONAL_LOAN;
  }

  @Override
  public void validateGranting(CustomerInfo customer, List<Credit> currentCredits) {
    if (!customer.isPersonal()) {
      throw new BusinessRuleException("El préstamo personal es solo para clientes personales");
    }
    boolean alreadyHasOne =
        currentCredits.stream().anyMatch(c -> c.getType() == CreditType.PERSONAL_LOAN);
    if (alreadyHasOne) {
      throw new BusinessRuleException("Un cliente personal solo puede tener un crédito");
    }
  }
}
