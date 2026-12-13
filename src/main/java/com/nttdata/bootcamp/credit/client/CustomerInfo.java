package com.nttdata.bootcamp.credit.client;

/**
 * Datos del cliente que necesita credit-service (obtenidos de customer-service).
 *
 * @param id id del cliente
 * @param type PERSONAL o BUSINESS
 * @param profile STANDARD, VIP o PYME
 */
public record CustomerInfo(String id, String type, String profile) {

  /** Indica si es un cliente personal. */
  public boolean isPersonal() {
    return "PERSONAL".equals(type);
  }

  /** Indica si es un cliente empresarial. */
  public boolean isBusiness() {
    return "BUSINESS".equals(type);
  }
}
