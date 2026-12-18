# Module Contract Overview

This directory contains the official contract documents for all business modules in Voyra V1.0. It serves as the **single source of truth** for collaboration across product, frontend, backend, and AI-assisted development.

All module documents standardize business boundaries, capability scopes, entity definitions, dependencies, API scopes, hard business rules, and acceptance criteria. They strictly lock the V1.0 scope to prevent any scope creep.

## Purpose

- Define the two-tier independent decomposition logic between **Product Business Modules** and **Backend Microservices**.
- Standardize the structure, naming conventions, field definitions, and constraint paradigms for all module documents across the project.
- Unify manual architectural decision boundaries, constraining AI to act solely as an implementer rather than a solution architect.
- Serve as the baseline reference for subsequent coding, database schema generation, API development, and self-testing/acceptance.

## Reading Order (Fixed)

> **Note:** M-prefixed identifiers represent product business module numbers. They are completely independent of the backend microservice numbering system. The authoritative mapping is defined in `00-service-mapping.md`.

- `00-service-mapping.md` — Master mapping table: Business Modules ↔ Backend Microservices (**Must read first**)
- `M01 Global Layout`
- `M02 Product Discovery`
- `M03 Cart`
- `M04 Checkout & Payment`
- `M05 User Account`
- `M06 Turn Outfit`
- `M07 Order`

## Global Conventions (Applicable to All Modules)

### Standardized Document Structure
Every module contract must strictly follow this fixed 9-section top-level structure. `Core Entities` is standardized as a sub-section under `Domain & Service Mapping`:

- Overview
- Business Scope
- Non-Goals / Limitations
- Domain & Service Mapping
  - Sub-section: Core Entities
- External Dependencies
- API Contracts
- Business Rules and Hard Constraints
- Acceptance Criteria
- Pending Items

### Engineering & Field Standards
- All entity and API fields must uniformly use **camelCase**.
- Monetary fields must be strictly bound to a `currency` field to ensure future extensibility.
- Business sequence numbers and display IDs must **never** expose database auto-increment primary keys.
- All "incomplete, pending UI, or pending content" requirements must be consolidated under **Pending Items** and must not block the V1.0 release.

### Frontend Styling Standards
- Frontend pages use **Tailwind CSS** for layout and base styling.
- shadcn/ui may be used selectively for standard interactive components.
- Icons use `lucide-react`.
- Business-specific layouts, including lookbook-style outfit presentation, are implemented directly.
- Final colors, fonts, spacing tokens, and dark mode behavior are not fixed in module contracts.

### Backend Persistence Standards
- Backend data access uses native MyBatis for single-table CRUD, pagination, and required SQL queries.
- MyBatis-Plus is not included in the V1.0 technical stack.
- Detailed mapper and SQL design belongs to the corresponding service technical design document.

### Core Architecture Principles (Crucial)
**Product Modules ≠ Backend Microservices**
- **Frontend/Product Perspective:** Decomposed by business modules (M01–M07).
- **Backend Architecture Perspective:** A single product module may be split into multiple independent microservices.
- The two-tier decomposition logic is completely independent; their mapping relationships are uniformly recorded in `00-service-mapping.md`.

### Strict Constraints for AI Collaboration
- Architectural decomposition, business rules, module boundaries, and high-risk logic (including payment flows, authentication, data deletion, and state machine transitions) are **strictly determined by human decision-making**.
- AI is responsible **only** for code implementation, API coding, and entity realization.
- **Zero-tolerance for hallucination:** AI is strictly prohibited from **unilaterally** extending capabilities, adding undocumented logic, or inventing state machines.

## V1.0 Core Business Constraints

- **Order Creation:** Orders are persisted only after successful payment. There are no provisional or pending-payment orders.
- **Invalid or Unpublished Content:** Delisted, deleted, or unpublished content is not returned in normal list results. Direct detail access follows the corresponding module contract and returns empty data or an appropriate not-found response rather than a server error.
- **Access Control:** Public content is viewable without authentication. Core transaction pages and order pages require login. Logged-out users cannot access them, and users may only access order data permitted by the current authenticated session.
- **Outfit and Recommendation Content:** V1.0 does not include personalized recommendation algorithms. Scenario and outfit content is returned by the backend; outfit refresh may use backend random selection with frontend exclusion of previously shown IDs. AI Chat only matches preset Q&A and does not generate fashion content in real time.
- **Order Read-Only Behavior:** Order records are read-only within the V1.0 application flow. V1.0 does not provide user-facing update or deletion actions. Demo data reset is handled separately and is not part of the order workflow.
- **Currency:** V1.0 operates on a single default platform currency. A `currency` field must be persisted alongside every monetary value to maintain contract and data consistency.