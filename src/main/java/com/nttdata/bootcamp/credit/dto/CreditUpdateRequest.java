package com.nttdata.bootcamp.credit.dto;

import jakarta.validation.constraints.DecimalMin;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Datos modificables: línea de la tarjeta y fecha de pago. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreditUpdateRequest {

  /** Nueva línea de crédito (solo tarjetas). */
  @DecimalMin("0.01")
  private BigDecimal creditAmount;

  /** Nueva fecha de pago. */
  private LocalDate dueDate;
}
