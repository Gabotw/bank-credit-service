package com.nttdata.bootcamp.credit.dto;

/**
 * Resumen crediticio de un cliente, consumido por account-service.
 *
 * @param customerId id del cliente
 * @param hasCreditCard tiene al menos una tarjeta de crédito
 * @param hasOverdueDebt tiene alguna deuda vencida
 */
public record CreditSummaryResponse(
    String customerId, boolean hasCreditCard, boolean hasOverdueDebt) {}
