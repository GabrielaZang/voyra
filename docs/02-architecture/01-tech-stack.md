# Tech Stack

This document defines the fixed technology baseline for Voyra V1.0. All implementations must follow the versions and constraints listed below.

| Component | Selected Version | Description |
| :--- | :--- | :--- |
| JDK | 17 (LTS) | Machine baseline for the project. The main codebase remains on JDK 17. |
| Maven | 3.5.x+ | Fully compatible with Spring Boot 3.x compilation standards and provides stable dependency management. Use the latest patch release for bug fixes and security patches without breaking compatibility. |
| Spring Boot | 3.5.x (latest patch) | Locked to the 3.5 major line. Compatible with Spring Cloud 2025.0.x. Use the latest patch release for bug fixes and security patches without breaking compatibility. |
| Spring Cloud | 2025.0.x (Northfields) | Follow the official Spring Cloud release train. Gateway, OpenFeign, LoadBalancer, and other active components are managed uniformly. |
| Spring Cloud Alibaba | 2025.0.x | Used only to manage the versions of the Nacos discovery and configuration starters. The full Spring Cloud Alibaba stack is not introduced. Only Nacos-related starters are used; Dubbo, Sentinel, Seata, and other Alibaba components are not part of Voyra V1.0. |
| Nacos Server | 3.x | Provides service discovery and remote configuration. Nacos 3.x introduces updated authentication and permission controls. Authentication is enabled by default, so credentials must be provided for the development environment. Otherwise, configuration retrieval may return 403. |
| Nacos Client | 3.x | Must match the Nacos 3.x authentication and permission-control model. Use the Nacos discovery and configuration starters managed by Spring Cloud Alibaba. For configuration loading, Voyra V1.0 uses the `spring.config.import` mechanism instead of relying on the traditional bootstrap context. |
| MySQL | 8.0+ | Maintains a stable database version. |
| MyBatis Spring Boot Starter | 3.0.x (latest stable) | Main persistence layer for Voyra V1.0. Version 3.0.x supports Spring Boot 3.2–3.5 and JDK 17+. Voyra V1.0 uses native MyBatis with XML or annotation-based SQL and does not use MyBatis-Plus as the main persistence layer. Simple CRUD operations are also implemented through MyBatis mappers. |
| Redis | 7.x | High-performance cache release compatible with automatic configuration in Spring Boot 3. The version is managed by Spring Boot and does not need to be declared manually. |
| RabbitMQ Server | 3.13+ | Stable version for development and demonstration. Client versions follow the Spring Boot AMQP starter managed by Spring Boot, without manual pinning. |
| Spring Cloud Gateway | Managed by Spring Cloud 2025.0.x | Official reactive gateway built on WebFlux and Netty. Voyra V1.0 uses the new `spring-cloud-starter-gateway-server-webflux` starter rather than the deprecated `spring-cloud-starter-gateway-server`. Gateway routes and related settings use the `spring.cloud.gateway.server.webflux.*` prefix instead of the deprecated `spring.cloud.gateway.*` prefix. Serves as the single entry point for routing, cross-origin handling, header-based rate limiting, and centralized authentication. Must not import `spring-cloud-starter-web` inside the gateway module to prevent startup conflicts. |
| Spring Cloud LoadBalancer | Managed by Spring Cloud 2025.0.x | Official native client-side load-balancing replacement for Ribbon. Works with Nacos service discovery. No Ribbon dependency is allowed. |
| Spring Security | Managed by Spring Boot 3.5.x | Unified authentication and authorization framework for API security. |
| Micrometer / Actuator | Managed by Spring Boot 3.5.x | Actuator exposes monitoring endpoints. Micrometer collects metrics. Only expose the health and info endpoints publicly; all other endpoints must be secured or disabled in production. |
| React | 18.3.1 | Stable mainstream version widely adopted by overseas companies. Mature production-ready ecosystem and good visibility in interviews. |
| TypeScript | 5.7.x | Stable TypeScript release that strengthens type constraints and improves engineering quality. |
| Vite | 6.x | A modern build tool that replaces Webpack. Faster startup and hot updates make it suitable for modern frontend engineering. |
| Tailwind CSS | Managed by the frontend project | Utility-first styling approach used for the Voyra frontend. Theme variables remain static engineering configuration committed to the repository. |
| shadcn/ui | Introduced on demand | Base interactive components are introduced selectively. Business components remain custom implementations. |
| lucide-react | Managed by the frontend project | Icon library used across the Voyra frontend. |

## Scope Notes
- Only the Nacos discovery and configuration starters from Spring Cloud Alibaba are used.
- MyBatis-Plus is not part of the Voyra V1.0 main line.
- Consul is only considered for a later extension demo and is not part of the Voyra V1.0 main line.
- A JDK 21 migration branch is only for later upgrade verification and is not part of the Voyra V1.0 main line.
- Seata is not introduced in Voyra V1.0.
- Spring Boot, Spring Cloud, Spring Cloud Alibaba, and Nacos client versions must remain compatible.
- Voyra V1.0 uses `spring-cloud-starter-gateway-server-webflux` and the `spring.cloud.gateway.server.webflux.*` configuration prefix.
- Tailwind theme variables, shadcn/ui component configuration, and `lucide-react` usage belong to static frontend engineering configuration.
- Vite `VITE_` variables are used only for environment-related values such as the API gateway address. They must not contain keys or sensitive credentials.