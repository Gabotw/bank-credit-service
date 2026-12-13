package com.nttdata.bootcamp.credit.repository;

import com.nttdata.bootcamp.credit.model.CreditMovement;
import io.reactivex.rxjava3.core.Flowable;
import java.time.LocalDateTime;
import org.springframework.data.repository.reactive.RxJava3CrudRepository;
import org.springframework.stereotype.Repository;

/** Repositorio reactivo (RxJava 3) de movimientos de crédito. */
@Repository
public interface CreditMovementRepository extends RxJava3CrudRepository<CreditMovement, String> {

  /** Movimientos de un crédito, del más reciente al más antiguo. */
  Flowable<CreditMovement> findByCreditIdOrderByCreatedAtDesc(String creditId);

  /** Movimientos en un rango de fechas (para reportes). */
  Flowable<CreditMovement> findByCreatedAtBetween(LocalDateTime from, LocalDateTime to);
}
