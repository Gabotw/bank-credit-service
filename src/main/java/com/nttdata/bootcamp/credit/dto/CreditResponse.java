package com.nttdata.bootcamp.credit.dto;

import com.nttdata.bootcamp.credit.model.CreditType;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Crédito devuelto por la API. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreditResponse {

  private String id;
  private String creditNumber;
  private String customerId;
  private CreditType type;
  private BigDecimal creditAmount;
  private BigDecimal outstandingBalance;
  private BigDecimal availableCredit;
  private LocalDate dueDate;
  private boolean overdue;
  private LocalDateTime createdAt;
}
