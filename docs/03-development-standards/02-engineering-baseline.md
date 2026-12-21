# Engineering Baseline

## Purpose and Scope

This document defines the engineering validation baseline for Voyra V1.0 during human-led development with AI assistance. It applies to backend and frontend development, unit tests, integration tests, API self-testing, end-to-end verification, and pre-commit checks.

This document mainly defines:

- Test scope and risk classification.
- Test layers and the boundaries for using mocks and real databases.
- Backend and frontend testing tools.
- Test naming and organization.
- AI verification permission levels.
- The responsibilities of the local, cloud server, and final deployment environments.
- CI, pre-commit, and pre-merge verification requirements.
- Test data management and cleanup requirements.

This document does not repeat rules defined in other authoritative documents.

## Authoritative Sources

- docs/02-architecture/07-logging-tracing.md: logging, TraceId, MDC, and tracing.
- docs/02-architecture/08-high-risk-logic.md: idempotency, retry, high-risk logic, and failure-handling boundaries.
- docs/02-architecture/09-coding-rules.md: naming, layering, exceptions, transactions, Feign, and coding constraints.
- docs/02-architecture/10-ci-cd-deployment.md: CI/CD, images, and deployment rules.
- docs/02-architecture/11-cache-strategy.md: cache keys, serialization, and cache consistency.
- docs/03-development-standards/01-ai-coding-guidelines.md: AI behavior constraints and permission boundaries.
- docs/03-development-standards/03-business-rule-standards.md: how business rules are written and where they belong.
- docs/03-development-standards/04-ai-collaboration-workflow.md: collaboration between solo development and AI.
- AGENTS.md: project entry point, hard-constraint summary, and document index.

This document is the authoritative source for AI test and verification permission levels. `01-ai-coding-guidelines.md` defines what AI may and may not modify. `04-ai-collaboration-workflow.md` defines how humans and AI collaborate at each task stage. `AGENTS.md` contains only a key constraint summary and document index; it does not repeat detailed rules.

## Environment Responsibilities

### Local Development Environment

The local environment is responsible for:

- Single-module development.
- Fast unit tests.
- Tests for affected modules.
- Necessary Mapper tests against a real MySQL database.
- A small number of basic API checks.

Locally, start only the current module and its minimum dependencies. Do not start all microservices, all middleware, and the complete test suite by default.

Mock tests themselves usually do not significantly increase resource usage. The main load comes from running multiple Spring Boot JVMs, MySQL, Redis, RabbitMQ, the frontend development server, the IDE, AI tools, and test processes at the same time.

### Cloud Server

The cloud server is responsible for:

- Starting all services and middleware.
- Cross-service integration testing.
- Full testing.
- Core transaction-flow verification.
- Failure-scenario verification.

On a low-spec server, limit the memory allocated to each JVM and to MySQL, Redis, and RabbitMQ. The server must use an independent test database. The security group should open only the required ports, and middleware must not be exposed directly to the public network.

### Final Deployment Environment

The final deployment environment is responsible only for:

- Deploying a version that has already passed verification.
- Running post-deployment smoke tests.

Do not perform repeated debugging or large-scale testing in the final deployment environment.

## Test Scope

V1.0 does not require an independent test for every new Service method, but core logic must not remain unverified. Test intensity is determined by risk.

### Risk Categories That Must Be Covered

The core logic in the following risk categories must cover normal scenarios, illegal states, dependency failures, and key boundaries. The writing, numbering, ownership, and change standards for business rules are defined in `03-business-rule-standards.md`. Specific business rules are defined in the corresponding module contracts. The items in parentheses are examples only.

- Payment and order consistency: for example, order creation after successful payment, ensuring the same payment result creates an order only once, and order-creation failure.
- Idempotency and repeated consumption: for example, unique-index conflicts and repeated message consumption.
- Cart business constraints: for example, cart capacity limits, invalid cart-item handling, and cart-cleanup failure.
- Cross-service dependency failure: for example, an unavailable product snapshot and interruption when a cross-service call fails.
- Cache and database consistency: for example, consistency behavior after cache updates.

### Ordinary Logic

Ordinary queries, simple field assembly, parameter passing, pure getters, and simple conversions may be verified through compilation, existing tests, or basic API checks.

If such logic later develops complex branches, it must be upgraded to mandatory testing.

### Incremental Changes

When modifying existing business behavior, add or update tests at the same time. Do not change the code while leaving assertions that no longer match the intended behavior.

When a test fails, first determine whether it is a code error, a test error, or a changed requirement. Do not modify assertions merely to make the test pass.

### Coverage

V1.0 does not set a mandatory numeric coverage target. Coverage is only a reference and must not be increased by adding meaningless assertions.

## Test Layers

### Unit Tests

For the backend, use JUnit 5 and Mockito to mock Mapper, Feign, Redis, RabbitMQ, and other dependencies. Verify:

- Business branches.
- Parameter validation.
- Exception propagation.
- Whether execution stops after a failure.

For the frontend, use Vitest to test utility functions, state-management logic, and key interaction branches.

### Integration Tests

Mapper behavior, SQL, transaction rollback, and unique-index conflicts must be verified against a real MySQL database. Mocks cannot truly verify these behaviors.

Local integration tests should prefer an independent local MySQL test database. CI uses a GitHub Actions MySQL service container to run Mapper integration tests directly related to the current change.

If the service container fails to start or times out, mark the PR as blocked. Run the related integration tests locally or on the cloud server, and record the failure reason and supplementary result in the PR.

Testcontainers is a later option for standardizing database versions or simplifying management of multiple databases. It is not mandatory in V1.0.

### End-to-End Verification

End-to-end verification runs on the cloud server and covers:

- Product browsing.
- Adding items to the cart.
- Checkout.
- Successful payment.
- Order creation.
- Read-only order viewing.

It also verifies failure scenarios such as repeated payment, order-creation failure, and cart-cleanup failure.

API testing is not defined as a separate mandatory layer. Basic API calls serve as module-verification methods, while the core transaction flow is included in end-to-end verification.

## Frontend Test Scope

V1.0 frontend tests include:

- Utility functions.
- State-management logic.
- Key interaction branches.
- Necessary component-rendering behavior.

Use React Testing Library for key components as needed. Ordinary presentational components are not required to have component tests.

V1.0 does not introduce Playwright or Cypress and does not require complete E2E testing. The core transaction flow is covered by cloud-server end-to-end verification, followed by post-deployment smoke tests.

Basic frontend verification includes:

- TypeScript type checking.
- Build.
- Vitest.
- Necessary basic page checks.

After modifying a read-only frontend query page, AI may start the frontend development server and check whether the page renders correctly, handles empty data, and handles invalid parameters. If the page depends on a read-only backend API, AI may start the current backend module and its minimum dependencies for joint debugging, but it must not modify or bypass the API contract.

For state-changing operation entries on a page, such as delete, submit, or payment, AI only verifies that the entry renders correctly and does not trigger the actual call. Changes involving cart, checkout, order, or other state-changing behavior must be upgraded to L3 or L4, and the actual business result must be reviewed by a human.

## Test Naming and Organization

### Backend

- Place test classes under `src/test/java`.
- Keep the same package structure as the main code.
- Use `XxxTest` for class names.
- Use `should_return_xxx_when_yyy` for test method names.
- Each test method should express one clear behavior.

### Frontend

- Use `xxx.test.ts` for utility-function tests.
- Use `xxx.test.tsx` for component tests.
- Place test files near the tested file or in the project's agreed `__tests__` directory.
- Use clear `should_..._when_...` names.

Tests must not depend on execution order or share mutable state. List assertions must not depend on return order unless that order is itself a confirmed business rule.

## Testing Tools

- Backend: JUnit 5 and Mockito.
- Frontend: Vitest; React Testing Library for key components as needed.
- Real database: an independent local MySQL test database; a GitHub Actions MySQL service container in CI.
- Testcontainers: a later CI option, not mandatory in V1.0.
- E2E: not introduced in V1.0.
- AssertJ: optional, not mandatory.

## AI Verification Permissions

This section defines verification depth only. Task stages and collaboration rhythm follow `04-ai-collaboration-workflow.md`; whether AI may modify code follows `01-ai-coding-guidelines.md`.

### L1

Applies to:

- DTO field changes.
- Comment changes.
- Constant changes.
- Pure refactoring protected by existing tests.

AI may:

- Compile.
- Run related tests.

AI must not start services or call APIs on its own.

### L2

Applies to:

- Product queries.
- Category queries.
- Scene and lookbook content.
- Cart queries.
- Other read-only page-data APIs.
- Rendering verification for frontend read-only pages.

AI may:

- Compile and run tests.
- Start a single module.
- Call basic read-only APIs.
- Start the frontend development server to check page rendering, empty-data handling, and invalid-parameter handling.
- Jointly debug the current backend read-only API when necessary.

For state-changing operation entries on a page, such as delete, submit, or payment, AI only verifies that the entry renders correctly and does not trigger the actual call.

### L3

Applies to:

- Adding items to the cart.
- Modifying cart items.
- Checkout.
- Cache updates.

AI may run tests, start services, and call APIs, but all state-changing results must be reviewed by a human.

### L4

Applies to:

- Order creation after successful payment.
- Idempotency.
- Repeated message consumption.
- Order-creation failure.
- Cart-cleanup failure.
- Cross-service failure handling.

AI may only:

- Compile.
- Run tests.
- View logs.

AI must not judge whether the business result is correct or modify idempotency, retry, or compensation strategies on its own. The final result must be reviewed by a human.

## CI and Test Execution

### PR Stage

Run:

- Backend compilation.
- Unit tests for affected modules.
- Frontend type checking, build, and Vitest.
- Mapper integration tests directly related to the change.

CI uses a GitHub Actions MySQL service container to run affected Mapper integration tests. If the service container fails to start or times out, mark the PR as blocked. Run the related integration tests locally or on the cloud server, and record the failure reason and supplementary result in the PR.

### Before Merge

Changes related to payment, orders, cart, or idempotency must:

- Run the full unit-test suite.
- Run the necessary database integration tests.
- Complete end-to-end verification on the cloud server.

Ordinary queries and simple refactoring do not require starting every service each time.

### After Final Deployment

Run smoke tests to confirm that service registration, configuration, the database, Redis, RabbitMQ, and core APIs are available in the deployment environment. Smoke tests do not repeat full coverage of every detail.

## Test Data

### Test-Database Data

- Backend unit-test data is produced by mocks and does not operate on the database.
- Mapper integration tests use the independent test database `voyra_test`.
- Integration tests prepare their own data and clean it up after testing.
- Cart items and test orders created during manual verification must be deleted after verification.
- Tests must not write to or modify the demo database.

### Demo-Database Data

- The demo-data reset entry point has not been implemented.
- AI is currently prohibited from resetting demo data on its own.
- After the reset entry point is implemented and finalized, follow the confirmed rules.
- Any data that must be retained should have its retention reason documented.

## Test Environments

V1.0 does not create a separate, long-running complete test environment.

Continue using:

- The local development environment.
- An independent local test database.
- A GitHub Actions MySQL service container.
- The cloud server for full-service joint testing.

If CI later requires stable middleware, multiple collaborators need test isolation, or integration tests frequently depend on real middleware, consider a separate test environment.

## Pre-Commit Baseline

Before committing, at least ensure:

- Affected code compiles.
- Affected tests pass.
- Frontend type checking and build pass.
- No `System.out.println`.
- No `e.printStackTrace()`.
- Documentation and code describe the same behavior.
- High-risk logic changes have completed cloud-server verification as required.
- No unconfirmed `TODO`, `FIXME`, or `// 待确认` marker remains. If one must be retained, document the blocking reason and the corresponding document section or issue number, and explain it in the commit message.

## Scenarios Where AI Must Stop

AI must stop and report according to `04-ai-collaboration-workflow.md` when:

- A test failure cannot be attributed to a code error, test error, or missing requirement.
- The implementation conflicts with finalized documentation.
- A retry, compensation, fallback, or cross-service table read needs to be added.
- Database structure needs to change, including tables, fields, indexes, constraints, field types, or data semantics.
- Cross-service contracts need to change, including API response fields or event fields.
- Payment, order creation, idempotency, or data-consistency rules are involved.
- It is unclear whether the change belongs to V1.0 scope.