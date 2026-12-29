# AGENTS

## File Purpose

- Voyra is a scene-driven outfit exploration and shopping product. See the root README for the overview.
- This file contains only AI constraints, the document index, conflict handling, pre-commit checks, and essential terminology. Detailed rules remain in the authoritative documents.
- AI organizes requirements, implements code, writes tests, checks consistency, and reports discrepancies. Humans confirm business scope, rules, values, state transitions, outcomes, and final acceptance.

## Hard Constraints

- Do not decide business scope, rules, values, state transitions, or exception outcomes independently.
- Do not use draft/pending content or deprecated features as implementation references.
- Do not expand V1.0 scope or restore removed features.
- On uncovered conflicts, stop implementation and report them.
- If a human instruction conflicts with a finalized document, report it and wait for confirmation before executing it and updating related docs.
- Do not bypass business-rule confirmation, high-risk logic boundaries, or test red lines.
- Do not add unauthorized fallback, retry, compensation, or direct access to another service's tables.
- Do not change business rules or expected assertions just to pass tests.
- Get human confirmation before creating files, changing public interfaces, events, or table structures, or adding dependencies.
- Follow the authoritative documents listed in the Document Index for specific rules.
- With explicit human instructions, AI may make ordinary changes, commit, rebase, and squash.
- Rewriting history, handling critical conflicts, or changing commit structure requires explicit human instructions.
- Humans perform the final Pull Request (PR) merge; AI must not close a PR.

## Document Index

### 03-development-standards

- `03-development-standards01-ai-coding-guidelines.md` — AI permissions and confirmation boundaries.
- `03-development-standards03-business-rule-standards.md` — business-rule writing, numbering, ownership, changes, and deprecation.
- `03-development-standards04-ai-collaboration-workflow.md` — collaboration phases, responsibilities, and confirmation points.

### 02-architecture

- `02-architecture00-human-ai-boundary.md` — human and AI responsibility boundary.
- `02-architecture02-engineering-baseline.md` — test scope, layering, verification types, and L1–L4.
- `02-architecture07-logging-tracing.md` — logging configuration, TraceId, MDC and distributed tracing rules.
- `02-architecture08-high-risk-logic.md` — idempotency, retries, compensation, and cross-service failures.
- `02-architecture09-coding-rules.md` — naming, layering, exceptions, transactions, dependency injection, and messaging.
- `02-architecture10-ci-cd-deployment.md` — CI pipeline, deployment, smoke-test and rollback procedures.
- `02-architecture11-cache-strategy.md` — cache selection, key naming, TTL, invalidation, consistency, risk protection, and module cache policies.
- `02-architecture12-environment-variables.md` — environment-variable baseline, Spring profiles, and port settings.

### Pending path confirmation

- Module Contracts — fixed path pending.
- Product Documentation — fixed path pending.

## Conflict Handling

- Business-rule standards: `03-development-standards03-business-rule-standards.md`.
- Concrete business rules: the corresponding module contract.
- Verification types and L1–L4 mapping: `02-architecture02-engineering-baseline.md`.
- High-risk logic: `02-architecture08-high-risk-logic.md`.
- Code rules: `02-architecture09-coding-rules.md`.
- If product documentation conflicts with a module contract, the module contract defines the constraint; revise product documentation from the confirmed result.
- Human and AI responsibility boundary: `02-architecture00-human-ai-boundary.md`.

## Minimum Pre-Commit Checks

- Code and test assertions match confirmed module contracts and business rules.
- No unresolved conflicts remain among product docs, module contracts, code, and tests.
- No unauthorized fallback, retry, compensation, or cross-service table access.
- New files, public interfaces, events, table structures, and dependency changes have human confirmation.
- `Commit Message` states relevant rule numbers, change type, and summary.
- No unrelated changes or temporary debugging code.
- Rebase, squash, history rewrite, critical conflict handling, or commit-structure changes have explicit human instructions.
- Final PR merge is performed by humans; PR is not closed by AI.

## Terminology

- Both `by humans` and `by a developer` are acceptable; `developer confirmation` means confirmation by a developer. Keep wording consistent within a document.
- Do not use `by Developer` unless `Developer` is a formally defined role.
- Keep `human` in `human-AI collaboration` and `human-AI boundary`.
- Do not batch-replace existing `by humans` wording in finalized documents.
- Write `Pull Request (PR)` on first mention, then use `PR`.
- Use `Commit Message`, `fallback`, `retry`, `compensation`, `module contract`, and `product documentation` consistently.