# credit-service

Productos de crédito (activos) con **Spring WebFlux + RxJava 3 + MongoDB** (base `credit_db`).

## Reglas de negocio
| Regla | Dónde |
|---|---|
| Préstamo personal: solo personas, uno por persona | `PersonalLoanPolicy` |
| Préstamo empresarial: solo empresas, varios por empresa | `BusinessLoanPolicy` |
| Tarjeta de crédito: personal o empresarial | `CreditCardPolicy` |
| Un cliente puede tener créditos sin tener cuentas | No se consulta account-service |
| Pagos de créditos, incluso por terceros (Parte III) | `CreditOperationServiceImpl` |
| Consumos con tarjeta según la línea disponible | `CreditOperationServiceImpl` |
| Deuda vencida (saldo > 0 y fecha de pago pasada) bloquea nuevos productos (Parte III) | `CreditServiceImpl` |

El plazo de pago (`credit.payment-term-days`) está externalizado en el `config-server`.

> Para simular una **deuda vencida** en la demo: `PUT /api/v1/credits/{id}` con
> `{"dueDate": "2026-11-01"}` sobre un crédito con deuda.

## Endpoints
| Método | Ruta | Descripción |
|---|---|---|
| GET/POST | `/api/v1/credits` | Listar / otorgar |
| GET/PUT/DELETE | `/api/v1/credits/{id}` | Obtener / línea y fecha de pago / eliminar |
| GET | `/api/v1/credits/customer/{customerId}` | Créditos del cliente |
| GET | `/api/v1/credits/customer/{customerId}/summary` | Tarjeta de crédito y deuda vencida (lo usa account-service) |
| GET | `/api/v1/credits/{id}/balance` | Saldo y crédito disponible |
| GET | `/api/v1/credits/{id}/movements` | Movimientos |
| POST | `/api/v1/credits/{id}/payments` | Pago (titular o tercero) |
| POST | `/api/v1/credits/{id}/charges` | Consumo con tarjeta |
| GET | `/api/v1/reports/credits/products?from=&to=` | Reporte por producto |
| GET | `/api/v1/reports/credits/credit-cards/{id}/last-movements` | Últimos 10 movimientos de la tarjeta |

Contrato OpenAPI: `src/main/resources/openapi/credit-api.yaml`

## Ejecutar
```bash
mvn spring-boot:run     # puerto 8083 (requiere config-server y eureka-server)
mvn clean verify        # tests + Jacoco + Checkstyle
```
