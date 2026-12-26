# Tech Stack

This document defines the fixed technology baseline. All implementations must follow the versions and constraints listed below. Version ranges marked "managed" are controlled by the corresponding BOM and must not be pinned manually.

## Backend Build & Runtime

- JDK — 17 (LTS): Machine baseline for the project. The main codebase remains on JDK 17. JDK 21 is only a later upgrade-verification branch and is not part of the current baseline.
- Maven — 3.9.x (latest patch): Validated on 3.9.16. Spring Boot 3.5.x requires Maven 3.6.3 or later; the project standardizes on the 3.9.x line for improved dependency resolution, modern HTTP client support and stricter POM validation. Old Maven lines 3.5.x, 3.6.x and 3.8.x are EOL and must not be used for new installs. Use the latest patch release for bug fixes and security patches without breaking compatibility.
- Spring Boot — 3.5.x (validated patch: 3.5.16): Locked to the 3.5 major line. Compatible with Spring Cloud 2025.0.x. 3.5.16 is the validated patch and the final public OSS release of the 3.5.x line; do not move to later commercial-only patches or upgrade to 4.x without a separate architecture decision.
- Spring Cloud — 2025.0.x (Northfields): Follow the official Spring Cloud release train. Gateway, OpenFeign, LoadBalancer and other active components are managed uniformly.
- Spring Cloud Alibaba — 2025.0.x: Used only to manage the versions of the Nacos discovery and configuration starters. The full Spring Cloud Alibaba stack is not introduced. Only Nacos-related starters are used; Dubbo, Sentinel, Seata and other Alibaba components are not part of the project.
- Nacos Server — 3.x: Provides service discovery and remote configuration. Nacos 3.x introduces updated authentication and permission controls. Authentication is enabled by default, so credentials must be provided for the development environment. Otherwise configuration retrieval may return 403.
- Nacos Client — 3.x: Must match the Nacos 3.x authentication and permission-control model. Use the Nacos discovery and configuration starters managed by Spring Cloud Alibaba. For configuration loading, the project uses the spring.config.import mechanism instead of relying on the traditional bootstrap context.
- MySQL — 8.0+: Maintains a stable database version.
- MyBatis Spring Boot Starter — 3.0.x (latest stable): Main persistence layer. Supports Spring Boot 3.2–3.5 and JDK 17+. The project uses native MyBatis with XML or annotation-based SQL and does not use MyBatis-Plus as the main persistence layer. Simple CRUD operations are also implemented through MyBatis mappers.
- Redis — 7.x: High-performance cache release compatible with automatic configuration in Spring Boot 3. The version is managed by Spring Boot and does not need to be declared manually.
- RabbitMQ Server — 3.13+: Stable version for development and demonstration. Client versions follow the Spring Boot AMQP starter managed by Spring Boot, without manual pinning.
- Spring Cloud Gateway — Managed by Spring Cloud 2025.0.x: Official reactive gateway built on WebFlux and Netty. The project uses the new spring-cloud-starter-gateway-server-webflux starter rather than the deprecated spring-cloud-starter-gateway-server. Gateway routes and related settings use the spring.cloud.gateway.server.webflux.* prefix instead of the deprecated spring.cloud.gateway.* prefix. Serves as the single entry point for routing, cross-origin handling, header-based rate limiting and centralized authentication. The gateway module must not import spring-boot-starter-web, to prevent startup conflicts.
- Spring Cloud LoadBalancer — Managed by Spring Cloud 2025.0.x: Official native client-side load-balancing replacement for Ribbon. Works with Nacos service discovery. No Ribbon dependency is allowed.
- Spring Security — Managed by Spring Boot 3.5.x: Unified authentication and authorization framework for API security.
- Micrometer / Actuator — Managed by Spring Boot 3.5.x: Actuator exposes monitoring endpoints; Micrometer collects metrics. Only the health and info endpoints are exposed publicly; all other endpoints must be secured or disabled in production.

## Frontend

- Node.js — 20 LTS: Frontend runtime and CI baseline. Node 18 is EOL and is not used. The version is pinned through .nvmrc in the repository or the engines field in package.json; the pipeline does not use an unpinned version.
- React — 18.3.1: Stable mainstream version with a mature production-ready ecosystem and good visibility in interviews.
- TypeScript — 5.7.x: Stable TypeScript release that strengthens type constraints and improves engineering quality.
- Vite — 6.x: Modern build tool that replaces Webpack. Faster startup and hot updates make it suitable for modern frontend engineering.
- Tailwind CSS — Managed by the frontend project: Utility-first styling approach used for the frontend. Theme variables remain static engineering configuration committed to the repository.
- shadcn/ui — Introduced on demand: Base interactive components are introduced selectively. Business components remain custom implementations.
- lucide-react — Managed by the frontend project: Icon library used across the frontend.

## Test Tooling

- JUnit 5 — Managed by Spring Boot: Backend unit testing framework.
- Mockito — Managed by Spring Boot: Backend mocking for Mapper, Feign, Redis, RabbitMQ and other dependencies.
- Vitest — Managed by the frontend project: Frontend unit testing for utility functions, state-management logic and key interaction branches.
- React Testing Library — On demand: Used for key component rendering behavior; plain presentation components do not require component tests.

## Environment Split

### Local Development Machine

The local machine only installs the build and frontend toolchain:

- JDK 17
- Maven 3.9.x
- Git
- Node.js 20 LTS
- A database GUI client (optional, e.g. Navicat or DBeaver); the client connects to the remote database and is not a database server.

No local Docker, virtual machine, or local middleware (MySQL, Redis, Nacos, RabbitMQ) installation is required on the development machine.

### Remote Cloud Server

Middleware and later business services run on the remote cloud server through Docker Compose:

- MySQL 8.0+
- Redis 7.x
- RabbitMQ 3.13+
- Nacos Server 3.x
- Nginx, and backend/frontend services when the full-link demo is deployed.

Local development connects to these remote middleware instances through the configured connection settings or an SSH tunnel. Middleware ports are not exposed directly to the public internet.

## Compatibility Constraints

- Spring Boot 3.5.x, Spring Cloud 2025.0.x, Spring Cloud Alibaba 2025.0.x and the Nacos 3.x client must remain compatible with one another. Before creating the parent POM, verify the official compatibility matrix and record the validated patch versions; do not let any tool freely pick the newest patch.
- Managed dependencies are controlled by their corresponding BOM. Only the xxx.x major/minor line is fixed; the concrete patch version is resolved through the BOM.
- The parent POM must not mix Boot 4, a later Spring Cloud release train, or an unvalidated Nacos client line.
- If Maven Wrapper is introduced later, it pins the Maven version actually used by the project; this baseline only fixes the supported Maven line.

## Exclusions

- Only the Nacos discovery and configuration starters from Spring Cloud Alibaba are used.
- MyBatis-Plus is not part of the main line.
- Dubbo, Sentinel and Seata are not introduced.
- Ribbon is not allowed; Spring Cloud LoadBalancer is the only load balancer.
- The deprecated Gateway starter and the deprecated Gateway configuration prefix are not used.
- Lombok, MapStruct, Consul and a distributed transaction framework are not part of the project.
- Frontend VITE_ variables are used only for environment-related values such as the API gateway address. They must not contain keys or sensitive credentials.

## Out of Scope / Later Experiment

The following are later upgrade or verification items only. They must not be enabled by default:

- JDK 21 migration branch.
- Consul-only extension demo.
- Testcontainers as a stable CI database integration option.
- Playwright or Cypress, and a full E2E layer.

## Version Verification Note

This document defines the fixed technology selection and the supported version lines. Concrete patch versions are locked after the official compatibility matrix is checked, and the validated versions are recorded in the project build files (parent POM and frontend lockfile). Existing authoritative architecture, high-risk-logic and coding-rule documents remain the source of truth for implementation constraints; this table does not redefine business rules, contracts or AI collaboration boundaries.