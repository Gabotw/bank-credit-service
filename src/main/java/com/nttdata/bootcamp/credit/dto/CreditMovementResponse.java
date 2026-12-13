package com.nttdata.bootcamp.credit.dto;

import com.nttdata.bootcamp.credit.model.CreditMovementType;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Movimiento de crédito devuelto por la API. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreditMovementResponse {

  private String id;
  private String creditId;
  private CreditMovementType type;
  private BigDecimal amount;
  private BigDecimal balanceAfter;
  private String payerCustomerId;
  private String description;
  private LocalDateTime createdAt;
}
