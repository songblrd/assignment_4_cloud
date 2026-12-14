# Assignment 4: Production-Ready E-Commerce Microservices

## Run it

Only **Docker Desktop** is needed (no local JDK, Maven, Node or PostgreSQL).

From the project root (the folder containing `docker-compose.yml`):

```
docker compose up --build
```

- The **first build takes several minutes** (Maven and npm download dependencies inside Docker).
- **Wait about 2 minutes after the containers start** before opening the store. Services take 30-90 seconds to boot,
  and Eureka needs another ~30 seconds to list them. Until a service shows up at http://localhost:8761,
  the gateway answers 503 for it.
- Then open **http://localhost:3000**.

## Published ports

Only these ports are published to your machine. Every service is reachable only inside the Docker network, through the gateway.

| Port  | Component                          |
|-------|------------------------------------|
| 3000  | frontend (React storefront)        |
| 8080  | api-gateway (the only API entry point) |
| 8761  | discovery-server (Eureka dashboard) |
| 15672 | RabbitMQ management UI (guest / guest) |
| 5433  | PostgreSQL                         |

## Reset the databases

The databases are created and seeded from `db/init` only when the database volume is first created.
After changing anything in `db/init`, or to start over with fresh data:

```
docker compose down -v
docker compose up --build
```

## Architecture notes

- **One PostgreSQL container, one database per service:** `product_db`, `inventory_db`, `cart_db`, `order_db`,
  `notification_db`. Each service's connection string points only at its own database.
- **Gateway routes** (all found through Eureka with `lb://`):

  | Path | Service |
  |------|---------|
  | `/api/products/**` | product-service |
  | `/api/inventory/**` | inventory-service |
  | `/api/carts/**` | cart-service |
  | `/api/orders/**` | order-service |
  | `/api/notifications/**` | notification-service |

  CORS is configured once, in the gateway.
- **Resilience:** order-service's OpenFeign calls to product-service and inventory-service have timeouts
  (1 s connect / 2 s read) and Resilience4j circuit breakers. When a service is down, checkout fails fast with **503**.
  Out-of-stock (409) is not counted as a failure. Breaker state (CLOSED / OPEN / HALF_OPEN) is shown at
  order-service's `/actuator/health`.
- **Order event:** after saving, order-service publishes to exchange `orders.exchange` with routing key
  `order.created`; notification-service consumes from the durable queue `notifications.order-created`.
  **A multi-line checkout publishes one event per order**, so it creates one notification per order. Event body (JSON):

  ```json
  {
    "orderId": 1042,
    "productId": 3,
    "productName": "Gaming Mouse",
    "quantity": 2,
    "totalPrice": 119.98,
    "createdAt": "2026-12-13T22:40:00Z"
  }
  ```

## Team and ownership

| Part | Owner |
|------|-------|
| discovery-server (Eureka) | Marianne Moyo |
| api-gateway (routes, CORS) | Marianne Moyo |
| product-service (Eureka registration, own database) | Marianne Moyo |
| order-service (OpenFeign, timeouts, circuit breakers, health indicator, order event publishing) | Marianne, Stryfe |
| Database per service (`db/init`), docker-compose (healthchecks, start order, memory limits) | Marianne, Stryfe |
| inventory-service | Stryfe Vidmar |
| cart-service | Aaron Sieunarine |
| notification-service + RabbitMQ consumer | Stryfe + Marianne
| Notification bell in the storefront | Marianne + Aaron
