package com.nttdata.bootcamp.credit.dto;

import com.nttdata.bootcamp.credit.model.CreditType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Datos para otorgar un crédito o tarjeta de crédito. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreditRequest {

  @NotBlank private String customerId;
  @NotNull private CreditType type;

  /** Monto del préstamo o línea de la tarjeta. */
  @NotNull
  @DecimalMin("0.01")
  private BigDecimal creditAmount;
}
