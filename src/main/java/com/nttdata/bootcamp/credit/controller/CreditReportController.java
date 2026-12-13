package com.nttdata.bootcamp.credit.controller;

import com.nttdata.bootcamp.credit.dto.CreditMovementResponse;
import com.nttdata.bootcamp.credit.dto.CreditProductReport;
import com.nttdata.bootcamp.credit.service.CreditOperationService;
import com.nttdata.bootcamp.credit.service.CreditReportService;
import io.reactivex.rxjava3.core.Flowable;
import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Reportes de productos de crédito. */
@RestController
@RequestMapping("/api/v1/reports/credits")
@RequiredArgsConstructor
public class CreditReportController {

  private final CreditReportService reportService;
  private final CreditOperationService operationService;

  /** Reporte general por producto entre dos fechas (formato yyyy-MM-dd). */
  @GetMapping("/products")
  public Flowable<CreditProductReport> productReport(
      @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
      @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
    return reportService.productReport(from, to);
  }

  /** Últimos 10 movimientos de una tarjeta de crédito. */
  @GetMapping("/credit-cards/{id}/last-movements")
  public Flowable<CreditMovementResponse> lastCardMovements(@PathVariable String id) {
    return operationService.lastCardMovements(id);
  }
}
