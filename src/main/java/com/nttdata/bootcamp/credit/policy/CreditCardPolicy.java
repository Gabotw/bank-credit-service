package com.nttdata.bootcamp.credit.policy;

import com.nttdata.bootcamp.credit.client.CustomerInfo;
import com.nttdata.bootcamp.credit.model.Credit;
import com.nttdata.bootcamp.credit.model.CreditType;
import java.util.List;
import org.springframework.stereotype.Component;

/** Tarjeta de crédito: disponible para clientes personales y empresariales. */
@Component
public class CreditCardPolicy implements CreditPolicy {

  @Override
  public CreditType type() {
    return CreditType.CREDIT_CARD;
  }

  @Override
  public void validateGranting(CustomerInfo customer, List<Credit> currentCredits) {
    // Sin restricciones adicionales por tipo de cliente.
  }
}
