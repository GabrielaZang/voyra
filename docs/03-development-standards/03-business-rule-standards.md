# Business Rule Standards

## Purpose and Scope

This document defines the standards for writing, numbering, assigning ownership of, and modifying business rules for Voyra V1.0. It ensures that product documentation, module contracts, code implementation, and tests share a consistent understanding of any given business rule.

This document applies to:

- User-perceivable product and interaction rules
- Internal constraints within a module
- Rules governing collaboration across modules
- Verification requirements associated with business rules
- Adding, modifying, deprecating, and resolving conflicts between business rules

This document does not cover:

- Defining test layers or AI verification permissions
- Implementation conventions such as technology selection, styling frameworks, and component libraries

## Conflict Resolution

When inconsistencies arise between documents regarding business rules, the following resolution order applies:

- **Standards and Format**: For the writing style, numbering, ownership assignment, and modification standards of business rules, `03-business-rule-standards.md` takes precedence.
- **Specific Rule Content**: For the content of specific business rules, the corresponding Module Contract is the source of truth.
- **Verification Requirements**: If the "Verification Requirement" in a module contract conflicts with the field structure or filling rules in this document, this document takes precedence. The mapping from verification types to L1–L4 levels is defined in `02-engineering-baseline.md`.
- **Content Conflicts**: If two documents describe the same specific business rule differently (e.g., conflicting logic), stop implementation immediately. Manually confirm the primary owner and the correct rule, then unify the documents.
- **Product vs. Contract**: When product documentation conflicts with a module contract, the module contract determines the business constraints. Product documentation must be corrected to match the confirmed rule.

## Authoritative Sources

- `02-engineering-baseline.md`: Test scope, test layers, verification methods, and AI verification permissions.
- `08-high-risk-logic.md`: Definitions and handling standards for high-risk logic.
- `module-contracts/*.md`: The specific content, constraints, and verification requirements of business rules for each module.

## Structure of a Single Business Rule

### Rule Number

Enter the business rule number. The numbering format, module sequence, and reuse rules are defined in **Business Rule Numbering**.

### Rule Name

A short, noun-phrase summary of the rule.

### Description

A clear, concise statement of the rule.

- Use "must" for mandatory constraints.
- Use "should" for recommended practices.
- Use "may" for optional behaviors.

### Verification Requirement

Enter the verification type required for the rule (e.g., Unit test, Mapper integration test, End-to-end verification).

- L1–L4 are AI verification permission levels defined in `02-engineering-baseline.md`.
- **Do not** enter L1–L4 in a business rule.
- The mapping from verification types to L1–L4 levels is defined in `02-engineering-baseline.md`; rule authors must not determine the level independently.
- The verification types used in this field are the names referenced by `02-engineering-baseline.md`. They are not a separate test-layer classification defined by this document.

### Owner

The team or role responsible for maintaining this rule.

### Related Rules

List rule numbers that this rule directly depends on or directly affects.

### Example

Optional. A concrete scenario illustrating the rule.

## Business Rule Numbering

- Format: `Mxx-BR-xxx`
- `Mxx`: Module number (e.g., `M03` for User, `M07` for Order)
- `BR`: Business Rule
- `xxx`: Sequential number within the module (e.g., `001`, `002`)
- Example: `M03-BR-001`
- Module numbers are assigned in `01-system-overview.md`.
- Do not reuse numbers from deprecated rules.
- Do not create `G-BR-xxx` for global rules.

## Cross-Module Business Rules

This section covers cross-module business rules and system-level global rules.

### Ownership Principle

A business rule belongs to the contract of the module that owns the data or behavior being constrained.

### Example: M07 Order Creation

When creating an order, the system must validate the user's status. This validation logic belongs to the User module (`M03`) because it constrains user data.

### Handling Method

- The User module (`M03`) defines the rule `M03-BR-001`: "Users with status 'BANNED' cannot place orders."
- The Order module (`M07`) references this rule in its contract: "Order creation must satisfy `M03-BR-001`."
- The Order module does not redefine the user status logic.

### Example: M07 References M03

If `M07-BR-005` (Order Cancellation) requires checking user permissions, it references `M03-BR-002` (User Permission Check).

### System-Level Global Rules

System-level global rules belong in the contract document of the module they primarily affect. Other related modules reference them by rule number. Do not create a separate numbering segment for global rules. Technology selection, styling frameworks, and component libraries are implementation conventions, not business rules.

## Business Rule Modifications

- Identify the type of change: Addition, Modification, or Deprecation.
- Update the business rule description, verification requirement, or owner.
- Update the "Related Rules" field if dependencies change.
- Update the affected tests.
- Check code implementation for consistency.
- Update the "Last Modified" date.
- State the rule number, change type, and change summary in the commit message.

### If a problem is found during the change

- **Rule Logic Error**: If you discover the rule itself is incorrect (e.g., wrong status flow, incorrect business value) while modifying tests or checking code, pause implementation. Return to the rule confirmation phase to re-confirm the business rule, then proceed with updating documentation, tests, and code.
- **Minor Errors**: Small errors such as wording, reference numbers, or example typos can be corrected in the same PR.
- **Consistency**: The PR must not be merged until documentation, tests, and code are consistent.
- **Post-Merge Fixes**: If an incorrect modification has already been committed, fix it in the same PR if possible. If already merged, add a corrective commit; do not rewrite history to hide the issue.

## Business Rule Deprecation

- Mark the rule status as "Deprecated".
- State the reason for deprecation.
- Identify the replacement rule, if any.
- Clean up product documentation, module contracts, and tests that reference this number.
- Check other modules for references to this number.
- Update the "Last Modified" date.
- State the rule number and "Deprecated" in the commit message.

### Cleaning up Related Rules

- If other rules' "Related Rules" fields still reference the deprecated number, delete that reference.
- If the deprecated rule is replaced by a new rule, change the reference to the new rule number.
- Do not keep references to deprecated rules marked as "Deprecated", as "Related Rules" indicates currently valid dependencies.
- The deprecated rule itself retains its number and status for historical traceability.

## Prohibited Writing

- Using "should" when "must" is intended.
- Mixing multiple rules in one description.
- Vague terms like "usually", "sometimes", "if necessary".
- Referencing implementation details (e.g., "database table", "API endpoint") instead of business concepts.
- Changing test assertions without synchronizing the business rule documentation when the expected behavior changes.
- **Clarification**: When changing test assertions, update the corresponding business rule documentation in the same change if the assertions reflect a change to the rule's expected behavior. If only test data or names are corrected without changing the rule's meaning, documentation updates are not required.