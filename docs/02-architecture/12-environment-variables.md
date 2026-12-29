# Environment Variables

This document records the environment-variable and port baseline for the current `voyra-bootstrap` deployment baseline. It does not define middleware credentials; database, Redis, RabbitMQ, and Nacos configuration remains governed by `06-config-management.md`.

## Scope

- Spring profiles: `application-dev.yml` for local development and `application-docker.yml` for container deployment.
- Container files: `backend/voyra-bootstrap/Dockerfile` and `backend/docker-compose.yml`.
- The compose file defines only the `voyra-bootstrap` application service. Middleware services are intentionally not included in this baseline.

## Required Environment Variables

No environment variable is mandatory for the current baseline. All variables have defaults and may be omitted.

| Variable | Required | Default | Scope | Description |
| --- | --- | --- | --- | --- |
| `SPRING_PROFILES_ACTIVE` | No | unset (base `application.yml` only) | Local run, Docker Compose | Selects the Spring profile. Use `dev` for local development. `docker-compose.yml` sets it to `docker`. |
| `SERVER_PORT` | No | `8080` | Spring Boot application | HTTP listen port used by `application-dev.yml` and `application-docker.yml`. `docker-compose.yml` sets it to `8080` inside the container. |
| `APP_PORT` | No | `8080` | Docker Compose host port mapping | Host port mapped to container port `8080` (`${APP_PORT:-8080}:8080`). |

## Port Settings

- Application default HTTP port: `8080`, defined in `application.yml` and preserved by both profile files through `${SERVER_PORT:8080}`.
- Container listen port: `8080`, declared by `EXPOSE 8080` in the Dockerfile and set by `SERVER_PORT=8080` in `docker-compose.yml`.
- Host publish port: `8080` by default; override with `APP_PORT` when running Docker Compose.
- Health endpoints: `/api/health` (application) and `/actuator/health` (Actuator).

## Local Development

Run with the `dev` profile to apply `application-dev.yml`:

```bash
SPRING_PROFILES_ACTIVE=dev ./mvnw.cmd spring-boot:run
```

`application-dev.yml` enables `DEBUG` logging for `com.voyra` and keeps the HTTP port overridable through `SERVER_PORT`.

## Docker Deployment

`docker-compose.yml` activates the `docker` profile and runs the packaged JAR built by the Dockerfile:

```bash
docker compose up --build
```

`application-docker.yml` keeps `INFO` logging for `com.voyra` and the HTTP port overridable through `SERVER_PORT`. Real credentials for future middleware must be supplied through runtime environment variables or the server `.env` file and must not be committed to the repository.
