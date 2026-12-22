# Coding Rules

This document defines the unified writing standards for Voyra V1.0 backend and frontend code. It complements the module contracts and tech stack documents, and constrains how AI-assisted code generation handles structure, naming, persistence, exceptions, transactions, logging, and testing.

This document does not repeat high-risk business decisions. Rules for order idempotency, retry, compensation, cart cleanup, and cross-service data boundaries remain governed by the High Risk Logic document.

## Naming Conventions
- Class names use `PascalCase`; method names, variable names, and parameter names use `camelCase`.
- Constants use `UPPER_SNAKE_CASE`; package names are all lowercase.
- The package structure follows the flat `module.layer.feature` pattern, avoiding deep nesting.
- Boolean variables use readable forms such as `isXxx`, `hasXxx`, or `canXxx`.
- Layered classes use clear suffixes, for example `OrderController`, `OrderService`, `OrderMapper`, `OrderEntity`, `CreateOrderRequest`, `OrderResponse`.
- Data transfer objects use only the `Request` and `Response` suffixes; mixed suffixes such as `DTO`, `VO`, and `Param` are not used.
- Event classes use past-tense names, for example `PaymentSucceededEvent`, `OrderCreatedEvent`.
- Collection variables use plural forms, for example `cartItemIds`.
- Names should express a clear business meaning; vague names such as `data`, `info`, or `tempList` are avoided.
- No proprietary internal handbook is referenced; mainstream Java and Spring naming conventions are followed.

## Layering Responsibilities
- The Controller only receives requests, validates parameters, and returns results; it does not contain business logic.
- The Service holds the business logic and acts as the local transaction boundary.
- The Mapper only handles data access and does not contain business decisions.
- The Entity maps to the database table, the Request represents the input, and the Response represents the output; an Entity must not be returned directly to the frontend.
- Controllers must not call the Mapper directly, bypassing the Service.
- Reverse cross-layer dependencies are forbidden, such as a Mapper calling a Service.
- Cross-service data is obtained only through public APIs or event notifications; a service must not read another service's tables directly.
- Beans use constructor injection uniformly; `@Autowired` field injection is forbidden.
- Constructors are written explicitly by the developer, and dependency fields are declared as `private final`.
- Lombok is not introduced in V1.0, and annotations such as `@RequiredArgsConstructor` are not used to generate constructors.

## Object Conversion Rules
- Conversion between Entity, Request, and Response uses hand-written conversion methods or Spring's `BeanUtils`.
- No additional object-mapping framework such as MapStruct is introduced.
- Conversion logic is centralized in the Service or a dedicated converter component; field copying must not be stacked in the Controller.
- `BeanUtils.copyProperties` does not support direct collection conversion.
- List conversion iterates over the source collection, converts each item, and assembles the result, or uses a Stream mapping.
- `copyProperties` must not be called directly on a `List` object.

## MyBatis Coding Rules
- V1.0 uses native MyBatis.
- Simple and fixed CRUD may be written with annotations.
- Operations involving dynamic conditions, multi-table joins, or more complex SQL use XML.
- A single Mapper may contain both annotated methods and XML methods, but the implementation choice follows SQL complexity.
- Business parameters must be bound through the prepared-statement placeholder `#{}`.
- Concatenating business parameters through `${}` is forbidden.
- Query fields must be listed explicitly; `select *` is not used.
- Mapper interface method names and XML statement IDs stay consistent; repeated or unclear method names are avoided.
- Result mappings and field aliases correspond to entity fields, avoiding reliance on default database underscore-to-camel-case conversion.

## General Technical Constraints
- Spring Boot 3 standards are followed strictly. Java EE related packages must use the `jakarta.*` namespace, such as `jakarta.validation` and `jakarta.servlet`.
- The `javax.*` packages are strictly forbidden.
- Versions of persistence, validation, and web dependencies follow the Tech Stack document.

## Exception Handling
- Basic parameter validation uses Bean Validation, such as `@Valid`, `@NotBlank`, and `@NotNull`.
- Validation failures are converted to a unified response by the global exception handler.
- Expected business rule failures use the project's custom business exception, such as `BusinessException`.
- Missing resources use a dedicated resource-not-found exception mapped to the corresponding not-found response.
- Unexpected problems such as database exceptions and external service exceptions are handled as system exceptions and logged as `ERROR`.
- Empty `catch` blocks are forbidden.
- An exception must not be caught and swallowed without logging or handling.
- Fabricated default data must not be returned in business code to mask an exception.
- `IllegalArgumentException` is used only for programming-level invalid parameters, not as the unified exception for all business validation failures.

## Transaction Rules
- `public` methods that need local data consistency use `@Transactional`.
- `@Transactional` must explicitly specify `rollbackFor = Exception.class`, so both business exceptions and system exceptions trigger rollback.
- Transactions are not limited to order creation; they are also required when multiple local writes in the same service must succeed or fail together.
- Order header and line-item writes, and status updates together with related record writes, are placed in the same local transaction.
- Read-only query methods do not open a write transaction; complex queries may use `@Transactional(readOnly = true)` for optimization.
- Transaction methods stay short and contain only the necessary database operations.
- External operations such as Feign calls, HTTP requests, and AI API calls must not be wrapped in a long transaction.
- RabbitMQ publishing must not be assumed to be naturally atomic with a database write.
- The payment success event, order creation, and cart cleanup are cross-service flows and are not covered by a single local transaction.
- Cross-service consistency continues to follow the idempotency, limited retry, and failure-handling rules defined in High Risk Logic.
- Internal `this` calls to transaction methods within the same class are avoided, to prevent the Spring proxy from making the transaction ineffective.

## Cache Rules
- Follow `11-cache-strategy.md` for cache implementation. V1.0 must not introduce in-process local business caches such as Caffeine or Guava Cache. Regular business data must update MySQL first and then delete the cache; business code must not write updated values back to cache. Do not adopt multi-level caching, `@CachePut`, or tutorial-based cache patterns unless `11-cache-strategy.md` is updated and the change is confirmed.

## Logging Coding Rules
- Log levels, format, TraceId propagation, and sensitive information rules follow the Logging and Tracing document.
- Business code outputs logs only through the SLF4J facade.
- Log messages use placeholders instead of string concatenation.
- When logging an exception, the exception object must be passed as the last argument, for example `log.error("Message", e)`, to retain the full stack trace.
- Printing only `e.getMessage()` is forbidden; `e.printStackTrace()` and `System.out.println` must not be used to output information.
- High-frequency logs are not printed inside loops.
- Ordinary queries, page refreshes, and normal request entry and exit are not logged.
- Full request bodies, full event bodies, and large object snapshots are not printed.
- A unique constraint conflict is handled as an idempotent success and is not logged as `ERROR`.

## Feign and Messaging Rules
- The Feign interface exposes only the data contract needed across services and does not return another service's internal entities.
- Feign timeout and related configuration are managed centrally under Configuration Management and are not hard-coded in business code.
- A cross-service call failure aborts the current flow and logs `ERROR`.
- No fallback degradation or default-data fallback is added for cross-service calls.
- A message consumer only performs idempotency checks, business processing, and message acknowledgment.
- Consumption failures follow the message disposition rules finalized in High Risk Logic.
- No scheduled scan, automatic replay, or manual compensation flow is developed.

## Code Organization and Comments
- A single class has one responsibility; clearly different logic is split into separate classes.
- Method length stays controlled; multi-step business logic is split into private methods or independent components.
- Comments explain the design reason and constraints rather than repeating what the code already expresses.
- Large blocks of commented-out legacy code are not retained.
- Temporary outstanding issues are marked with an explicit `TODO`, stating the reason it remains to be handled.
- Business constants are extracted to named constants instead of scattered magic values.
- Static configuration, theme variables, and engineering configuration are stored according to the Configuration Management document.

## Testing Rules
- Core test scenarios are determined first by humans, then AI assists in generating test code.
- A second AI review may check whether the tests cover the agreed scenarios; humans finally confirm that the assertions are valid.
- Test class names use the `XxxTest` form.
- Test method names express the specific scenario, for example `createOrderShouldFailWhenPaymentIdAlreadyExists`.
- Test data is prepared inside the test and does not depend on the execution order of other tests.
- Tests do not depend on real payment channels or the real AI API; external dependencies are replaced with Mock or Stub.
- Priority is given to the core transaction chain and high-risk logic.
- High unit-test coverage is not required for ordinary page queries.
- AI-generated tests must be checked for assertion quality, avoiding tests with no assertions or tests that only verify that no exception is thrown.

## AI Coding Boundaries
- Generated code must follow the layering, naming, persistence, exception, transaction, logging, and testing rules in this document.
- When encountering idempotency, retry, compensation, cross-service table reads, message consumption failure handling, demo data reset, or sensitive log output, AI must stop and wait for human confirmation.
- AI must not add fallbacks, default data, compensation tasks, scheduled scans, or manual backends on its own.
- AI must not expand test scope, adjust business limits, or modify finalized data contracts on its own.
- When a requirement conflicts with a finalized document, the discrepancy must be reported first; after human confirmation, it is decided whether the implementation changes.

## API & Event General Specification
### HTTP API General Constraints
- All HTTP interfaces return a unified top-level response body containing code, message, data, and traceId.
- TraceId is returned within response payload for troubleshooting; follow tracing rules defined in `07-logging-tracing.md`.
- Date-time values use UTC ISO-8601 format; timestamps must not be passed as raw long milliseconds without agreed contract.
- Pagination follows uniform request-response field conventions for page number, page size, total count and page-total.
- Business error codes are defined within corresponding module contracts; avoid scattered hard-coded magic error numbers.
- Parameter validation failures, business exceptions, and system exceptions map to corresponding code and message via global exception handler.
- Frontend-facing entities must not expose internal database entity structures directly; use Request / Response DTO only.

### Event / MQ Message General Constraints
- Event class naming uses past-tense style as defined in naming conventions.
- Every event must contain traceId for linkage with original request.
- Event payload must not expose internal database entity; define dedicated event model classes.
- Modifications to event field structures count as public-contract changes and require human confirmation.

> Test method naming: both `should_return_xxx_when_yyy` and `xxxShouldYyyWhenZzz` patterns are acceptable, pick one consistently inside each test class.

## Database General Specification
### Naming & Field Conventions
- Database table names use snake_case, module-prefixed where appropriate.
- Every business table includes primary key id, created_at, updated_at. Logical deletion uses `deleted` flag instead of physically removing rows.
- Avoid overly broad nullable fields; define null-or-not-null semantics explicitly in module contract.
- Indexes: unique indexes are used to enforce idempotency and business uniqueness constraints; do not create redundant indexes.
- DDL scripts (table, column, index, constraint changes) are managed manually. V1.0 does not adopt Flyway or Liquibase.

### Change Safety Rules
- Any change to table structure, fields, indexes, constraints, or data semantics counts as high-risk modification.
- AI must stop implementation and request human confirmation before performing any database-schema related change.
- Schema changes are reviewed manually and executed manually against target environment; CI/CD pipeline will not apply DDL automatically.
- Never execute destructive DROP / ALTER statements against demo environment without manual pre-check and backup.

## Version Note
This document is the code writing standard for Voyra V1.0. Backend layering, object conversion, MyBatis implementation, general technical constraints, exception handling, local transactions, logging usage, Feign calls, message consumption, code organization, and testing all follow the rules defined in this document.