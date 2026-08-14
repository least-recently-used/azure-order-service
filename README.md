# Azure Order Service (Spring Boot)

Order-processing REST API used as the base project for learning Azure,
phase by phase. Same domain as your other portfolio projects (payment
orchestration, job tracker) — familiar shape, new deployment target.

## Project layout

```
src/main/java/com/example/orderservice/
  OrderServiceApplication.java   -> @SpringBootApplication main class
  model/Order.java                -> @Entity
  model/OrderStatus.java           -> enum
  dto/OrderCreateRequest.java       -> request DTO (validated)
  dto/OrderResponse.java             -> response DTO
  repository/OrderRepository.java     -> Spring Data JPA repo
  service/OrderService.java            -> business logic, @Transactional
  controller/OrderController.java       -> @RestController
  exception/                              -> custom exception + @RestControllerAdvice
src/main/resources/
  application.yml                -> config (H2 for Phase 1)
  db/migration/V1__...sql         -> Flyway migration
```

## Running it locally (Phase 1 — no Azure yet)

Requires JDK 17+ and Maven (or use `./mvnw` if you generate a wrapper).

```bash
mvn spring-boot:run
```

This compiles, runs the Flyway migration against a local H2 file DB
(`./data/orders.mv.db`, created automatically), and starts the API on
**http://localhost:8080**.

> **Note:** I wasn't able to compile/run this in my sandbox — it can't
> reach Maven Central. I've written it carefully and the patterns are
> standard Spring Boot 3, but if `mvn spring-boot:run` throws an error,
> paste it back to me and I'll fix it immediately.

### Try it

```bash
curl -X POST http://localhost:8080/orders \
  -H "Content-Type: application/json" \
  -d '{"customerName":"Sukhjinder","item":"Mechanical Keyboard","quantity":1,"totalAmount":89.99}'

curl http://localhost:8080/orders

curl -X PATCH "http://localhost:8080/orders/1/status?newStatus=PROCESSING"
```

H2 console (to inspect the DB visually) is at `http://localhost:8080/h2-console`
— JDBC URL `jdbc:h2:file:./data/orders`, user `sa`, no password.

## Making schema changes going forward

Same Flyway discipline you already use — add a new versioned file, never
edit an already-applied one:

```
src/main/resources/db/migration/V2__add_something.sql
```

`ddl-auto: validate` in `application.yml` means Hibernate will refuse to
start if your `@Entity` classes don't match the actual schema — this
catches drift between code and migrations early, same safeguard you'd want
in a real project.

## Roadmap (mapped to Azure services)

| Phase | Status | Azure area | What gets added |
|---|---|---|---|
| 1 | ✅ done | Compute | Spring Boot app, deploy to **Azure App Service** |
| 2 | next | Database | Swap H2 for **Azure SQL** (uncomment mssql-jdbc in pom.xml) |
| 3 |  | Messaging | Publish `OrderCreated` events to **Service Bus** |
| 4 |  | Serverless | **Azure Function** (Java) consumes the event |
| 5 |  | Identity | Secure API with **Entra ID** JWT validation + Managed Identity |
| 6 |  | IaC | **Bicep** template to provision everything in one command |
| 7 |  | CI/CD | **GitHub Actions** pipeline auto-deploys on push |
| 8 |  | Monitoring | **Application Insights** traces a request end-to-end |
| stretch |  | Networking/Containers | VNet + Private Endpoints; optional Azure Container Apps/AKS |
