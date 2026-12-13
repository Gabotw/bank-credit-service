package com.nttdata.bootcamp.credit.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

/** Movimiento de un crédito (colección credit_movements). */
@Document("credit_movements")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreditMovement {

  @Id private String id;
  private String creditId;
  private CreditMovementType type;
  private BigDecimal amount;
  private BigDecimal balanceAfter;

  /** Cliente que realizó el pago (puede ser un tercero). */
  private String payerCustomerId;

  private String description;
  private LocalDateTime createdAt;
}
