package com.nttdata.bootcamp.credit.service;

import com.nttdata.bootcamp.credit.model.CreditType;
import java.security.SecureRandom;
import org.springframework.stereotype.Component;

/** Genera números de tarjeta (16 dígitos) y de préstamo (14 dígitos). */
@Component
public class CreditNumberGenerator {

  private final SecureRandom random = new SecureRandom();

  /** Genera un número según el tipo de producto. */
  public String next(CreditType type) {
    boolean card = type == CreditType.CREDIT_CARD;
    StringBuilder number = new StringBuilder(card ? "4557" : "50");
    random.ints(12, 0, 10).forEach(number::append);
    return number.toString();
  }
}
