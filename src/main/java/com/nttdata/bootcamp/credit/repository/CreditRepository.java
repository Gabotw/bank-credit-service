package com.nttdata.bootcamp.credit.repository;

import com.nttdata.bootcamp.credit.model.Credit;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.Maybe;
import org.springframework.data.repository.reactive.RxJava3CrudRepository;
import org.springframework.stereotype.Repository;

/** Repositorio reactivo (RxJava 3) de créditos. Sin @Query: solo métodos derivados. */
@Repository
public interface CreditRepository extends RxJava3CrudRepository<Credit, String> {

  /** Créditos de un cliente. */
  Flowable<Credit> findByCustomerId(String customerId);

  /** Busca un crédito por su número. */
  Maybe<Credit> findByCreditNumber(String creditNumber);
}
