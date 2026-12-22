# Engineering Baseline

## Purpose and Scope

This document defines the engineering baseline for Voyra V1.0.

It controls how AI and human engineers verify code in this project.

The baseline is risk-driven, not coverage-driven. It does not require a fixed code coverage percentage. Tests should cover real risks, especially state changes, data consistency, payment, idempotency, concurrency, transactions, message consumption, permission checks, and external API contracts.

This baseline is tailored for Voyra V1.0 and shall be reviewed and revised for V1.1 and later releases.

Specialized performance load-testing and full security penetration testing are out-of-scope for this document. Only minimal necessary validation is covered here.

## Environment Responsibilities

### Local Development Environment

The local environment is for fast development feedback.

It may run:

- Unit tests
- Mapper integration tests with a local MySQL test database
- Frontend type-check, build, and Vitest
- Module-level API tests when the required dependencies are available

The local environment must not be used as the final proof for:

- Payment callback behavior
- Order state transitions under concurrency
- RabbitMQ retry, dead-letter, or duplicate consumption behavior
- Full E2E business flows
- Production-like configuration validation

Locally, start only the current module and its minimum dependencies. Do not start all microservices, all middleware, and the complete test suite by default.

### Cloud Test Environment

The cloud test environment is the authoritative environment for integration and E2E verification.

It must be used for:

- Full service startup verification
- Real MySQL, Redis, and RabbitMQ integration
- Cross-service API flows
- Payment and order state transition tests
- Message queue retry and dead-letter verification
- Frontend-backend integration verification
- Final pre-merge validation for high-risk changes

The cloud test environment must use an independent test database. It must not connect to the demo database for automated tests.

Network access should be limited by security groups. Middleware ports must not be exposed to the public internet unless explicitly approved.

### Final Deployment Environment

The final deployment environment is used for deployment and post-deployment smoke tests.

It must not be used for large-scale automated testing, repeated debugging, or dirty test data creation.

After deployment, only run minimal smoke checks: service registration, configuration, the database, Redis, RabbitMQ, and core APIs needed to prove the system is alive and reachable.

Smoke-test failures shall trigger alerts. Do not accept new traffic until issues are resolved or rollback is completed. Rollback follows `docs10-ci-cd-deployment.md`.

## Test Scope

### Mandatory Risk Categories

The following areas must have tests or verification records before merge:

- User authentication and permission checks
- Product detail and product data consistency
- Cart add, update, delete, and merge behavior
- Order creation, cancellation, timeout, and state transitions
- Payment initiation, callback, idempotency, and duplicate notification handling
- Coupon or discount calculation, if included in the current scope
- Inventory or stock-related state changes, if included in the current scope
- RabbitMQ message publishing, consumption, retry, and failure handling
- Redis cache consistency with MySQL
- Frontend state-changing pages, including cart, checkout, order, and payment flows
- Public API contract compatibility for existing endpoints

In addition, failure scenarios must verify TraceId propagation, MDC context, and error logging with sufficient diagnostic information; exceptions must not be silently swallowed. Logging details follow `docs07-logging-tracing.md`.

### Ordinary Read-Only Logic

Ordinary read-only query logic does not require a test for every method.

It needs verification when it:

- Crosses service boundaries
- Uses complex SQL
- Affects pagination, sorting, or filtering correctness
- Reads data written by state-changing flows
- Is exposed as a public API

### Incremental Changes

For every code change, AI must identify the affected risk category and run the minimum relevant verification.

If a change affects a mandatory risk category, local unit tests alone are not enough. The change must be marked for cloud test environment verification before merge.

## Test Layers

### Unit Tests

Unit tests are used for isolated business logic.

Backend unit tests use JUnit 5 and Mockito.

Unit tests may mock:

- Database mappers
- Redis operations
- RabbitMQ publishing
- External HTTP clients
- Time-dependent logic when needed

Unit tests must not be used to prove real SQL behavior, real transaction behavior, real Redis behavior, or real RabbitMQ behavior.

### Integration Tests

Integration tests are used for real infrastructure behavior.

Mapper and SQL integration tests must use a real MySQL test database.

Redis and RabbitMQ may be mocked unless business logic strictly depends on real-middleware behavior. Only MySQL must use real instances for mapper-related integration tests.

Integration tests must cover:

- SQL correctness
- Transaction rollback and commit behavior
- Unique index constraints
- Optimistic lock behavior
- Cache and database consistency checks
- Message publishing and consumption integration when the module owns that behavior

### End-to-End Verification

End-to-end verification is executed in the cloud test environment.

V1.0 does not introduce Playwright or Cypress as mandatory E2E tools.

E2E verification may use:

- HTTP API calls
- Database checks
- Redis checks
- RabbitMQ queue checks
- Frontend manual verification with recorded steps

E2E verification only checks business flow correctness. Concurrency and high-traffic scenarios are not part of the V1.0 E2E baseline.

E2E is mandatory for:

- Order creation to payment callback flow
- Duplicate payment callback handling
- Order timeout cancellation
- Cart to order submission flow
- Any cross-service state transition

## Frontend Test Scope

Frontend tests focus on business-critical interactions, not full visual coverage.

Required frontend verification:

- TypeScript type-check
- Production build
- Vitest for pure utility functions
- React Testing Library for state-changing components when logic is non-trivial
- Manual verification for checkout, payment, order status, and cart operations

Frontend read-only pages may rely on type-check, build, and manual smoke verification.

Frontend state-changing pages must have component or interaction tests for critical paths.

AI may verify error rendering for 4xx and 5xx responses using invalid parameters or mocked failure responses; it must not generate abnormal traffic or trigger real failure flows on state-changing operations.

Frontend npm dependency upgrades must pass type-check, build, and Vitest. Upgrades involving state-changing components must be escalated to L3 review.

## AI Verification Permissions

General constraint across all L1-L4 levels: AI must not bypass defined API contracts to construct privilege-escalation test scenarios. Privilege-check related test cases shall be written and reviewed by human engineers.

### L1: Static and Local Safe Checks

AI may run these without asking:

- Backend compile
- Backend single-module test
- Backend unit test
- Frontend type-check
- Frontend build
- Frontend Vitest
- Git diff review
- Code style and obvious bug review

AI must report the exact command and result.

### L2: Local Integration Checks

AI may run local integration checks when:

- The required local service or middleware is already running
- The test uses an independent test database
- The operation does not modify demo data
- The operation does not call real payment providers
- The operation does not send real external notifications

AI must state which dependency was used and whether it was real or mocked.

### L3: Cloud Test Environment Checks

AI may prepare commands or scripts for cloud test environment verification, but must not execute destructive operations without explicit confirmation.

AI may propose:

- API test sequences
- Database verification SQL
- Redis verification commands
- RabbitMQ queue checks
- Smoke test steps

AI must not directly modify cloud test environment data unless the user explicitly approves the exact operation.

### L4: Payment, Order, Message, and High-Risk Business Flows

For payment, order state transitions, idempotency, inventory, coupon calculation, and message retry flows:

AI may run existing automated tests and inspect logs.

AI must not judge whether the business result is correct only from logs or HTTP responses.

AI must prepare a verification record and ask a human to confirm the final business result.

## CI and Test Execution

CI uses GitHub Actions.

### PR Stage

Run:

- Backend compile
- Backend unit tests
- Frontend type-check
- Frontend build
- Frontend Vitest
- Affected module tests

For documentation-only changes, compilation is not required; reviewers must check format completeness and conflicts with confirmed business descriptions.

CI must not require full E2E for every PR.

### Before Merge

High-risk changes must pass cloud test environment verification before merge.

High-risk changes with registered defect issues must link the issue number in the PR and describe the regression test cases.

If CI database containers fail to start, the run must be marked failed. It must not be treated as a business test failure.

### After Final Deployment

Run smoke tests only.

Smoke tests minimally cover happy-path core write-APIs in addition to service registration, configuration, database, Redis, RabbitMQ, and core API reachability checks.

Upon smoke-test failure, raise alerts and prioritize version rollback per `docs10-ci-cd-deployment.md`; in-place debugging inside the final deployment environment is forbidden.

## Test Data

Automated tests must use `voyra_test` or another dedicated test database.

Automated tests must not write to the demo database.

AI must not reset, delete, truncate, or migrate the demo database.

Test data cleanup must be handled by test code or explicit scripts.

Hard-coded plaintext secrets, credentials and accounts are prohibited within test code. Test accounts and credentials shall be managed via configuration.

If test-data cleanup fails after integration tests, log affected table names for manual dirty-data removal.

## Defect & Regression

- When fixing defects, add or update test cases that reproduce the problem. High-risk defect fixes require cloud-server verification and cannot rely solely on unit tests.
- If a root cause of a defect is insufficient test coverage, corresponding test cases shall be supplemented.
- Regression only covers affected modules and corresponding risk categories. Full-project regression is not required for minor defect fixes.

## Pre-Commit Baseline

Before every commit, AI must check:

- Code compiles
- Relevant tests pass
- No temporary files are committed
- No secrets, tokens, passwords, or private keys are committed
- No unresolved TODO or FIXME is added unless explicitly approved
- Documentation updates are included when business rules, APIs, configuration, or architecture change
- No temporary debug flags hard-coded to debug-mode-true are committed to the main branch

## Scenarios Where AI Must Stop

AI must stop and ask the user when:

- Required external documents are missing
- API contracts are unclear
- Database schema conflicts with code
- Payment or order behavior is ambiguous
- A test requires real payment provider credentials
- A test requires cloud test environment mutation
- A fix touches permission logic, security configuration, or production configuration
- Permission-check or privilege-protection logic needs modification
- Fixing high-priority defects without clear requirements or reproduction steps

In these cases, AI must not guess. It must report the missing information and the exact decision needed.

## Future Scope

The following are explicitly deferred and not mandatory for V1.0:

- Performance baseline: V1.0 does not define mandatory QPS or response-time targets; a performance baseline will be defined in a later release.
- Security testing baseline: OWASP checks, injection, XSS, CSRF, and full security scanning are deferred to V1.1; coding-level rules in `docs09-coding-rules.md` still apply.
- Test artifact archiving: V1.0 records test reports and log snapshots manually in PR comments; automated archiving will be considered later.
- Rollback operations: full rollback procedures are owned by `docs10-ci-cd-deployment.md`.