# Configuration Management

This document defines the configuration layering, storage locations, injection methods, environment isolation, and dynamic refresh rules for Voyra V1.0. It provides a unified standard for backend services and frontend engineering and serves as a constraint reference when AI assists with generating configuration files.

## Configuration Management Principles
- Nacos is the single remote configuration center for Voyra V1.0. Each microservice retrieves environment-related configuration from Nacos and does not rely on multiple configuration centers.
- Configuration is layered by nature: non-sensitive environment configuration is stored in Nacos, sensitive credentials are injected via runtime environment variables, and fixed engineering configuration remains local.
- Development and demo environments are isolated through Nacos Namespaces and do not share the same environment configuration.
- Real passwords, payment Secret Keys, third-party API Keys, and other sensitive credentials must not be committed to the code repository.
- AI may generate YAML, ENV examples, and configuration templates, but it must not independently decide configuration layering, environment strategy, or how sensitive information is handled.

## Backend Configuration Rules
- The backend is built with Spring Boot 3, Spring Cloud, and Nacos. Configuration naming and structure must remain compatible with the selected JDK, Spring Boot, and Spring Cloud versions.
- `application.yml` stores default configuration shared across all environments, such as the service name, base port, and common business parameters.
- `application-{profile}.yml` is used for local environment overrides; environment-related, non-sensitive configuration is stored in Nacos.
- Spring Boot 3 does not enable the traditional bootstrap context by default.
- When using `bootstrap.yml`, `spring-cloud-starter-bootstrap` must be included.
- Otherwise, the `spring.config.import` mechanism must be used to load Nacos configuration.
- Voyra V1.0 uses the `spring.config.import` mechanism as the standard approach.
- Startup configuration, such as the Nacos address, remains in the local `application.yml` or is provided via startup parameters or environment variables.
- Connection addresses for databases, Redis, and RabbitMQ may be managed via Nacos; accounts and passwords should be injected via environment variables.
- Service discovery, gateway routing, Feign timeouts, and retry configuration are maintained according to the unified rules in this document.

## Nacos Configuration Rules
- Use Namespaces to isolate environments:
  - `voyra-dev`: development environment
  - `voyra-demo`: demo environment
- Use Groups to distinguish configuration purposes:
  - `VOYRA_SERVICE`: private configuration for each microservice
  - `VOYRA_COMMON`: shared configuration, such as registry and common logging
- Data IDs are divided by service and follow the `{service-name}.yml` format.
- Examples:
  - `voyra-user.yml`
  - `voyra-product.yml`
  - `voyra-cart.yml`
  - `voyra-order.yml`
  - `voyra-payment.yml`
  - `voyra-lookbook.yml`
- Each service maintains its own private configuration; shared configuration is stored under `VOYRA_COMMON` to avoid duplicate maintenance.
- The payment channel AppID is a non-sensitive identifier and may be stored in Nacos.
- Sensitive credentials, including payment Secret Keys, database passwords, and Redis passwords, must be injected via runtime environment variables. They must not be stored in plaintext in Nacos or committed to the code repository.

## Frontend Configuration Rules
- The frontend is built with React, TypeScript, and Vite. Tailwind CSS is used for styling, shadcn/ui is introduced on demand for base interactive components, and `lucide-react` is used for icons.
- Tailwind theme variables, shadcn/ui component configuration, and business component styles are static engineering configuration. They are committed to the code repository and are not injected via runtime environment variables.
- The frontend uses Vite's `VITE_` environment variables to inject environment-related configuration, such as the API gateway address and base path.
- Frontend environment files correspond to backend environments:
  - `.env.development` connects to `voyra-dev`
  - `.env.demo` connects to `voyra-demo`
- Voyra V1.0 does not define `.env.production`.
- A `.env.production` file will be added only when a production environment is introduced.
- Static content, such as navigation menus, remains in frontend code and does not require runtime configuration.
- `VITE_` variables are included in the frontend build output, so they must not contain any keys or sensitive credentials.

## Configuration Ownership and Injection
- Service name and base port: stored in local configuration and maintained in the code repository.
- Registry address: read during startup and may remain in local startup configuration or be provided via an environment variable.
- Database address and connection pool parameters: stored in Nacos as environment-related, non-sensitive configuration.
- Database account and password: injected via runtime environment variables and must not be committed to the repository or stored in Nacos as plaintext.
- Redis address, timeout, and cache TTL: stored in Nacos as environment-related, non-sensitive configuration.
- Redis password: injected via a runtime environment variable and must not be committed to the repository.
- RabbitMQ address and common parameters: stored in Nacos as environment-related, non-sensitive configuration.
- RabbitMQ account and password: injected via runtime environment variables, with sensitive information managed separately.
- Feign timeout, retry, and fallback parameters: stored in Nacos and may trigger a refresh; after changes to core-chain parameters, the corresponding services should undergo a rolling restart to confirm that the configuration takes effect.
- Payment channel AppID: stored in Nacos and managed as a non-sensitive identifier.
- Payment Secret Key: injected via a runtime environment variable and must not be written to the repository or stored in Nacos as plaintext.
- Frontend API address: injected via a Vite environment variable using the `VITE_` prefix and applied at build time.
- Tailwind theme variables and shadcn/ui component configuration: maintained as frontend engineering files and committed to the code repository.
- Static content, such as navigation menus: remains in frontend code and does not require runtime configuration.

## Dynamic Refresh Rules
- Non-connection parameters, such as log levels, cache TTLs, the cart item limit, and feature toggles, may be refreshed dynamically.
- Feign timeout, retry, and fallback parameters may trigger a refresh, but the underlying client or load balancer cache may delay the refresh or prevent it from taking effect on some instances.
- After changing Feign parameters in a core transaction chain, the corresponding services should undergo a rolling restart to ensure consistent configuration across all instances.
- Changes to database, Redis, or RabbitMQ connection addresses and credentials require a service restart or connection rebuild and are not considered stable hot-refresh items.
- Dynamic refresh changes configuration values only; it does not change configuration layering or the sensitive-information injection rules.

## Local Development and File Management
- Files containing real sensitive information, such as `.env.local`, `.env.development.local`, and `.env.demo.local`, must be included in `.gitignore`.
- Backend local environment-variable files containing sensitive information must also not be committed.
- The repository only keeps `.env.example` files without real keys to document the required variable names.
- Developers may inject sensitive information via local environment variables, IDE run configurations, or Docker Compose.
- Real credentials must not be written into `application.yml` or plaintext Nacos configuration.
- Deployment descriptors, such as `docker-compose.yml` and Kubernetes manifests, may reference environment variable names but must not contain real passwords or keys.
- Deployment files containing real plaintext credentials must be added to `.gitignore` or protected through a secrets management mechanism, such as a Kubernetes Secret.

## Relationship with Existing Documentation
- Timeout, retry, and fallback parameters for cross-service calls are managed in this document; no separate configuration document is created.
- Dependency directions between services remain governed by `module dependency`.
- Data ownership and the rule against cross-domain JOINs remain governed by `database split`.
- Voyra V1.0 does not maintain a separate distributed transaction design document and does not introduce Seata.

## Version Note
This document is the configuration management specification for Voyra V1.0. Backend YAML configuration, frontend ENV files, Nacos namespaces and groups, and deployment environment-variable definitions are all governed by this document.