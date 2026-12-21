# Development Standards

## Purpose and Scope

This directory defines the collaboration and engineering execution standards for the Voyra project. It covers:

- How humans and AI collaborate across requirements, documentation, code, testing, and commits.
- Test scope, verification methods, and L1–L4 AI verification permissions.
- How business rules are written, numbered, assigned, changed, and deprecated.
- How code naming, layering, exceptions, transactions, and message consumption are handled.
- Implementation boundaries for high-risk logic, inclu# Development Standards

## Purpose and Scope

This directory defines the collaboration and engineering execution standards for the Voyra project. It covers:

- How humans and AI collaborate across requirements, documentation, code, testing, and commits.
- Test scope, verification methods, and L1–L4 AI verification permissions.
- How business rules are written, numbered, assigned, changed, and deprecated.
- How code naming, layering, exceptions, transactions, and message consumption are handled.
- Implementation boundaries for high-risk logic, including idempotency, retries, compensation, and cross-service failures.

This directory does not:

- Maintain the project's complete list of current business rules.
- Duplicate module contracts, cache strategies, or technology-stack conclusions defined in `02-architecture`.
- Replace product documentation that describes user-perceivable experiences.
- Repeatedly maintain the same detailed rule across multiple documents.

Specific business rules are governed by the corresponding module contracts. User-perceivable product experiences are governed by product documentation.

## Document Index

### Documents in This Directory

- `01-ai-coding-guidelines.md`
  - Defines the operations AI may perform within the current business context.
  - Defines confirmation boundaries for creating new files, modifying type definitions, expanding task scope, and similar actions.
  - Does not redefine fallback behavior, compensation, magic values, TODO formats, or test red lines.

- `02-engineering-baseline.md`
  - Defines test scope, test layers, and verification methods.
  - Defines the L1–L4 AI verification permission levels.
  - Maintains the mapping between business-rule verification types and L1–L4 levels.

- `03-business-rule-standards.md`
  - Defines how business rules are written, numbered, assigned, changed, and deprecated.
  - Specifies the fields required for each business rule.
  - Does not store the complete set of confirmed business rules for each module.

- `04-ai-collaboration-workflow.md`
  - Defines the collaboration flow for requirement discovery, product documentation updates, module contract updates, code implementation, testing, pre-commit checks, and merging.
  - Defines human and AI responsibilities, confirmation points, stopping conditions, and exception handling for each stage.

### Documents in the Architecture Directory

The following files are located under `02-architecture/`, not in this directory:

- `02-architecture/08-high-risk-logic.md`
  - Defines implementation boundaries for high-risk logic, including idempotency, retries, compensation, and cross-service failures.
  - Requires confirmation by humans for changes to high-risk logic.

- `02-architecture/09-coding-rules.md`
  - Defines rules for code naming, layering, exceptions, transactions, dependency injection, and message consumption.
  - Serves as the authoritative source for code implementation and code review.

### Top-Level Boundary Document

- `00-human-ai-boundary.md` (path to be confirmed)
  - Defines the top-level responsibility boundary between humans and AI.

Detailed architecture rules remain governed by the corresponding documents under `02-architecture/`. This directory only supplements development execution standards and does not duplicate architecture conclusions.

## Path Reference Convention

To avoid ambiguity between the file `02-engineering-baseline.md` and the directory `02-architecture/`, always use full paths when referencing them:

- Documents in this directory: `02-engineering-baseline.md`
- Architecture directory: `02-architecture/`
- Architecture document: `02-architecture/08-high-risk-logic.md`
- Architecture document: `02-architecture/09-coding-rules.md`

## Authoritative Hierarchy

When documents are inconsistent, apply the following boundaries:

- Standards for writing, numbering, assigning, and changing business rules are governed by `03-business-rule-standards.md`.
- The content of specific business rules is governed by the corresponding module contract.
- Test layers, verification types, and the mapping to L1–L4 permissions are governed by `02-engineering-baseline.md`.
- Implementation boundaries for high-risk logic are governed by `02-architecture/08-high-risk-logic.md`.
- Code naming, layering, exceptions, transactions, and message-consumption rules are governed by `02-architecture/09-coding-rules.md`.
- The staged collaboration flow and confirmation points between humans and AI are governed by `04-ai-collaboration-workflow.md`.
- The top-level responsibility boundary between humans and AI is governed by `00-human-ai-boundary.md`. It becomes a valid authoritative source only after the file is confirmed to exist and its path is verified.
- The hard-constraint summary and document index at the project entry point are governed by `AGENTS.md`.

If the way verification requirements are written in a module contract conflicts with `03-business-rule-standards.md`, the field structure and writing rules in 03 take precedence.

If the mapping between verification types and L1–L4 levels is unclear, `02-engineering-baseline.md` takes precedence. Humans must confirm the mapping and update `02-engineering-baseline.md`; rule authors must not determine it independently.

If product documentation conflicts with a module contract over the same specific business rule, the module contract determines the business constraint. Product documentation must be updated to reflect the confirmed rule.

If requirements, product documentation, module contracts, code, and tests conflict, AI must stop implementation and report the discrepancy. It must not independently select one document as the implementation basis.

A real-time instruction from a human during the current task may adjust the task direction. If that instruction conflicts with finalized documentation, AI must first report the conflict and wait for confirmation. Only after confirmation may it follow the new direction and update the relevant documentation.

Human instructions must not be used to bypass business-rule confirmation, high-risk logic boundaries, test red lines, or merge requirements.

## Detailed Rule Maintenance Principles

- Each detailed rule is fully defined only once in its authoritative document.
- Other documents reference it by file name and rule number instead of duplicating its full content.
- `AGENTS.md` keeps only a summary of hard constraints and a document index; it does not expand detailed rules.
- Module contracts store specific business rules. `03-business-rule-standards.md` only defines how those rules should be written.
- `02-engineering-baseline.md` maintains the mapping between test verification types and L1–L4 levels. `03` does not determine L levels on its own.
- `04-ai-collaboration-workflow.md` defines collaboration stages and confirmation points. It does not redefine test permissions, coding standards, or high-risk logic.

## How to Use These Documents

- Before starting any task, consult `01-ai-coding-guidelines.md` to confirm AI's permitted operations and confirmation boundaries.
- Before starting a development task, identify whether it concerns requirements, product documentation, module contracts, code implementation, testing, or the commit stage.
- When writing business rules, follow `03-business-rule-standards.md` and place the specific rules in the corresponding module contract.
- When writing or executing tests, consult `02-engineering-baseline.md` to confirm the verification type and permitted L level.
- When writing code, follow `02-architecture/09-coding-rules.md`.
- When working with idempotency, retries, compensation, or cross-service failures, consult `02-architecture/08-high-risk-logic.md`.
- When working with MQ, caching, security, or API maintenance, consult the corresponding document under `02-architecture/` directly.
- New files, public API changes, event-structure changes, table-structure changes, or new dependencies must first be confirmed by humans.
- Before committing, check whether requirements, product documentation, module contracts, code, and tests are consistent.
- Use “Commit Message” or “commit message” consistently when referring to submission messages.
- If a conflict is found, stop implementation, report the documents involved and the available options, and wait for confirmation by humans.

## Content Not Yet Documented Separately

For V1.0, the following topics are not maintained as separate specification documents:

- MQ usage standards.
- Cache usage standards.
- Security implementation standards.
- API maintenance standards.

MQ and caching remain governed by the corresponding documents under `02-architecture/`. Security and API maintenance are currently not covered by separate standards. Relevant rules may be added to `02-architecture/` as needed.

## Change Requirements

- When AI operation permissions or confirmation boundaries change, update `01-ai-coding-guidelines.md`.
- When the top-level responsibility boundary between humans and AI changes, update `00-human-ai-boundary.md` after that file is confirmed.
- When a specific business rule changes, update the owning module contract and check product documentation, related rules, and affected tests.
- When standards for writing business rules change, update `03-business-rule-standards.md`.
- When test layers, verification types, or the L1–L4 mapping change, update `02-engineering-baseline.md`.
- When coding rules change, update `02-architecture/09-coding-rules.md`.
- When high-risk logic boundaries change, update `02-architecture/08-high-risk-logic.md`.
- When collaboration stages or confirmation points change, update `04-ai-collaboration-workflow.md`.
- After documentation changes, check whether the summary and index in `AGENTS.md` remain accurate.
- The Commit Message should state the affected rule numbers, change type, and change summary.ding idempotency, retries, compensation, and cross-service failures.

This directory does not:

- Maintain the project's complete list of current business rules.
- Duplicate module contracts, cache strategies, or technology-stack conclusions defined in `02-architecture`.
- Replace product documentation that describes user-perceivable experiences.
- Repeatedly maintain the same detailed rule across multiple documents.

Specific business rules are governed by the corresponding module contracts. User-perceivable product experiences are governed by product documentation.

## Document Index

### Documents in This Directory

- `01-ai-coding-guidelines.md`
  - Defines the operations AI may perform within the current business context.
  - Defines confirmation boundaries for creating new files, modifying type definitions, expanding task scope, and similar actions.
  - Does not redefine fallback behavior, compensation, magic values, TODO formats, or test red lines.

- `02-engineering-baseline.md`
  - Defines test scope, test layers, and verification methods.
  - Defines the L1–L4 AI verification permission levels.
  - Maintains the mapping between business-rule verification types and L1–L4 levels.

- `03-business-rule-standards.md`
  - Defines how business rules are written, numbered, assigned, changed, and deprecated.
  - Specifies the fields required for each business rule.
  - Does not store the complete set of confirmed business rules for each module.

- `04-ai-collaboration-workflow.md`
  - Defines the collaboration flow for requirement discovery, product documentation updates, module contract updates, code implementation, testing, pre-commit checks, and merging.
  - Defines human and AI responsibilities, confirmation points, stopping conditions, and exception handling for each stage.

### Documents in the Architecture Directory

The following files are located under `02-architecture/`, not in this directory:

- `02-architecture/08-high-risk-logic.md`
  - Defines implementation boundaries for high-risk logic, including idempotency, retries, compensation, and cross-service failures.
  - Requires confirmation by humans for changes to high-risk logic.

- `02-architecture/09-coding-rules.md`
  - Defines rules for code naming, layering, exceptions, transactions, dependency injection, and message consumption.
  - Serves as the authoritative source for code implementation and code review.

### Top-Level Boundary Document

- `00-human-ai-boundary.md` (path to be confirmed)
  - Defines the top-level responsibility boundary between humans and AI.

Detailed architecture rules remain governed by the corresponding documents under `02-architecture/`. This directory only supplements development execution standards and does not duplicate architecture conclusions.

## Path Reference Convention

To avoid ambiguity between the file `02-engineering-baseline.md` and the directory `02-architecture/`, always use full paths when referencing them:

- Documents in this directory: `02-engineering-baseline.md`
- Architecture directory: `02-architecture/`
- Architecture document: `02-architecture/08-high-risk-logic.md`
- Architecture document: `02-architecture/09-coding-rules.md`

## Authoritative Hierarchy

When documents are inconsistent, apply the following boundaries:

- Standards for writing, numbering, assigning, and changing business rules are governed by `03-business-rule-standards.md`.
- The content of specific business rules is governed by the corresponding module contract.
- Test layers, verification types, and the mapping to L1–L4 permissions are governed by `02-engineering-baseline.md`.
- Implementation boundaries for high-risk logic are governed by `02-architecture/08-high-risk-logic.md`.
- Code naming, layering, exceptions, transactions, and message-consumption rules are governed by `02-architecture/09-coding-rules.md`.
- The staged collaboration flow and confirmation points between humans and AI are governed by `04-ai-collaboration-workflow.md`.
- The top-level responsibility boundary between humans and AI is governed by `00-human-ai-boundary.md`. It becomes a valid authoritative source only after the file is confirmed to exist and its path is verified.
- The hard-constraint summary and document index at the project entry point are governed by `AGENTS.md`.

If the way verification requirements are written in a module contract conflicts with `03-business-rule-standards.md`, the field structure and writing rules in 03 take precedence.

If the mapping between verification types and L1–L4 levels is unclear, `02-engineering-baseline.md` takes precedence. Humans must confirm the mapping and update `02-engineering-baseline.md`; rule authors must not determine it independently.

If product documentation conflicts with a module contract over the same specific business rule, the module contract determines the business constraint. Product documentation must be updated to reflect the confirmed rule.

If requirements, product documentation, module contracts, code, and tests conflict, AI must stop implementation and report the discrepancy. It must not independently select one document as the implementation basis.

A real-time instruction from a human during the current task may adjust the task direction. If that instruction conflicts with finalized documentation, AI must first report the conflict and wait for confirmation. Only after confirmation may it follow the new direction and update the relevant documentation.

Human instructions must not be used to bypass business-rule confirmation, high-risk logic boundaries, test red lines, or merge requirements.

## Detailed Rule Maintenance Principles

- Each detailed rule is fully defined only once in its authoritative document.
- Other documents reference it by file name and rule number instead of duplicating its full content.
- `AGENTS.md` keeps only a summary of hard constraints and a document index; it does not expand detailed rules.
- Module contracts store specific business rules. `03-business-rule-standards.md` only defines how those rules should be written.
- `02-engineering-baseline.md` maintains the mapping between test verification types and L1–L4 levels. `03` does not determine L levels on its own.
- `04-ai-collaboration-workflow.md` defines collaboration stages and confirmation points. It does not redefine test permissions, coding standards, or high-risk logic.

## How to Use These Documents

- Before starting any task, consult `01-ai-coding-guidelines.md` to confirm AI's permitted operations and confirmation boundaries.
- Before starting a development task, identify whether it concerns requirements, product documentation, module contracts, code implementation, testing, or the commit stage.
- When writing business rules, follow `03-business-rule-standards.md` and place the specific rules in the corresponding module contract.
- When writing or executing tests, consult `02-engineering-baseline.md` to confirm the verification type and permitted L level.
- When writing code, follow `02-architecture/09-coding-rules.md`.
- When working with idempotency, retries, compensation, or cross-service failures, consult `02-architecture/08-high-risk-logic.md`.
- When working with MQ, caching, security, or API maintenance, consult the corresponding document under `02-architecture/` directly.
- New files, public API changes, event-structure changes, table-structure changes, or new dependencies must first be confirmed by humans.
- Before committing, check whether requirements, product documentation, module contracts, code, and tests are consistent.
- Use “Commit Message” or “commit message” consistently when referring to submission messages.
- If a conflict is found, stop implementation, report the documents involved and the available options, and wait for confirmation by humans.

## Content Not Yet Documented Separately

For V1.0, the following topics are not maintained as separate specification documents:

- MQ usage standards.
- Cache usage standards.
- Security implementation standards.
- API maintenance standards.

MQ and caching remain governed by the corresponding documents under `02-architecture/`. Security and API maintenance are currently not covered by separate standards. Relevant rules may be added to `02-architecture/` as needed.

## Change Requirements

- When AI operation permissions or confirmation boundaries change, update `01-ai-coding-guidelines.md`.
- When the top-level responsibility boundary between humans and AI changes, update `00-human-ai-boundary.md` after that file is confirmed.
- When a specific business rule changes, update the owning module contract and check product documentation, related rules, and affected tests.
- When standards for writing business rules change, update `03-business-rule-standards.md`.
- When test layers, verification types, or the L1–L4 mapping change, update `02-engineering-baseline.md`.
- When coding rules change, update `02-architecture/09-coding-rules.md`.
- When high-risk logic boundaries change, update `02-architecture/08-high-risk-logic.md`.
- When collaboration stages or confirmation points change, update `04-ai-collaboration-workflow.md`.
- After documentation changes, check whether the summary and index in `AGENTS.md` remain accurate.
- The Commit Message should state the affected rule numbers, change type, and change summary.