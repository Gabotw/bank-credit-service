package com.nttdata.bootcamp.credit.service;

import com.nttdata.bootcamp.credit.dto.CreditBalanceResponse;
import com.nttdata.bootcamp.credit.dto.CreditRequest;
import com.nttdata.bootcamp.credit.dto.CreditResponse;
import com.nttdata.bootcamp.credit.dto.CreditSummaryResponse;
import com.nttdata.bootcamp.credit.dto.CreditUpdateRequest;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.Single;

/** Operaciones de negocio sobre productos de crédito. */
public interface CreditService {

  /** Lista todos los créditos. */
  Flowable<CreditResponse> findAll();

  /** Obtiene un crédito por id. */
  Single<CreditResponse> findById(String id);

  /** Lista los créditos de un cliente. */
  Flowable<CreditResponse> findByCustomer(String customerId);

  /** Otorga un crédito o tarjeta validando las reglas de negocio. */
  Single<CreditResponse> create(CreditRequest request);

  /** Actualiza la línea de la tarjeta y/o la fecha de pago. */
  Single<CreditResponse> update(String id, CreditUpdateRequest request);

  /** Elimina un crédito sin deuda pendiente. */
  Completable delete(String id);

  /** Consulta el saldo del producto. */
  Single<CreditBalanceResponse> getBalance(String id);

  /** Resumen crediticio del cliente: tarjeta de crédito y deuda vencida. */
  Single<CreditSummaryResponse> getSummary(String customerId);
}
