package com.nttdata.bootcamp.credit.policy;

import com.nttdata.bootcamp.credit.model.CreditType;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

/** Patrón Factory: entrega la estrategia de cada producto de crédito. */
@Component
public class CreditPolicyFactory {

  private final Map<CreditType, CreditPolicy> policies;

  /** Registra todas las estrategias disponibles (inyectadas por Spring). */
  public CreditPolicyFactory(List<CreditPolicy> policies) {
    this.policies =
        policies.stream()
            .collect(
                Collectors.toMap(
                    CreditPolicy::type,
                    Function.identity(),
                    (a, b) -> a,
                    () -> new EnumMap<>(CreditType.class)));
  }

  /** Devuelve la estrategia del producto. */
  public CreditPolicy get(CreditType type) {
    CreditPolicy policy = policies.get(type);
    if (policy == null) {
      throw new IllegalStateException("No hay reglas para el producto " + type);
    }
    return policy;
  }
}
