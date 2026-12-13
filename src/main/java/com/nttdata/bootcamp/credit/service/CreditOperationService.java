package com.nttdata.bootcamp.credit.service;

import com.nttdata.bootcamp.credit.dto.ChargeRequest;
import com.nttdata.bootcamp.credit.dto.CreditMovementResponse;
import com.nttdata.bootcamp.credit.dto.PaymentRequest;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.Single;

/** Operaciones sobre créditos: pagos, consumos y movimientos. */
public interface CreditOperationService {

  /** Paga un crédito (el pagador puede ser el titular o un tercero). */
  Single<CreditMovementResponse> pay(String creditId, PaymentRequest request);

  /** Carga un consumo a una tarjeta de crédito según su línea disponible. */
  Single<CreditMovementResponse> charge(String creditId, ChargeRequest request);

  /** Movimientos de un crédito, del más reciente al más antiguo. */
  Flowable<CreditMovementResponse> findMovements(String creditId);

  /** Últimos 10 movimientos de una tarjeta de crédito. */
  Flowable<CreditMovementResponse> lastCardMovements(String creditId);
}
