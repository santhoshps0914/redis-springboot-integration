# Product Management API

A capstone REST API built with Java 25, Spring Boot 4.2.1, Spring MVC, Spring Data JPA, PostgreSQL, Lombok and Swagger UI.

## Prerequisites
- JDK 25
- Maven 3.9+
- Docker Desktop / Docker Engine with Compose

## Run locally

```bash
docker compose up -d
mvn clean spring-boot:run
```

API base URL: `http://localhost:8080/api/v1/products`  
Swagger UI: `http://localhost:8080/swagger-ui.html`  
OpenAPI JSON: `http://localhost:8080/v3/api-docs`

Stop the database: `docker compose down`  
Stop and remove database data: `docker compose down -v` (destructive).

## Endpoints

| Method | Endpoint | Description | Success |
|---|---|---|---|
| GET | `/api/v1/products` | List all products | 200 |
| GET | `/api/v1/products/{id}` | Get one product | 200 |
| POST | `/api/v1/products` | Create product | 201 |
| PUT | `/api/v1/products/{id}` | Replace all editable fields | 200 |
| PATCH | `/api/v1/products/{id}` | Update only supplied fields | 200 |
| DELETE | `/api/v1/products/{id}` | Delete product | 204 |

## Sample request

```json
{
  "sku": "LAP-001",
  "name": "Developer Laptop",
  "description": "16 GB RAM, 1 TB SSD",
  "price": 89999.00,
  "quantity": 12,
  "category": "Electronics"
}
```

PATCH example (only provided values are changed):

```json
{ "price": 84999.00, "quantity": 8 }
```

## Design notes
- UUID primary keys; SKU is unique.
- DTOs keep persistence entities out of the API contract.
- Bean Validation is applied to create and replace requests.
- PATCH accepts a JSON object containing only editable fields; unknown fields are rejected.
- Centralized exception handling returns consistent 400, 404 and 409 responses.
- `ddl-auto: update` is convenient for a learning project. Replace it with Flyway or Liquibase migrations before production.
- Credentials are local-development defaults. Use environment variables/secrets outside local development.

## Example cURL

Create:
```bash
curl -X POST http://localhost:8080/api/v1/products -H "Content-Type: application/json" -d '{"sku":"LAP-001","name":"Developer Laptop","description":"16 GB RAM","price":89999.00,"quantity":12,"category":"Electronics"}'
```

List:
```bash
curl http://localhost:8080/api/v1/products
```
