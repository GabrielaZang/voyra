# Voyra

Voyra is a scene-driven outfit exploration and shopping product, built around the **Turn** concept. As users switch scenes, toggle between men's and women's outfits, or request a new outfit set, preset outfit fragments are recombined into a refreshed shopping view.

*Every turn, a new shopping view.*

## Documentation

- [Product Documentation](./docs/01-product/README.md) — Product positioning, architecture, user journeys, MVP scope, module breakdown, and roadmap.
- [Architecture Documentation](./docs/02-architecture/README.md) — System architecture, technology baseline, and module contracts.
- [Development Standards](./docs/03-development-standards/README.md) — Engineering baseline, coding rules, logging standards, and CI/CD deployment guidelines.
- [Data Documentation](./docs/04-data/01-data-design.md) — Data design, entity boundaries, table ownership, constraints, and SQL draft.

## Tech Stack

### Frontend

- **React + TypeScript**: Interactive, type-safe UI components.
- **Vite**: Frontend build tool and dev server.
- **Frontend state management**: Client-side state and view updates.
- **Shared component library**: Reusable UI components, utility functions, and constants.

### Backend

- **JDK + Spring Boot**: Main application framework and RESTful API layer.
- **Maven**: Dependency management and project build.
- **Spring Cloud and Spring Cloud Gateway**: Service infrastructure and API routing.
- **Nacos**: Configuration and service registry.
- **Spring Security**: Authentication for the demo sign-in flow.
- **Native MyBatis**: ORM and database access.
- **MySQL**: Persistent data storage.
- **Redis**: Caching and sign-in-related state.
- **RabbitMQ**: Asynchronous messaging.
- **Git**: Version control.
- **Linux**: Runtime environment.

## Project Structure

- **backend**: Spring Boot application, including controllers, services, mappers, and configuration.
- **frontend**: React application, including pages, components, state management, and API calls.
- **docs**: Project documentation.
  - **docs/01-product**: Product design, MVP scope, module breakdown, and roadmap.
  - **docs/02-architecture**: System architecture, technology baseline, and module contracts.
    - **docs/02-architecture/03-module-contract**: Per-module interface contracts and service mapping.
  - **docs/03-development-standards**: Engineering baseline, coding rules, logging standards, and CI/CD deployment guidelines.
  - **docs/04-data**: Data design and SQL draft.
    - **docs/04-data/01-data-design.md**: Core data design, entity relationships, table ownership, and constraints.
    - **docs/04-data/02-sql-draft.md**: Draft SQL and DDL, not yet executed.

## Development Plan

Voyra follows an iterative development model. The current focus is delivering the locked V1.0 baseline; post-V1.0 directions are tracked in the [Roadmap](./docs/01-product/06-roadmap.md).

### V1.0 Scope (Locked)

V1.0 delivers a complete end-to-end shopping loop:

- **Scene & Outfit Exploration (M06)**: Scene browsing, preset outfit suggestions, gender switching, outfit refresh, lookbook collection browsing, and preset AI styling Q&A.
- **Product Discovery (M02)**: Category browsing, keyword search, and product detail viewing.
- **Cart (M03)**: Cart management with a 10-distinct-item upper limit.
- **Demo Sign-In (M01) & Account Support (M04)**: Public demo account login, multi-device sign-in, and route interception for protected pages.
- **Checkout & Mock Payment (M05)**: Cart settlement and simulated payment.
- **Order (M07)**: Read-only order creation and viewing after successful payment.

V1.0 excludes personalized recommendations, free-form AI conversation, external AI API integration, real payment channels, and full account management.

## Build & Deploy

### Environment Dependencies

- JDK 17 LTS
- Maven 3.9.x
- Spring Boot 3.5.x
- Spring Cloud 2025.0.x
- Nacos 3.x
- MySQL 8.0.x
- Redis 7.x
- RabbitMQ 3.13.x
- Node.js 20 LTS
- React 18.3.x
- TypeScript 5.7.x
- Vite 6.x

### Local Startup

- Establish SSH tunnels to the cloud development environment to access MySQL, Redis, RabbitMQ, and Nacos.
- Initialize the database using the schema scripts in the backend resources directory.
- Update connection settings for MySQL, Redis, RabbitMQ, and Nacos in `application.yml` to point to the local tunnel ports.
- Navigate to each backend service module and start it with Maven: `mvn spring-boot:run`.
- In the frontend directory, install dependencies and start the dev server: `npm install && npm run dev`.
- Check the console output for the frontend access URL.

### Production Deployment

- Backend packaging: `mvn clean package -DskipTests`, then run each service with `java -jar`.
- Frontend packaging: `npm run build`, then serve the static assets via Nginx.
- MySQL, Redis, and RabbitMQ are recommended to be orchestrated with Docker Compose.

> **Note:** The preset AI styling Q&A in V1.0 returns fixed answers for predefined questions. Free-form conversation and external AI API integration are considered for post-V1.0 iterations.

## License

This project is open source under the [MIT License](./LICENSE).