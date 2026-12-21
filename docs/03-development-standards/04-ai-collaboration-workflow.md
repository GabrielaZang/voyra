# AI Collaboration Workflow

## Purpose and Scope

This document defines the end-to-end human-AI collaboration workflow for the Voyra project. It covers requirement discovery, documentation, code implementation, test verification, commit, and merge. It clarifies the responsibilities of humans and AI, execution flow, confirmation points, and conflict-handling rules.

This document does not redefine business rules, coding standards, high-risk logic, or test permissions. It only governs how humans and AI collaborate to implement existing authoritative standards.

This document applies to:

- Product requirement discovery and scope definition.
- Iterative updates to product documentation, module contracts, and business rules.
- Technical design and business code implementation.
- Test case creation, verification execution, and result review.
- End-to-end documentation consistency checks and pre-commit self-checks.
- Code commits, PR collaboration, and merge workflows.

This document does not cover:

- Business rule writing, numbering, ownership, change, and deprecation standards, which are defined in `03-business-rule-standards.md`.
- Test layers, verification types, and L1–L4 AI verification permissions, which are defined in `02-engineering-baseline.md`.
- Code naming, layering, transaction, exception-handling, and dependency-injection standards, which are defined in `09-coding-rules.md`.
- High-risk implementation boundaries for idempotency, retries, compensation, and cross-service failures, which are defined in `08-high-risk-logic.md`.
- Top-level human-AI responsibility boundaries, which are defined in `00-human-ai-boundary.md`.

## Authoritative Sources

- `00-human-ai-boundary.md`: Top-level human-AI responsibility boundaries.
- `02-engineering-baseline.md`: Test layers, verification methods, L1–L4 AI verification permissions, and mapping rules.
- `03-business-rule-standards.md`: Business rule writing, numbering, ownership, change, and deprecation standards.
- `08-high-risk-logic.md`: High-risk business logic, retries, idempotency, and cross-service call failure handling boundaries.
- `09-coding-rules.md`: Code layering, naming, transactions, dependency injection, and exception-handling standards.
- Module contract documents: Authoritative definitions of specific business rules, interfaces, events, and state transitions.
- Product documentation: Authoritative definitions of user-perceivable pages, interactions, and experience rules.
- `AGENTS.md`: Project-wide hard constraints, document index, and summary of core boundaries.

## Basic Principles

- Humans have final decision-making authority over business scope, business rules, solution acceptance, and merging. AI is responsible for organizing, implementing, checking, and reporting discrepancies. AI must not make business decisions on its own.
- Changes to business scope, business values, state transitions, exception results, or rule ownership must be confirmed by a human.
- Pending content and unconfirmed rules must not be implemented as formal rules.
- If conflicts arise among requirements, product documentation, module contracts, code, and tests, AI must pause and report the discrepancy. AI must not independently select one document as the implementation basis.
- Human instructions in the current task may clarify or adjust the task direction. If an instruction conflicts with finalized documentation, AI must report the conflict and wait for confirmation before proceeding. After confirmation, AI may follow the new direction and update the relevant documentation.
- AI must not use a human instruction to bypass high-risk logic, business rule confirmation, test redlines, or merge requirements.
- AI must not expand business scope, add fallback logic, or change the meaning of confirmed rules without authorization.
- This document governs collaboration workflow and permission boundaries only. It does not redefine technical, business, or testing standards.

## Collaboration Stages

Each stage uses the same structure:

- Human Responsibilities.
- AI May.
- AI Must Not.
- Stage Output.
- Exit Criteria.

The order of the workflow is expressed through section order rather than numeric labels.

### Requirement Discovery

#### Human Responsibilities

- Clarify the problem and business goal of the current iteration.
- Confirm whether a feature belongs to the Voyra V1.0 scope.
- Confirm user-visible interactions, page feedback, and business boundaries.
- Distinguish finalized features from pending content.
- Make the final decision on requirement scope and implementation boundaries.

#### AI May

- Organize structured requirements based on the human description.
- Identify vague, missing, or conflicting requirement descriptions.
- Compile a list of open business questions and risks.
- Distinguish confirmed content, pending content, and deprecated features.

#### AI Must Not

- Add unmentioned business rules or feature logic on its own.
- Define business values, state transitions, or exception results on its own.
- Expand V1.0 scope or add unconfirmed features without authorization.
- Restore features that the project has explicitly deprecated or removed.

#### Stage Output

- A structured and conflict-free iteration requirement description.
- A clear V1.0 scope boundary.
- A list of open business questions.

#### Exit Criteria

- All key implementation-affecting business questions have been confirmed by a human.
- All pending content is clearly marked and has not been mixed into formal requirements.

### Product Documentation Update

#### Human Responsibilities

- Confirm page display, interaction logic, messages, and empty states.
- Confirm page navigation and exception-feedback product experience rules.
- Review the accuracy and completeness of product documentation.
- Confirm that product documentation does not contain implementation-specific descriptions.

#### AI May

- Update product documentation based on confirmed requirements.
- Check whether product documentation is consistent with requirements and module contracts.
- Highlight discrepancies between product documentation, business rules, and module boundaries.
- Clean up redundant, vague, or conflicting wording.

#### AI Must Not

- Write service calls, database state, event publishing, or other internal implementation details into product documentation.
- Change user interaction results, message wording, or page display rules on its own.
- Add unconfirmed product experience logic on its own.

#### Stage Output

- Updated product documentation.
- A list of discrepancies among product documentation, requirements, and module contracts.

#### Exit Criteria

- All user-visible experience rules have been confirmed by a human.
- Product documentation contains no implementation commitments or implementation-specific descriptions.
- Product documentation is consistent with confirmed core business rules.

### Architecture and Module Contract Update

#### Human Responsibilities

- Confirm the module ownership and cross-module owner of new or changed rules.
- Confirm boundaries for interfaces, events, database fields, and business state transitions.
- Review business rule numbering, related-rule references, and status definitions.
- Confirm the ownership of cross-module rules and system-level global rules.

#### AI May

- Organize business rules according to `03-business-rule-standards.md`.
- Check rule numbering format, one-way references, status labels, and verification requirements.
- Identify rules that are missing preconditions, exception results, or verification requirements.
- Map reference relationships for cross-module rules and global rules.

#### AI Must Not

- Independently determine the ownership of cross-module rules or global rules.
- Reuse deprecated business rule numbers.
- Maintain the same complete rule in multiple module contracts.
- Write implementation details as business rules.

#### Stage Output

- Updated module contract documentation.
- Standardized business rules that have been added, changed, or deprecated.
- A reference list for cross-module rules and global rules.

#### Exit Criteria

- New or changed business rules are marked as confirmed.
- Cross-module references and global rule ownership contain no errors or unresolved disagreements.
- Module contracts are consistent with product documentation and requirements.

### Technical Design and Implementation

#### Human Responsibilities

- Confirm the overall technical approach and implementation direction.
- Confirm new files, public interfaces, event structures, database changes, and new dependencies.
- Review implementation choices for high-risk logic, retries, compensation, and cross-service calls.
- Make the final decision on code change scope and implementation boundaries.

#### AI May

- Write code based on finalized module contracts and business rules.
- Check layering, naming, transactions, exceptions, and dependency injection according to `09-coding-rules.md`.
- Identify high-risk logic points according to `08-high-risk-logic.md`.
- Produce a draft technical approach and a list of changed files.

#### AI Must Not

- Add retries, compensation, cross-service table reads, or asynchronous fallback logic without authorization.
- Add fallback logic or default-data fallbacks without authorization.
- Wrap Feign remote calls in a local long transaction.
- Change or deviate from confirmed business rules on its own.
- Modify files unrelated to the current task or shared base code.
- Add dependencies, modify configuration, change table structures, or alter interface protocols on its own.

#### Stage Output

- Code changes consistent with confirmed contracts.
- A description of high-risk logic.
- A list of files changed in this iteration.

#### Exit Criteria

- Code is consistent with finalized business rules and module contracts.
- All high-risk logic has been reviewed and confirmed by a human.
- New files, shared-code changes, and underlying changes have been confirmed.

### Test Writing and Execution

#### Human Responsibilities

- Confirm the core business rules and boundary scenarios that must be covered.
- Review test cases and assertion logic.
- Manually review the final results of core business flows.

#### AI May

- Write unit tests, integration tests, and boundary tests based on business rules.
- Add normal, exception, and boundary scenarios.
- Execute verification within the L1–L4 permissions defined in `02-engineering-baseline.md`.
- Report test results and analyze failures.

#### AI Must Not

- Change business rule meaning or expected assertions just to make tests pass.
- Delete or alter valid failing assertions.
- Use pending or unconfirmed rules as test expectations.
- Expand or change L1–L4 verification permissions on its own.
- Independently determine the L level for a verification type.

#### Stage Output

- Test code corresponding to business rules.
- Test execution results and failure analysis.

#### Exit Criteria

- Test assertions match confirmed business rules.
- Core business flow results have been manually reviewed.
- AI verification behavior complies with L1–L4 permissions.

This document does not define test layers, verification types, or L1–L4 permissions. Test layers, verification types, and their mapping relationships are defined in `02-engineering-baseline.md`.

### Documentation Sync and Pre-commit Check

#### Human Responsibilities

- Confirm that code, tests, product documentation, and module contracts are consistent.
- Confirm the scope of changes, commit contents, and commit message.
- Review how self-check issues are resolved.

#### AI May

- Check consistency across requirements, product documentation, module contracts, code, and tests.
- Identify missing documentation updates, incorrect rule numbers, and invalid references.
- Draft a commit message containing rule numbers, change types, and change summaries.
- Produce a list of self-check issues.

#### AI Must Not

- Independently choose one standard to follow when fixing inconsistencies.
- Hide discrepancies or skip unresolved issues.
- Include unrelated changes or temporary debugging code in the current commit.

#### Stage Output

- Consistency self-check results.
- A list of issues to fix.
- A draft commit message.

#### Exit Criteria

- Documentation, code, and tests are aligned with no unresolved conflicts.
- All self-check issues have been fixed or explicitly waived by a human.
- Commit contents, scope, and message are complete.

### Commit and Merge

#### Human Responsibilities

- Perform the final review of PR contents, change scope, and fixes.
- Resolve remaining discrepancies and issues.
- Decide whether to merge, reject, or close the PR.

#### AI May

- Modify code, documentation, and tests based on human feedback.
- Update the PR description and change summary.
- Rerun affected checks and tests.

#### AI Must Not

- Merge code or close a PR on its own.
- Merge a PR that still contains unresolved conflicts or open issues.
- Rewrite Git history to conceal incorrect changes.

#### Stage Output

- A PR and commit history consistent with the current change.

#### Exit Criteria

- All issues, conflicts, and discrepancies are resolved.
- A human has completed the final review.

## Stop Conditions

AI must stop and report the issue when it encounters any of the following:

- A conflict among requirements, product documentation, module contracts, code, and tests.
- A missing or ambiguous core business rule that prevents determining the implementation basis.
- Inability to determine the owning module or cross-module owner of a rule.
- Inability to determine whether a feature belongs to the V1.0 scope.
- A change involving business values, state transitions, or normal/exception results.
- High-risk logic involving idempotency, retries, compensation, or cross-service failures.
- A need to add public interfaces, event structures, database table structures, or underlying dependencies.
- A human instruction that conflicts with finalized documentation.
- A test failure whose root cause is the business rule itself rather than an implementation error.
- Inability to determine the AI permission level for a verification type according to `02-engineering-baseline.md`.

The report must include:

- What the issue or conflict is.
- Which documents or code are involved.
- Available handling options.
- The impact of each option.

AI must not choose one option and continue implementing while reporting the issue.

## Handling Issues Found During Execution

- If the issue is only an implementation error and does not change the meaning of a confirmed business rule, fix it in the current change and rerun affected checks and tests.
- If the issue affects expected behavior, state transitions, business values, success/failure results, or rule ownership, stop implementation and return to requirement or module contract confirmation.
- Documentation wording, rule numbers, examples, or reference errors may be fixed in the current change.
- Deviations involving business logic must be reconfirmed before implementation.
- If the PR has not been merged, fix and close the issue on the current branch.
- If the PR has already been merged, add a separate correction commit and do not rewrite history.
- Do not merge until documentation, code, and tests are aligned.

## Deprecated Rule Reference Cleanup

When a business rule is deprecated, follow the process in `03-business-rule-standards.md` and also clean up related references:

- Check the Related Rules field in every module contract and remove references to the deprecated number.
- If the deprecated rule is replaced by a new rule, change the reference to the replacement rule number.
- If there is no replacement, remove the reference.
- Do not retain invalid references that point to deprecated rules.
- Clean up references to the deprecated number in product documentation, tests, and other documents.
- Keep the original number and status on the deprecated rule itself for traceability.

## Hard Prohibitions

- AI must not decide business scope, business rules, business values, or state transitions on its own.
- AI must not treat pending content or unconfirmed rules as the formal implementation basis.
- AI must not independently choose an implementation standard when documents conflict.
- AI must not expand iteration scope or add unconfirmed features without authorization.
- AI must not add retries, compensation, fallback, or special cross-service handling without authorization.
- AI must not determine or modify L1–L4 verification permission levels on its own.
- AI must not change business rule meaning or expected assertions just to pass tests.
- AI must not create shared files or modify the underlying architecture or public interfaces on its own.
- AI must not merge code or perform PR merge operations on its own.

## Relationship with Other Documents

- `00-human-ai-boundary.md` defines top-level human-AI responsibility boundaries. This document turns those boundaries into concrete collaboration stages and confirmation points.
- `02-engineering-baseline.md` defines test layers, verification methods, and L1–L4 permissions.
- `03-business-rule-standards.md` defines business rule writing, numbering, ownership, change, and deprecation standards.
- `08-high-risk-logic.md` defines implementation boundaries for idempotency, retries, compensation, and cross-service failures.
- `09-coding-rules.md` defines code naming, layering, exceptions, transactions, and message-consumption rules.
- Module contracts and product documentation are the factual basis for implementation. This document governs how humans and AI maintain, iterate on, and align them.
- `AGENTS.md` keeps only a summary of hard constraints and a document index.