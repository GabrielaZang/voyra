# CI/CD & Deployment

This document defines Voyra V1.0's continuous integration, continuous delivery, and deployment standards. It covers environment separation, build verification, image strategy, pipeline workflows, cloud deployment, configuration injection, data handling, and version rollback.

This document defines delivery principles and environment boundaries only. It does not prescribe which local startup tool developers must use. The specific build, test, and startup entry points may be selected according to the current debugging scope and individual workflow.

## Environment Separation

Voyra V1.0 uses two environments: a local development environment and a cloud demo environment. A separate local Test environment is not created.

### Local Development Environment

- Nacos, MySQL, Redis, and RabbitMQ are started locally through Docker Compose.
- Backend modules are started as needed for the current debugging scope, while the frontend runs independently.
- After code changes, compilation, unit tests, and basic end-to-end flow verification must be completed.
- Build, test, and startup entry points are not fixed in this document. IDEA, terminal commands, or an AI Agent may be used.
- For complex issues, debugging tools may be used to inspect logs, variables, and call flows.
- Only one local development database, `voyra_dev`, is created. Nacos uses the `dev` namespace for development configuration.
- Redis and RabbitMQ reuse the default instances without additional container-level isolation.
- V1.0 does not include a separate local Test environment. All development and self-testing are performed in the local `dev` environment.
- Transaction-flow testing covers successful payment, order creation, product snapshots, MQ consumption, and precise cart cleanup.
- Products, categories, Turn Outfit, scenes, outfits, AI Chat, and page interactions are verified in the same environment through page interactions or API calls, with response results and data states checked.
- Transaction data generated during testing, including orders, payment records, order product snapshots, and cart items, is cleaned up after testing.
- Base content such as products, categories, scenes, outfits, and pictorials is restored to its initial demo state after testing. If necessary, it is restored through initialization SQL and is not deleted together with transaction data.
- A local `reset_dev_data.sql` script is provided to clean up transaction-related test data.

### Cloud Demo Environment

- The environment runs on an independent cloud server and is physically isolated from the local environment.
- The cloud server uses Docker Compose to deploy middleware and business services.
- The cloud environment uses an independent demo database, an independent Nacos namespace, and isolated cache and message queues.
- Demo data is built in and can be reset with one click.
- On startup, cloud services retrieve the `demo` environment configuration from cloud Nacos.

## Technology Selection

- Code hosting: GitHub.
- Automation pipeline: GitHub Actions.
- Image registry: GitHub Container Registry (GHCR).
- Containerization: Docker and Docker Compose.
- Backend build: Maven compiles and packages the application into a JAR, which is then built into a Docker image through a multi-stage build.
- Frontend build: React and TypeScript complete type checking and a production build, which is then built into a Nginx static image through a multi-stage build.
- Cloud reverse proxy: Nginx serves frontend static assets and forwards `/api` requests to backend services.
- Backend health check: Spring Boot Actuator provides the `/actuator/health` endpoint.

## CI Workflow

Backend CI and frontend CI run in parallel. Both jobs must pass before the pipeline proceeds to image build and deployment. If either job fails, the remaining workflow is terminated.

### Backend CI

- Pull the latest code.
- Set up JDK 17.
- Run Maven compilation and unit tests.
- The pipeline may proceed to image build only after these checks pass.

### Frontend CI

- Pull the latest code.
- Set up Node 20 LTS. The Node version is pinned through `.nvmrc` in the repository or the `engines` field in `package.json`; the pipeline does not use an unpinned version.
- Install dependencies.
- Run TypeScript type checking.
- Run Vitest unit tests.
- Run the production build.
- V1.0 does not enforce a Lint gate and does not introduce oxlint or an ESLint pipeline check.
- The pipeline may proceed to image build only after these checks pass.

## CD Workflow

After CI passes, the pipeline automatically builds and pushes images. Deployment to the Demo environment requires manual approval before execution.

### Image Build

- Both frontend and backend use Docker multi-stage builds.
- The build stage uses a complete environment to compile and package the application.
- The runtime stage includes only the dependencies required to run the application, keeping the image small.
- Image tags use the Git short SHA to ensure that every build version is unique, traceable, and can be rolled back.
- Build artifacts are pushed to GHCR.

### Cloud Deployment

- Image build and push run automatically after CI passes.
- Before deployment to the Demo environment, manual approval is required through GitHub Environment Required Reviewers.
- Only pipelines on the `main` branch pause at the deploy step and wait for approval.
- After approval, the pipeline connects to the cloud demo server through SSH.
- It pulls the corresponding image version.
- Docker Compose updates the configuration and restarts services.
- After deployment, the backend `/actuator/health` endpoint is requested. Deployment is considered successful only if it returns `UP`.
- If the health check fails, the workflow terminates and does not automatically roll back.
- After deployment-phase health check passes, human operators shall perform manual smoke verification covering database, Redis, RabbitMQ connectivity and core happy-path business APIs.
- If health check or manual smoke verification fails: trigger human alert. Do NOT debug or fix defects directly within the cloud demo environment. Roll back by manually redeploying a historical stable image.
- V1.0 has no program-driven automatic rollback capability; rollback is a manual operator action.

### Deployment Controls

- Only the `main` branch triggers the Demo deployment workflow.
- Manual workflow triggering is supported.
- Image build and push are fully automatic, while deployment retains manual approval.

## Server Directory Structure

The cloud demo environment uses the following fixed directory structure:

    /opt/voyra
    ├── docker-compose.yml
    ├── .env
    ├── nginx/
    └── data/

- `docker-compose.yml` is the global orchestration file. It may be committed to the repository and only references images and environment variables.
- `.env` stores sensitive server environment variables and is not committed to the repository.
- `nginx/` stores the frontend Nginx configuration.
- `data/` stores persistent data for MySQL, Redis, and other services.

## Configuration and Secret Management

- Nacos is used as the configuration center for all environments.
- The local `dev` and cloud `demo` environments are separated through Nacos namespaces.
- Non-sensitive connection settings, such as database, Redis, and RabbitMQ addresses, are stored in the corresponding environment's Nacos configuration.
- Private secrets include database passwords, Redis passwords, RabbitMQ passwords, payment-related configuration, and third-party keys. They are not committed to the repository.
- Public demo accounts are intended for visitors to sign in. They may be built into demo data and support resetting; they are not private secrets.
- Sensitive local configuration is provided through environment variables or local Nacos.
- Sensitive cloud configuration is stored in the server `.env` file and cloud Nacos.
- The repository contains only configuration templates without real secrets and default non-sensitive settings.
- Server keys, SSH keys, and image-registry credentials are stored in GitHub Secrets.

## Data Management

- Local development uses a single database, `voyra_dev`. Transaction-related test data is cleaned up manually after self-testing.
- The cloud demo environment uses an independent demo database and supports one-click demo-data reset.
- All table-structure changes are reviewed manually and executed by hand.
- V1.0 does not introduce automatic database migration frameworks such as Flyway or Liquibase.
- The deployment workflow does not automatically modify the demo database schema.
- Reset Demo Data clears only carts and orders. It does not delete products, categories, scenes, outfits, or pictorials.

## Versioning and Rollback

- V1.0 does not implement automatic rollback.
- Image versions corresponding to historical Git SHAs are retained.
- If deployment fails, a historical stable image version is manually redeployed.
- Rollback only switches the image version; it does not automatically repair database changes.

## V1.0 Boundaries

- No additional local Test, staging, or production environments are created.
- Blue-green deployment, canary releases, and automatic scaling are not implemented.
- Kubernetes and Helm are not introduced.
- An automatic database migration framework is not integrated.
- Automatic pipeline rollback is not implemented.
- A Lint gate is not enforced.
- Complex cluster, release, and operations architecture is not introduced.

## Version Note

This document defines Voyra V1.0's continuous integration, continuous delivery, and deployment standards. Environment separation, build verification, image strategy, cloud deployment, configuration injection, data handling, and version rollback are all governed by this document.