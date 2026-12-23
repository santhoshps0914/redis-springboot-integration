# Product Management API

A capstone REST API built with Java 25, Spring Boot 4.2.1, Spring MVC, Spring Data JPA, PostgreSQL, Redis Cache, Lombok, and Swagger UI.

## Tech Stack

- **Java:** 25
- **Framework:** Spring Boot 4.2.1
- **Persistence:** Spring Data JPA / Hibernate
- **Database:** PostgreSQL 16
- **Caching:** Redis 7
- **Documentation:** Swagger UI / OpenAPI
- **Build Tool:** Maven 3.9+
- **Containerization:** Docker Compose

## Prerequisites

- JDK 25
- Maven 3.9+
- Docker Desktop / Docker Engine with Compose

## Run locally

Start PostgreSQL and Redis:

```bash
docker compose up -d
```

Start the Spring Boot application:

```bash
mvn clean spring-boot:run
```

API base URL: http://localhost:8080/api/v1/products

Swagger UI: http://localhost:8080/swagger-ui.html

OpenAPI JSON: http://localhost:8080/v3/api-docs

## Docker Services

The application uses Docker Compose to run the following services:

| Service | Image | Port | Purpose |
|---|---|---|---|
| PostgreSQL | postgres:16-alpine | 5432 | Persistent relational database |
| Redis | redis:7-alpine | 6379 | In-memory caching service |

### Redis Configuration

Redis is used to cache frequently accessed product data and reduce repeated database queries.

- Product details are cached when retrieved by ID.
- Cached product responses are reused for subsequent requests.
- Cache entries have a configurable TTL of 10 minutes.
- Cache entries are evicted when products are created, updated, or deleted.
- Redis persistence is enabled through append-only mode and a Docker volume.

### Redis CLI

Connect to the Redis container:

```bash
docker exec -it product-management-redis redis-cli
```

Check Redis connectivity:

```redis
PING
```

Expected response:

```text
PONG
```

Inspect cached keys:

```redis
KEYS *
```

Clear the current Redis database:

```redis
FLUSHDB
```

Only clear the database if you no longer need its cached or other stored data.

## Docker Commands

Stop running containers:

```bash
docker compose stop
```

Stop and remove containers while preserving data volumes:

```bash
docker compose down
```

Stop and remove containers and volumes (destructive):

```bash
docker compose down -v
```

Check running containers:

```bash
docker ps
```

## Endpoints

| Method | Endpoint | Description | Success |
|---|---|---|---|
| GET | `/api/v1/products` | List all products | 200 |
| GET | `/api/v1/products/{id}` | Get one product | 200 |
| POST | `/api/v1/products` | Create product | 201 |
| PUT | `/api/v1/products/{id}` | Replace all editable fields | 200 |
| PATCH | `/api/v1/products/{id}` | Update only supplied fields | 200 |
| DELETE | `/api/v1/products/{id}` | Delete product | 204 |

## Sample Request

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
{
  "price": 84999.00,
  "quantity": 8
}
```

## Design Notes

- UUID primary keys; SKU is unique.
- DTOs keep persistence entities out of the API contract.
- Bean Validation is applied to create and replace requests.
- PATCH accepts a JSON object containing only editable fields; unknown fields are rejected.
- Centralized exception handling returns consistent 400, 404 and 409 responses.
- Redis caching reduces repeated database reads for frequently accessed product data.
- Cache invalidation is applied when product data changes.
- `ddl-auto: update` is convenient for a learning project. Replace it with Flyway or Liquibase migrations before production.
- Credentials are local-development defaults. Use environment variables/secrets outside local development.

## Example cURL

Create:

```bash
curl -X POST http://localhost:8080/api/v1/products \
  -H "Content-Type: application/json" \
  -d '{"sku":"LAP-001","name":"Developer Laptop","description":"16 GB RAM","price":89999.00,"quantity":12,"category":"Electronics"}'
```

List:

```bash
curl http://localhost:8080/api/v1/products
```