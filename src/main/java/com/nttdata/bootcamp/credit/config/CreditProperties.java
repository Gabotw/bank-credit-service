package com.nttdata.bootcamp.credit.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/** Parámetros de créditos externalizados en el config-server (prefijo credit). */
@Data
@ConfigurationProperties(prefix = "credit")
public class CreditProperties {

  /** Días de plazo para pagar desde el desembolso o el primer consumo. */
  private int paymentTermDays = 30;
}
