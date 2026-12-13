package com.nttdata.bootcamp.credit.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Consumo con tarjeta de crédito. */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChargeRequest {

  @NotNull
  @DecimalMin("0.01")
  private BigDecimal amount;

  /** Comercio o descripción del consumo. */
  private String description;
}
