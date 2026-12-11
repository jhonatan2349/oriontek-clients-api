# OrionTek Customer Management

API REST para gestionar los clientes de OrionTek, donde cada cliente puede tener **N direcciones**.

## Stack

Java 21 · Spring Boot 4.2 · PostgreSQL 17 · Flyway · Lombok · MapStruct · springdoc-openapi · Testcontainers · Docker

## Estructura

```
com.oriontek.customers
├── shared
│   ├── config          # OpenAPI
│   ├── exception       # Manejo global de errores
│   ├── logging         # requestId y log por request
│   └── response        # Respuestas comunes
└── customer
    ├── domain          # Customer, Address, CustomerRepository
    ├── application
    │   ├── command     # XxxCommand + XxxUseCase → modifican datos
    │   └── query       # XxxQuery + XxxUseCase  → solo lectura
    │       └── dto
    └── presentation    # Controllers y requests
```

## Decisiones de diseño

**CQRS a nivel de aplicación.** Cada operación es un `Command` o una `Query`, que son *records* inmutables solo con datos, y la ejecuta su propio `UseCase`.
- Los commands usan transacciones de escritura y devuelven como máximo el `id` creado.
- Las queries son de solo lectura y devuelven DTOs, nunca entidades.

**`Customer` es la raíz del agregado.** Las direcciones se crean, modifican y eliminan siempre a través de su cliente.

**Simplicidad intencional.** No se usa un mediador o bus de commands, ni arquitectura hexagonal, ni un modelo de lectura separado. Con un solo agregado y una sola base de datos, esas piezas agregan indirección sin aportar valor. Cada use case ya está aislado, así que se podrían incorporar más adelante sin cambiar la API.

**Integridad de datos.**
- El esquema lo controla Flyway (`ddl-auto: validate`).
- El email es único: se valida en el use case y además hay un *unique constraint* en la base, que cubre las solicitudes concurrentes.

## Logs

Cada request recibe un `requestId`, o reutiliza el del header `X-Request-Id` si viene en la solicitud. El `requestId`:
- aparece en todas las líneas de log de esa request;
- se devuelve en la respuesta;
- se incluye en el cuerpo de los errores.

Con ese id se encuentra en los logs todo lo que pasó en una request que falló.

| Nivel | Cuándo |
|---|---|
| `INFO` | Cada request (método, ruta, status, duración) y cada command ejecutado |
| `WARN` | Validaciones, recursos no encontrados y duplicados |
| `ERROR` | Errores inesperados, con stack trace |

```
INFO  [5dab…] CreateCustomerUseCase  : Customer created: customerId=9e24…, addresses=1
INFO  [5dab…] RequestLoggingFilter   : POST /api/v1/customers -> 201 (35 ms)
WARN  [92cb…] GlobalExceptionHandler : Validation failed on fields: [firstName, email]
```

## Cómo ejecutar

**Todo con Docker:**

```bash
docker compose up --build
```

**Base de datos en Docker y la API en local:**

```bash
docker compose up -d postgres
./mvnw spring-boot:run
```

Swagger UI: http://localhost:8080/swagger-ui.html

## Endpoints

| Método | Ruta | Descripción |
|---|---|---|
| `POST` | `/api/v1/customers` | Crear un cliente, con o sin direcciones |
| `GET` | `/api/v1/customers?page=&size=` | Listar clientes paginados |
| `GET` | `/api/v1/customers/{customerId}` | Obtener un cliente con sus direcciones |
| `PUT` | `/api/v1/customers/{customerId}` | Actualizar un cliente |
| `DELETE` | `/api/v1/customers/{customerId}` | Eliminar un cliente y sus direcciones |
| `POST` | `/api/v1/customers/{customerId}/addresses` | Agregar una dirección |
| `GET` | `/api/v1/customers/{customerId}/addresses` | Listar las direcciones de un cliente |
| `PUT` | `/api/v1/customers/{customerId}/addresses/{addressId}` | Actualizar una dirección |
| `DELETE` | `/api/v1/customers/{customerId}/addresses/{addressId}` | Eliminar una dirección |

```bash
curl -X POST http://localhost:8080/api/v1/customers \
  -H "Content-Type: application/json" \
  -d '{
    "firstName": "Juan",
    "lastName": "Pérez",
    "email": "juan.perez@example.com",
    "phone": "809-555-0101",
    "addresses": [
      { "street": "Av. Winston Churchill #25", "city": "Santo Domingo", "country": "República Dominicana" },
      { "street": "Calle del Sol #10", "city": "Santiago", "country": "República Dominicana" }
    ]
  }'
```

Los errores siguen el formato [Problem Details (RFC 9457)](https://www.rfc-editor.org/rfc/rfc9457):

```json
{
  "title": "Validación fallida",
  "status": 400,
  "detail": "Uno o más campos son inválidos",
  "errors": { "email": "debe ser una dirección de correo electrónico con formato correcto" },
  "requestId": "92cb4b6e-…"
}
```

## Tests

```bash
./mvnw verify
```

Son tests de integración de la API contra PostgreSQL real, levantado con Testcontainers. Requieren Docker.
