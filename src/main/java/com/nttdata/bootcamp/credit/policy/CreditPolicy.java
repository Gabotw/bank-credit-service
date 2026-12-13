package com.nttdata.bootcamp.credit.policy;

import com.nttdata.bootcamp.credit.client.CustomerInfo;
import com.nttdata.bootcamp.credit.model.Credit;
import com.nttdata.bootcamp.credit.model.CreditType;
import java.util.List;

/** Patrón Strategy: reglas de otorgamiento de cada producto de crédito. */
public interface CreditPolicy {

  /** Producto que atiende esta estrategia. */
  CreditType type();

  /** Valida si el cliente puede obtener el producto, dados los créditos que ya tiene. */
  void validateGranting(CustomerInfo customer, List<Credit> currentCredits);
}
