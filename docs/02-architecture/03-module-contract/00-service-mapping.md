# Service Mapping: Business Modules to Backend Services

## Purpose

This document records how each business module defined in `02-module-breakdown.md` maps to backend Spring Boot services within Voyra V1.0. It acts as the authoritative implementation reference and prevents backend code from being built against incorrect service boundaries.

## Mapping Principles

- Business modules are defined from a product-facing capability perspective and do not necessarily map one-to-one to backend services.
- A single business module may be implemented by one or more isolated backend services, based on change frequency, latency requirements, and fault-isolation needs.
- Each service owns its own data, business logic, and API contracts. Cross-service communication happens through agreed APIs or message queues.
- The gateway serves as the unified entry point for routing, authentication, and other cross-cutting concerns; it does not host business logic.

## Mapping Table

| Module ID | Business Module | Backend Service | Notes |
| :--- | :--- | :--- | :--- |
| M01 | Global Layout | Frontend + API Gateway | No dedicated backend service. The navigation bar, footer, and global UI shell are rendered on the frontend; gateway routing and authentication are handled at the gateway layer. |
| M02 | Product Discovery | Product Service | Manages categories, subcategory filters, search, recommendation lists, and product detail; this is a low-latency read path. |
| M03 | Cart | Cart Service | Manages cart line items, selection state, quantity adjustments and deletions, plus the 10-line-item cap. Cart state is validated server-side. |
| M04 | User Account | User & Auth Service | Handles demo-account login, logout, session state and demo-data reset. No personal-center or profile-editing page is in scope for V1.0. |
| M05 | Checkout | Order Service | Handles order settlement, amount summarization, fixed shipping address, mock payment initiation and payment-success processing. |
| M06 | Turn Outfit | Lookbook Service + Turn Service + AI Chat Service | One unified product business module split into three independent runtime services; see the isolation note below. |
| M07 | Order | Order Service | Responsible only for read-only access to the paid-order list and order details. |

## M06 Isolation Note

The Turn Outfit covers three separate responsibilities implemented by three isolated backend services with strict boundary rules:

- **Lookbook Service**: Lookbook card listing, lookbook details and lookbook content queries. This holds static outfit content primarily maintained by operations.
- **Turn Service**: Scene list, outfit scenario switching, outfit sets under each scenario, outfit details, and product items attached to an outfit. This is the core capability of the project and must maintain low latency and stable responses.
- **AI Chat Service**: Matches preset Q&A, handles quick prompts and all external LLM calls. It maintains its own thread pool, timeout rules, circuit breaker, and fallback policy.

The three data paths do not block one another. If any of the Lookbook, scene-outfit or AI chat components suffers latency or failure, the remaining pages continue loading normally, with only the affected component degrading gracefully.

## Service Ownership Rules

- Each row in the table corresponds to one business module. Where a module contains multiple independent service capabilities, multiple backend services may be listed on the same row. Ownership must be resolved in the corresponding module contract in advance.
- If a feature appears to belong to two services, ownership of that data or logic belongs to another service.
- This mapping forms the V1.0 baseline. Any future service split or merge must update this document and the module contracts affected by the change.