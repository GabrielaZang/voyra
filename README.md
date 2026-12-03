# Voyra
A mall project, reworked & redefined. 
Every turn, a new shopping view.

## Product Design Documentation

This section hosts the full set of product design artifacts, covering product positioning, architecture, user journeys, MVP scope, and module breakdowns.

👉 [Browse Product Docs](./docs/product/README.md)

## Core Concept

Voyra is built around the **Turn** concept, inspired by a kaleidoscope. As users adjust scenarios, filters, and styling preferences, product fragments recombine and render a refreshed shopping view. Every turn unlocks a fresh perspective for outfit discovery and styling inspiration.

Every turn, a new shopping view.

## Tech Stack

### Frontend

- **React + TypeScript**: Build interactive, type-safe UI components
- **HTML5 / CSS**: Layout and visual styling
- **JavaScript**: Core runtime logic

### Backend

- **Java + Spring Boot 3 (+ Spring MVC)**: Main application framework and RESTful API layer
- **Maven**: Dependency management and project build
- **MyBatis (MyBatis-Plus)**: ORM and database access
- **MySQL**: Persistent data storage
- **Redis**: Caching and state management
- **RabbitMQ**: Asynchronous messaging
- **Spring Cloud**: Reserved for future microservice decomposition
- **Spring Security**: Authentication for demo login flow
- **Git + Linux**: Version control and development environment

## Project Structure

- **backend**: Spring Boot application, including controllers, services, mappers and configuration
- **frontend**: Frontend application, including pages, components, state management and API calls
- **docs**: Project official documents
  - **docs/product**: Product design, requirements, development pipeline and roadmap
  - **docs/architecture**: System architecture, module breakdown and architecture decision records
  - **docs/api**: Interface documentation (to be enriched iteratively)
  - **docs/assets**: Mockups, diagrams and static resources referenced by documentation
- **assets**: Screenshots and demo visuals for README presentation

## Development Plan

The project adopts an iterative development model, progressing step-by-step from infrastructure setup to core business delivery, followed by optimization and deployment. All development phases comply with confirmed product specifications and architecture standards to guarantee stability and extensibility.

### Phase 1: Project Infrastructure Setup
Complete overall project engineering configuration to establish a stable foundation for subsequent business development.
- Build and configure the basic frontend and backend project frameworks
- Complete environment integration for core middleware including MySQL, Redis and RabbitMQ
- Implement backend basic configurations such as cross-domain handling, global exception handling and unified response encapsulation
- Implement authentication via Spring Security (pre-configured demo accounts; no registration workflow included)

### Phase 2: Core Business Module Implementation
Deliver Voyra's core differentiated business logic centered on the Turn interactive experience.
- Implement product data query, display and basic filtering capabilities
- Develop core interactive logic for Turn view switching and product rearrangement
- Implement frontend page layout and adaptive display
- Complete integration and joint debugging of core frontend and backend interfaces

### Phase 3: Experience Refinement and Quality Optimization
Enhance performance, interactive details and code standards to meet quality benchmarks for open-source project delivery.
- Optimize database query efficiency and backend service response speed
- Refine frontend interaction animations and fine-grained page experience
- Standardize project code conventions, remove redundant code and optimize the project structure
- Write interface documentation and development notes

### Phase 4: Project Consolidation and Release
Finalize testing, deployment preparation and documentation for public release.
- Conduct project testing, resolve identified defects and optimize boundary logic
- Document workflows for project startup, build and deployment
- Finalize all official project documentation
- Complete project deployment and open-source release

## Build & Deploy

### Environment Dependencies
- JDK 17+
- Maven 3.8+
- MySQL 8.0+
- Redis 7.x+
- RabbitMQ 3.12+
- Node.js 18+

### Local Startup
- Initialize the database: run the table creation scripts under `docs/assets/sql`
- Update connection settings for MySQL, Redis, and RabbitMQ in `application.yml`
- Start the backend service: `mvn spring-boot:run`
- Navigate to the frontend directory, install dependencies and start the dev server: `npm install && npm run dev`
- Check the console output for the frontend access URL

### Production Deployment
- Backend packaging: `mvn clean package -DskipTests`. Start the generated jar package with `java -jar`.
- Frontend packaging: `npm run build`. Serve the generated static assets via Nginx.
- It is recommended to orchestrate MySQL, Redis, and RabbitMQ using Docker Compose.
- After successful deployment, the application is accessible via a public URL.

Note: The AI conversation module in the current version returns local mock data. Integration with real APIs is planned for later versions.

## License

This project is open source under the MIT License.
