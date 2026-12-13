package com.nttdata.bootcamp.credit.dto;

import com.nttdata.bootcamp.credit.model.CreditType;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Saldo de un producto de crédito.
 *
 * @param creditNumber número del crédito o tarjeta
 * @param type tipo de producto
 * @param creditAmount monto prestado o línea de la tarjeta
 * @param outstandingBalance deuda pendiente
 * @param availableCredit crédito disponible (solo tarjetas)
 * @param dueDate próxima fecha de pago
 */
public record CreditBalanceResponse(
    String creditNumber,
    CreditType type,
    BigDecimal creditAmount,
    BigDecimal outstandingBalance,
    BigDecimal availableCredit,
    LocalDate dueDate) {}
