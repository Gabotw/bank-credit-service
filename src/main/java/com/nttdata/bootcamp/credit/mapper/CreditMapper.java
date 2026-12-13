package com.nttdata.bootcamp.credit.mapper;

import com.nttdata.bootcamp.credit.dto.CreditMovementResponse;
import com.nttdata.bootcamp.credit.dto.CreditResponse;
import com.nttdata.bootcamp.credit.model.Credit;
import com.nttdata.bootcamp.credit.model.CreditMovement;
import java.time.LocalDate;

/** Convierte entidades en respuestas de la API. */
public final class CreditMapper {

  private CreditMapper() {}

  /** Convierte un crédito en su respuesta, calculando disponible y vencimiento a la fecha dada. */
  public static CreditResponse toResponse(Credit credit, LocalDate today) {
    return CreditResponse.builder()
        .id(credit.getId())
        .creditNumber(credit.getCreditNumber())
        .customerId(credit.getCustomerId())
        .type(credit.getType())
        .creditAmount(credit.getCreditAmount())
        .outstandingBalance(credit.getOutstandingBalance())
        .availableCredit(credit.availableCredit())
        .dueDate(credit.getDueDate())
        .overdue(credit.isOverdue(today))
        .createdAt(credit.getCreatedAt())
        .build();
  }

  /** Convierte un movimiento en su respuesta. */
  public static CreditMovementResponse toResponse(CreditMovement movement) {
    return CreditMovementResponse.builder()
        .id(movement.getId())
        .creditId(movement.getCreditId())
        .type(movement.getType())
        .amount(movement.getAmount())
        .balanceAfter(movement.getBalanceAfter())
        .payerCustomerId(movement.getPayerCustomerId())
        .description(movement.getDescription())
        .createdAt(movement.getCreatedAt())
        .build();
  }
}
