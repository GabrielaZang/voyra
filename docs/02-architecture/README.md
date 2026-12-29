# Voyra Architecture

Voyra is a lightweight React and Spring Cloud microservice outfit-commerce portfolio project. This directory holds the V1.0 architecture documentation, covering the technology stack, module boundaries, service contracts, data split, configuration strategy, logging and tracing, high-risk logic, coding rules, and CI/CD deployment standards.

## Design Philosophy

- Keep V1.0 lightweight and controllable, without over-engineering cluster, release, or operations architecture.
- Keep module boundaries clear and explicit; cross-service access goes through defined contracts rather than direct database reads or joins.
- Architectural decisions, business rules, and high-risk logic are owned by humans; AI assists with implementation only.
- High-risk logic covers payment completion, order creation, cart cleanup, and MQ message idempotency.
- Every decision, exclusion, and boundary is recorded. Implementation must be verified against this documentation.

## Document Index

### Foundation

- [00 Human-AI Boundary](./00-human-ai-boundary.md)
- [01 Tech Stack](./01-tech-stack.md)

### Modules and Contracts

- [02 Module Breakdown](./02-module-breakdown.md)
- [03 Module Contract](./03-module-contract/README.md)
  - [Service Mapping](./03-module-contract/00-service-mapping.md)
  - [M01 Global Layout](./03-module-contract/M01-global-layout.md)
  - [M02 Product Discovery](./03-module-contract/M02-product-discovery.md)
  - [M03 Cart](./03-module-contract/M03-cart.md)
  - [M04 User Account](./03-module-contract/M04-user-account.md)
  - [M05 Checkout & Payment](./03-module-contract/M05-checkout.md)
  - [M06 Turn Outfit](./03-module-contract/M06-turn-outfit.md)
  - [M07 Order](./03-module-contract/M07-order.md)
- [04 Module Dependency](./04-module-dependency.md)

### Data and Configuration

- [05 Database Split](./05-database-split.md)
- [06 Config Management](./06-config-management.md)

### Cross-Cutting Standards

- [07 Logging & Tracing](./07-logging-tracing.md)
- [08 High Risk Logic](./08-high-risk-logic.md)
- [09 Coding Rules](./09-coding-rules.md)
- [10 CI/CD & Deployment](./10-ci-cd-deployment.md)
- [12 Environment Variables](./12-environment-variables.md)

## V1.0 Boundaries

- No separate `test`, `staging`, or `production` environment; `local dev` and `cloud demo` are the only environments.
- No Kubernetes, Helm, blue-green deployment, canary release, or automatic scaling.
- No automatic database migration framework such as Flyway or Liquibase, and no distributed transaction framework.
- No MyBatis-Plus, Lombok, MapStruct, Seata, or Consul in V1.0.
- No centralized tracing or log aggregation.
- No oxlint or ESLint enforcement in the pipeline; V1.0 does not enforce a Lint gate.
- No automatic rollback. Failed deployments are handled by manually redeploying a previous stable image version.