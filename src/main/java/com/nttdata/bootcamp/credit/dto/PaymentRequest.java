package com.nttdata.bootcamp.credit.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Pago de un crédito; el pagador puede ser el titular o un tercero. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentRequest {

  @NotNull
  @DecimalMin("0.01")
  private BigDecimal amount;

  /** Cliente que paga. Si se omite, se asume el titular. */
  private String payerCustomerId;
}
