package com.nttdata.bootcamp.credit.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * Producto de crédito (colección credits): préstamo personal, empresarial o tarjeta de crédito.
 *
 * <p>Para préstamos, creditAmount es el monto prestado; para tarjetas, es la línea de crédito.
 */
@Document("credits")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Credit {

  @Id private String id;

  @Indexed(unique = true)
  private String creditNumber;

  private String customerId;
  private String customerType;
  private CreditType type;
  private BigDecimal creditAmount;
  private BigDecimal outstandingBalance;
  private LocalDate dueDate;
  private LocalDateTime createdAt;

  /** Deuda vencida: tiene saldo pendiente y la fecha de pago ya pasó. */
  public boolean isOverdue(LocalDate today) {
    return outstandingBalance != null
        && outstandingBalance.signum() > 0
        && dueDate != null
        && dueDate.isBefore(today);
  }

  /** Crédito disponible (solo tarjetas): línea menos lo consumido. */
  public BigDecimal availableCredit() {
    return type == CreditType.CREDIT_CARD
        ? creditAmount.subtract(outstandingBalance)
        : BigDecimal.ZERO;
  }
}
