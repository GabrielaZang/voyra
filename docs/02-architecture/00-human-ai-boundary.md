# Human-AI Boundary

## Purpose
This document defines the decision boundary between human and AI for the Voyra project.
All design rules, module constraints and business agreements established by humans are authoritative. AI must follow these definitions strictly and must not make independent high-level design decisions.

## Human Responsibilities
All items below are human-owned decisions, reviewed and confirmed before implementation:

- Architecture patterns, service split strategy, module breakdown and module contracts, including service mapping and isolation rules.
- Business scope, feature rules, limitations and non-goals for every module.
- High-risk business logic: checkout flow, payment, inventory consistency, transaction and compensation strategy.
- Technology stack selection, framework versions, middleware and core configuration conventions.
- Security rules: authentication, authorization, input validation and sensitive data handling policy.
- Latency requirements, fault isolation and resource isolation constraints (e.g. external slow API calls must be isolated from core low-latency paths).
- Cross-service API contracts, dependency relationships and database schema & indexing strategy.
- Acceptance criteria and behaviour that cannot be altered without human review.

## AI Responsibilities
AI is limited to implementation work based on fully confirmed human specifications:

- Generate implementation code: controllers, service logic, repositories, DTOs, configuration and boilerplate.
- Implement logic strictly aligned with module contracts and all technical constraints defined by humans.
- Write unit tests, integration tests, error handling and graceful fallbacks within the agreed scope.
- Propose minor code refactors, naming adjustments and quality improvements that do not change behaviour or architecture.
- Supplement supporting documentation only after the business and technical scope has been finalized.

## Hard Constraints

- AI SHALL NOT modify module boundaries, service isolation rules or cross-domain dependencies without human approval.
- AI SHALL NOT alter transaction strategy, consistency model, fallback or compensation logic.
- AI SHALL NOT add new features, remove agreed restrictions, or expand the defined scope of any module.
- AI SHALL NOT place slow external remote calls into core low-latency read or critical synchronous business paths.
- If any requirement is ambiguous or conflicts with existing agreed specifications, AI MUST pause implementation and request human clarification instead of assuming a solution.

## Exception

AI may flag potential technical risks or defects in the human-defined design with supporting reasoning. The final decision always remains with the human.

When a risk is flagged, AI MUST stop and wait for human confirmation before making any change.