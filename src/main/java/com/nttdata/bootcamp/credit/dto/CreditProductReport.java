package com.nttdata.bootcamp.credit.dto;

import com.nttdata.bootcamp.credit.model.CreditType;
import java.math.BigDecimal;

/**
 * Reporte general de un producto de crédito en un intervalo de fechas.
 *
 * @param product tipo de producto
 * @param productsGranted productos otorgados en el intervalo
 * @param movements cantidad de movimientos
 * @param totalDisbursed total desembolsado (préstamos)
 * @param totalCharged total consumido (tarjetas)
 * @param totalPaid total pagado
 */
public record CreditProductReport(
    CreditType product,
    long productsGranted,
    long movements,
    BigDecimal totalDisbursed,
    BigDecimal totalCharged,
    BigDecimal totalPaid) {}
