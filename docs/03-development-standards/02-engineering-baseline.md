# Engineering Baseline

## Purpose and Scope

This document defines the engineering baseline for Voyra V1.0.

It controls how human engineers and AI coding tools verify code in this project.

The baseline is risk-driven, not coverage-driven. It does not require a fixed code coverage percentage. Tests focus on real risks, especially state changes, data consistency, payment, idempotency, transactions, message consumption, permission checks, and external API contracts.

This baseline is tailored for Voyra V1.0 and will be reviewed and revised for V1.1 and later releases.

Specialized performance load testing and full security penetration testing are out of scope for this document. Only the minimum necessary validation is covered here.

## Environment Responsibilities

### Local Development Machine

The local machine is only a development workstation. It provides fast feedback through the selected AI coding workflow and terminal commands.

- No MySQL, Redis, RabbitMQ, Nacos server, or Docker is installed locally.
- The local toolchain includes JDK 17, Maven 3.9.x, Git, Node.js 20 LTS, and optional database GUI clients such as Navicat or DBeaver.
- VS Code or another lightweight editor may be used when needed, but no specific IDE is required.
- Code inspection, change review, compilation, testing, and log verification are completed through the selected AI coding workflow and terminal commands.

The local machine may run:

- Unit tests.
- Mapper integration tests against the cloud `voyra_test` database through an SSH tunnel, when network access is available.
- Frontend type-checking, build, and Vitest.
- Module-level API tests when the required cloud dependencies are reachable.

The local machine must not be treated as the final proof for:

- Payment callback behavior.
- Order state transitions under concurrency.
- RabbitMQ retry, dead-letter, or duplicate consumption behavior.
- Full end-to-end business flows.
- Production-like configuration validation.

Start only the current module and its minimum required dependencies. Do not start all microservices or the complete test suite by default.

### Cloud Integration Environment

During the V1.0 integration phase, this is a single domestic cloud server used for joint debugging and full-chain validation.

- Nacos, MySQL, Redis, and RabbitMQ run through Docker Compose.
- `voyra_dev` is used for daily development, interface self-testing, and business-flow integration.
- `voyra_test` is used for repeatable Mapper, SQL, transaction, and unique-index integration tests.
- Nacos uses the `dev` namespace for development configuration.
- Redis key prefixes and RabbitMQ naming are separated within the shared server.

This environment is used for:

- Full service startup verification.
- Real MySQL, Redis, and RabbitMQ integration.
- Cross-service API flows.
- Mock payment and order state-transition tests.
- Message queue retry and dead-letter verification.
- Frontend-backend integration verification.
- Final pre-merge validation for high-risk changes.

Automated tests must use `voyra_test` or another dedicated test database. They must not connect to the demo database.

Network access is restricted by security groups. Middleware ports are not exposed directly to the public internet unless explicitly approved. SSH tunnels are used for local access when required.

### Cloud Demo Environment

The final demo environment is planned as a separate overseas deployment after full-chain validation on the integration server.

It must not be used for large-scale automated testing, repeated debugging, or creating dirty test data.

After deployment, run only minimal smoke checks: service registration, configuration, database, Redis, RabbitMQ, and core APIs needed to prove that the system is alive and reachable.

Smoke-test failures trigger alerts. Do not accept new traffic until the issues are resolved or rollback is completed. Rollback follows `./docs/10-ci-cd-deployment.md`.

## Test Scope

### Mandatory Risk Categories

The following areas must have tests or verification records before merge:

- User authentication and permission checks.
- Product detail and product data consistency.
- Cart add, update, delete, and inline validation behavior.
- Order creation and state transitions, including the rule that an order is created only after successful payment.
- Mock payment initiation, mock payment result handling, idempotency, and duplicate mock payment result handling.
- Product snapshot consistency in orders.
- RabbitMQ message publishing, consumption, retry, and failure handling.
- Redis cache consistency with MySQL.
- Frontend state-changing pages, including cart, checkout, order, and payment flows.
- Public API contract compatibility for existing endpoints.

V1.0 does not include cancellation, timeout, refund, inventory locking, stock-related state changes, or coupon and discount calculation. These areas are not part of the V1.0 test baseline.

Failure scenarios must also verify TraceId propagation, MDC context, and error logging with sufficient diagnostic information. Exceptions must not be silently swallowed. Logging details follow `./docs/03-development-standards/07-logging-tracing.md`.

### Ordinary Read-Only Logic

Ordinary read-only query logic does not require a test for every method.

It needs verification when it:

- Crosses service boundaries.
- Uses complex SQL.
- Affects pagination, sorting, or filtering correctness.
- Reads data written by state-changing flows.
- Is exposed as a public API.

### Incremental Changes

For every code change, the affected risk category must be identified and the minimum relevant verification must be run.

If a change affects a mandatory risk category, local unit tests alone are not enough. The change must be verified in the cloud development environment before merge.

## Test Layers

### Unit Tests

Unit tests are used for isolated business logic.

- Backend unit tests use JUnit 5 and Mockito.
- Frontend unit tests use Vitest.

Unit tests may mock:

- Database mappers.
- Redis operations.
- RabbitMQ publishing.
- External HTTP clients.
- Time-dependent logic when needed.

Unit tests must not be used to prove real SQL behavior, real transaction behavior, real Redis behavior, or real RabbitMQ behavior.

### Integration Tests

Integration tests are used for real infrastructure behavior.

Mapper and SQL integration tests use the real cloud `voyra_test` MySQL database through an SSH tunnel when run from the local machine. GitHub Actions uses a MySQL service container as the reproducible baseline.

Redis and RabbitMQ may be mocked for ordinary unit-level checks, but real middleware verification is required when business logic depends on their behavior.

Integration tests must cover:

- SQL correctness.
- Transaction rollback and commit behavior.
- Unique index constraints.
- Cache and database consistency checks.
- Message publishing and consumption integration when the module owns that behavior.

If the SSH tunnel is unavailable, local work may continue with Mockito-based unit tests. Mapper integration tests are deferred until network access is available or executed in CI.

### End-to-End Verification

End-to-end verification is executed in the cloud development environment.

V1.0 does not introduce Playwright or Cypress as mandatory E2E tools.

End-to-end verification may use:

- HTTP API calls.
- Database checks.
- Redis checks.
- RabbitMQ queue checks.
- Frontend manual verification with recorded steps.

End-to-end verification checks business-flow correctness. Concurrency and high-traffic scenarios are not part of the V1.0 E2E baseline.

End-to-end verification is required for:

- Successful payment leading to exactly one order creation.
- Duplicate mock payment result handling.
- Cart to checkout to payment flow.
- Precise cart cleanup after successful order creation.
- Any cross-service state transition.

## Frontend Test Scope

Frontend tests focus on business-critical interactions, not complete visual coverage.

Required frontend verification:

- TypeScript type-check.
- Production build.
- Vitest for pure utility functions and state-management logic.
- React Testing Library for state-changing components when the logic is non-trivial.
- Manual verification for cart, checkout, payment, and order-status operations.

Read-only pages may rely on type-check, build, and manual smoke verification.

Frontend state-changing pages must have component or interaction tests for critical paths.

AI may verify error rendering for 4xx and 5xx responses using invalid parameters or mocked failure responses. It must not generate abnormal traffic or trigger real failure flows on state-changing operations.

Frontend dependency upgrades must pass type-check, build, and Vitest. Upgrades involving state-changing components require human review.

## AI Verification Permissions

Across all verification levels, AI must not bypass defined API contracts to construct privilege-escalation test scenarios. Privilege-check test cases must be written and reviewed by humans.

### L1: Static and Local Safe Checks

AI may run these without asking:

- Backend compilation.
- Backend single-module tests.
- Backend unit tests.
- Frontend type-check.
- Frontend build.
- Frontend Vitest.
- Git diff review.
- Code-style and obvious-defect review.

AI must report the exact command and result.

### L2: Local Integration Checks

AI may run local integration checks when:

- The required cloud dependency is reachable through the configured connection or SSH tunnel.
- The test uses `voyra_test` or another dedicated test database.
- The operation does not modify `voyra_dev` or demo data.
- The operation does not call real payment providers.
- The operation does not send real external notifications.

AI must state which dependencies were used and whether they were real or mocked.

### L3: Cloud Development Environment Checks

AI may prepare commands or scripts for cloud development environment verification, but must not execute destructive operations without explicit confirmation.

AI may propose:

- API test sequences.
- Database verification SQL.
- Redis verification commands.
- RabbitMQ queue checks.
- Smoke-test steps.

AI must not directly modify cloud environment data unless the user explicitly approves the exact operation.

### L4: Payment, Order, Message, and High-Risk Business Flows

For payment, order creation, idempotency, message retry, and related high-risk flows:

- AI may run existing automated tests and inspect logs.
- AI must not determine that the business result is correct based only on logs or HTTP responses.
- AI must prepare a verification record and ask a human to confirm the final business result.

## CI and Test Execution

CI uses GitHub Actions.

### Pull Request Stage

Run:

- Backend compilation.
- Backend unit tests.
- Mapper integration tests against the MySQL service container.
- Frontend type-check.
- Frontend build.
- Frontend Vitest.
- Affected module tests.

For documentation-only changes, compilation is not required. Reviewers check format completeness and conflicts with confirmed business descriptions.

CI must not require full E2E for every pull request.

### Before Merge

High-risk changes must pass cloud development environment verification before merge.

High-risk defect fixes must link the issue number in the pull request and describe the regression test cases.

If CI database containers fail to start, the run is marked failed. It must not be treated as a business test failure.

### After Final Deployment

Run smoke tests only.

Smoke tests minimally cover service registration, configuration, database, Redis, RabbitMQ, core API reachability, and happy-path core write APIs.

Upon smoke-test failure, raise an alert and prioritize rollback according to `./docs/03-development-standards/10-ci-cd-deployment.md`. In-place debugging inside the demo environment is forbidden.

## Test Data

- Automated tests must use `voyra_test` or another dedicated test database.
- Automated tests must not write to the demo database.
- AI must not reset, delete, truncate, or migrate the demo database without explicit human approval.
- Test-data cleanup is handled by test code or explicit scripts.
- `reset_dev_data.sql` is a development helper and is executed manually only when needed.
- Hard-coded plaintext secrets, credentials, and accounts are prohibited in test code. Test accounts and credentials are managed through configuration.

If test-data cleanup fails after integration tests, log the affected table names for manual dirty-data removal.

## Defect and Regression

- When fixing defects, add or update test cases that reproduce the problem. High-risk defect fixes require cloud development environment verification and cannot rely solely on unit tests.
- If a root cause is insufficient test coverage, add the corresponding test cases.
- Regression covers only affected modules and corresponding risk categories. Full-project regression is not required for minor defect fixes.

## Pre-Commit Baseline

Before every commit, AI must check:

- The code compiles.
- Relevant tests pass.
- No temporary files are committed.
- No secrets, tokens, passwords, or private keys are committed.
- No unresolved TODO or FIXME is added unless explicitly approved.
- Documentation is updated when business rules, APIs, configuration, or architecture change.
- No temporary debug flags hard-coded to debug mode are committed to the main branch.

## Scenarios Where AI Must Stop

AI must stop and ask the user when:

- Required external documents are missing.
- API contracts are unclear.
- The database schema conflicts with the code.
- Payment or order behavior is ambiguous.
- A test requires real payment provider credentials.
- A test requires mutation of the cloud development or demo environment.
- A fix touches permission logic, security configuration, or deployment configuration.
- Permission-check or privilege-protection logic needs modification.
- A high-priority defect lacks clear requirements or reproduction steps.

In these cases, AI must not guess. It must report the missing information and the exact decision required.

## Future Scope

The following are explicitly deferred and not mandatory for V1.0:

- Performance baseline: V1.0 does not define mandatory QPS or response-time targets.
- Security testing baseline: full OWASP, injection, XSS, CSRF, and security scanning are deferred. Coding-level rules in `./docs/03-development-standards/09-coding-rules.md` still apply.
- Test artifact archiving: V1.0 records test reports and log snapshots manually in pull request comments.
- Full rollback procedures: owned by `./docs/03-development-standards/10-ci-cd-deployment.md`.
- Playwright, Cypress, and a mandatory full E2E layer.