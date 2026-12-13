package com.nttdata.bootcamp.credit.policy;

import com.nttdata.bootcamp.credit.client.CustomerInfo;
import com.nttdata.bootcamp.credit.exception.BusinessRuleException;
import com.nttdata.bootcamp.credit.model.Credit;
import com.nttdata.bootcamp.credit.model.CreditType;
import java.util.List;
import org.springframework.stereotype.Component;

/** Préstamo empresarial: solo empresas, se permiten varios. */
@Component
public class BusinessLoanPolicy implements CreditPolicy {

  @Override
  public CreditType type() {
    return CreditType.BUSINESS_LOAN;
  }

  @Override
  public void validateGranting(CustomerInfo customer, List<Credit> currentCredits) {
    if (!customer.isBusiness()) {
      throw new BusinessRuleException("El préstamo empresarial es solo para clientes empresariales");
    }
  }
}
