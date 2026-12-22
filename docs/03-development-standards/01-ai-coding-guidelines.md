# AI Coding Guidelines

This document defines the mandatory rules for AI-assisted coding in the Voyra V1.0 project. It applies to all AI coding tools, including Cursor, GitHub Copilot, Claude Code, and Codex. These rules take precedence over general AI training defaults.

## Project Context

- **Project Name**: Voyra (AI-powered outfit recommendation platform)
- **Architecture**: Microservices
- **Backend Stack**: Java 17, Spring Boot 3.x, Spring Cloud (Native), Maven
- **Frontend Stack**: React, TypeScript, Vite
- **Database**: MySQL 8.0
- **Middleware**: Nacos (Registry & Config), Redis, RabbitMQ
- **Deployment**: Docker Compose, GitHub Actions

## General Principles

1.  **Read Before Write**: Always read existing code in the target package/module before generating new code. Do not assume patterns.
2.  **Minimal Changes**: Implement only what is requested. Do not refactor unrelated code, change formatting of existing files, or "optimize" working logic unless explicitly asked.
3.  **No Hallucinated Dependencies**: Do not introduce new libraries or dependencies without explicit approval. Use standard Spring Boot starters or existing project utilities.
4.  **Configuration Safety**: Never hardcode secrets, passwords, or API keys. Always use `application.yml` placeholders (e.g., `${MYSQL_PASSWORD}`) or Nacos configuration references.
5.  **Explain Logic**: For complex business logic (e.g., payment flows, AI integration), add comments explaining *why* the logic exists, not just *what* it does.

## Backend Coding Standards (Spring Boot 3)

### Java & Spring
- **JDK Version**: Strictly use Java 17 features (Records for DTOs, Text Blocks, Switch Expressions). Do not use Java 8 style getters/setters for data carriers.
- **Dependency Injection**: Use Constructor Injection (Lombok `@RequiredArgsConstructor` is preferred). Never use Field Injection (`@Autowired` on fields).
- **Controller Layer**:
    - Must be thin. No business logic in Controllers.
    - Use `@RestController` and standard RESTful mappings.
    - Return standardized API response wrappers (e.g., `Result<T>`).
- **Service Layer**:
    - Define interfaces for services (`UserService`), implement in `impl` package (`UserServiceImpl`).
    - Use `@Transactional` only on Service implementation methods that modify data.
- **Database Access**:
    - Use Spring Data JPA or MyBatis-Plus (follow existing module pattern).
    - **Never** write raw SQL strings in Java code. Use Repository methods or XML mappers.
    - Avoid N+1 select problems; use `JOIN FETCH` or EntityGraphs where necessary.

### Error Handling
- Do not swallow exceptions.
- Use Global Exception Handler (`@ControllerAdvice`).
- Throw specific business exceptions (e.g., `ResourceNotFoundException`) rather than generic `RuntimeException`.

### Configuration
- **Spring Cloud**: Use OpenFeign for inter-service communication. Define Feign clients in a dedicated `client` package.
- **Nacos**: Configuration should be externalized. Do not duplicate config in local `application.yml` if it exists in Nacos.

## Frontend Coding Standards (React + TS)

- **Components**: Use Functional Components with Hooks. No Class Components.
- **Typing**:
    - Strict TypeScript. Avoid `any`.
    - Define interfaces for Props and API responses in a separate `types` or `interfaces` file if shared.
- **State Management**:
    - Use React Query (TanStack Query) for server state.
    - Use Zustand or Context API for global client state.
- **Styling**: Use Tailwind CSS (if configured) or CSS Modules. Avoid inline styles.
- **API Calls**: Centralize API calls in `src/api`. Do not use `fetch` or `axios` directly inside components.

## AI-Specific Constraints

### What AI MUST DO
- **Generate Tests**: When creating a new Service or Utility class, generate a corresponding JUnit 5 test class with at least one happy path and one edge case test.
- **Update Docs**: If an API endpoint changes, update the corresponding Swagger/OpenAPI annotations (`@Operation`, `@ApiResponse`).
- **Follow Naming**:
    - Classes: `PascalCase`
    - Methods/Variables: `camelCase`
    - Constants: `UPPER_SNAKE_CASE`
    - Database Tables: `snake_case` (plural)

### What AI MUST NOT DO
- **Do NOT** generate `application.properties` or `bootstrap.yml` content containing real credentials.
- **Do NOT** remove existing comments or Javadoc unless they are factually wrong.
- **Do NOT** upgrade dependency versions in `pom.xml` or `package.json` automatically.
- **Do NOT** create "Helper" or "Utils" classes unless the logic is truly generic and reused more than twice.

## Prompting Strategy for Developers

When prompting the AI for this project, use the following structure:

1.  **Context**: "We are working on the [Module Name] module of Voyra."
2.  **Task**: "Create a [Component Type] that does [Functionality]."
3.  **Constraints**: "Follow the project's Spring Boot 3 standards. Use Java 17 Records for DTOs. Do not use field injection."
4.  **Verification**: "After generating, list the files changed and explain how to test this locally."

## Verification Checklist

Before accepting AI-generated code, verify:
- [ ] Does it compile? (`mvn clean compile` / `npm run build`)
- [ ] Does it follow the package structure?
- [ ] Are there any hardcoded secrets?
- [ ] Did it modify files outside the requested scope?
- [ ] Do unit tests pass?