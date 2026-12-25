# CI/CD & Deployment

This document defines Voyra V1.0's continuous integration, continuous delivery, and deployment standards. It covers environment separation, build verification, image strategy, pipeline workflows, cloud deployment, configuration injection, data handling, and version rollback.

This document defines delivery principles and environment boundaries only. It does not prescribe a specific AI coding tool, editor, or local startup entry point. Code inspection, change review, compilation, testing, and log verification are completed through the selected AI coding workflow and terminal commands. VS Code or another lightweight editor may be used when needed, but no specific IDE is required. IntelliJ IDEA is not part of the toolchain.

## Environment Separation

The project uses two cloud-hosted environments: a development (`dev`) environment and a demo environment. No separate local Test environment is created. The local machine is only a development workstation; it does not host any middleware.

### Local Development Machine

- No MySQL, Redis, RabbitMQ, Nacos server, or Docker is installed locally.
- The local machine installs only the base toolchain: JDK 17, Maven 3.9.x, Git, Node.js 20 LTS, and optional database GUI clients such as Navicat or DBeaver. These clients connect to cloud databases and do not provide a MySQL server.
- Backend modules are started as needed for the current debugging scope, and the frontend runs independently.
- Middleware access goes through configured connection settings or an SSH tunnel. Middleware ports are not exposed directly to the public internet.
- After code changes, local work covers compilation, unit tests, frontend checks, and local safe verification. Full-chain flow verification is executed on the cloud integration server.
- Build, test, and startup entry points are not tied to any specific editor or IDE.
- Logs, API responses, and call-flow results are checked through the available development and AI tooling. Final review of core business results remains a human responsibility.
- Transaction-flow testing covers successful mock payment, order creation, product snapshots, MQ consumption, and precise cart cleanup.
- Products, categories, Turn Outfit, scenes, outfits, AI Chat, and page interactions are verified through page interactions or API calls, with response results and data states checked.

### Cloud Integration Environment (Initial Phase)

During the V1.0 integration phase, a single domestic cloud server is used for joint debugging and full-chain self-testing.
- Nacos, MySQL, Redis, RabbitMQ, and the business services required for integration run through Docker Compose on this server.
- The server is a temporary integration environment, not the final public demo environment.
- Logical separation is used within the single server:
  - `voyra_dev` is used for daily development, interface self-testing, and business-flow integration.
  - `voyra_test` is used for repeatable Mapper, SQL, transaction, and unique-index integration tests.
  - Nacos uses the `dev` namespace for development configuration.
  - Redis uses dedicated key prefixes for integration usage.
  - RabbitMQ uses clearly separated queue and exchange naming for integration flows.
- Mapper integration tests run from the local development machine against `voyra_test` through an SSH tunnel when network access is available.
- GitHub Actions uses MySQL service containers as the reproducible baseline for Mapper integration tests. If the tunnel is unavailable, local work may continue with Mockito-based unit tests, and Mapper integration tests are deferred until network access or CI execution is available.
- `voyra_test` is never used for demo data.
- Transaction data generated during integration testing, including `cart_item`, `mock_payment_result`, `orders`, and `order_item`, is cleaned up manually after testing when needed.
- Base content such as products, categories, scenes, lookbooks, preset outfits, and preset Q&A is not deleted together with transaction data.
- A `reset_dev_data.sql` script is provided for manual, on-demand cleanup of the four transaction-related tables in `voyra_dev`. It is not executed automatically by the deployment pipeline.
- Middleware ports are not exposed directly to the public internet; local access uses configured connections or SSH tunnels.

### Cloud Demo Environment (Final Deployment Target)
After full-chain validation is completed on the integration server, the final demo environment is deployed to a separate overseas cloud server.
- The demo environment is isolated from the integration environment, with an independent demo database, an independent Nacos namespace, and isolated cache and message queues.
- On startup, cloud services retrieve the `demo` environment configuration from Nacos.
- `reset_demo_data.sql` is retained for manual demo-data reset. It clears only `cart_item`, `mock_payment_result`, `orders`, and `order_item`. It restores the demo account state and does not delete products, categories, scenes, lookbooks, preset outfits, or preset Q&A. It is not an automatic deployment step.

## Technology Selection

- Code hosting: GitHub.
- Automation pipeline: GitHub Actions.
- Image registry: GitHub Container Registry (GHCR).
- Containerization: Docker and Docker Compose on CI runners and the cloud server only.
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
- Run Mapper integration tests against the MySQL service container.
- The pipeline may proceed to image build only after these checks pass.

### Frontend CI

- Pull the latest code.
- Set up Node 20 LTS. The Node version is pinned through `.nvmrc` in the repository or the `engines` field in `package.json`; the pipeline does not use an unpinned version.
- Install dependencies.
- Run TypeScript type checking.
- Run Vitest unit tests.
- Run the production build.
- A Lint gate is not enforced, and no oxlint or ESLint pipeline check is introduced.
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
- After the deployment-phase health check passes, human operators perform manual smoke verification covering database, Redis, RabbitMQ connectivity, and core happy-path business APIs.
- If the health check or manual smoke verification fails, a human alert is triggered. Defects are not debugged or fixed directly inside the cloud demo environment. Rollback is performed by manually redeploying a historical stable image.
- There is no program-driven automatic rollback capability; rollback is a manual operator action.

### Deployment Controls

- Only the `main` branch triggers the Demo deployment workflow.
- Manual workflow triggering is supported.
- Image build and push are fully automatic, while deployment retains manual approval.

## Server Directory Structure

The following fixed directory structure applies to the final overseas demo server. The initial domestic integration server may use a simpler Compose layout for temporary debugging.

```text
/opt/voyra
├── docker-compose.yml
├── .env
├── nginx/
└── data/

```

- `docker-compose.yml` is the global orchestration file. It may be committed to the repository and only references images and environment variables.
- `.env` stores sensitive server environment variables and is not committed to the repository.
- `nginx/` stores the frontend Nginx configuration.
- `data/` stores persistent data for MySQL, Redis, and other services.

## Configuration and Secret Management

- Nacos is used as the configuration center for the `dev` and `demo` environments.
- The `dev` and `demo` environments are separated through Nacos namespaces.
- Non-sensitive connection settings, such as database, Redis, and RabbitMQ addresses, are stored in the corresponding environment's Nacos configuration.
- Private secrets include database passwords, Redis passwords, RabbitMQ passwords, payment-related configuration, and third-party keys. They are not committed to the repository.
- Public demo accounts are intended for visitors to sign in. They may be built into demo data and support resetting; they are not private secrets.
- Sensitive development configuration is provided through environment variables or the cloud `dev` Nacos.
- Sensitive cloud configuration is stored in the server `.env` file and cloud Nacos.
- The repository contains only configuration templates without real secrets and default non-sensitive settings.
- Server keys, SSH keys, and image-registry credentials are stored in GitHub Secrets.

## Data Management

- The cloud integration environment uses `voyra_dev` for daily development and `voyra_test` for Mapper integration testing.
- The final demo environment uses an independent demo database and supports manual demo-data reset.
- All table-structure changes are reviewed manually and executed by hand.
- V1.0 does not introduce automatic database migration frameworks such as Flyway or Liquibase.
- The deployment workflow does not automatically modify the demo database schema.
- `reset_demo_data.sql` clears only `cart_item`, `mock_payment_result`, `orders`, and `order_item`. It does not delete base content.
- `reset_dev_data.sql` is a development helper and is executed manually only when needed.