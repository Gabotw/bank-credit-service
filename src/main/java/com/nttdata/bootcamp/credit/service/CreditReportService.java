package com.nttdata.bootcamp.credit.service;

import com.nttdata.bootcamp.credit.dto.CreditProductReport;
import io.reactivex.rxjava3.core.Flowable;
import java.time.LocalDate;

/** Reportes de productos de crédito. */
public interface CreditReportService {

  /** Reporte general por producto en un intervalo de fechas (inclusive). */
  Flowable<CreditProductReport> productReport(LocalDate from, LocalDate to);
}
