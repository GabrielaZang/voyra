# Roadmap

## Roadmap Overview

This roadmap defines the phased evolution strategy for Voyra. Guided by the core principle of stabilizing the core Turn exploration journey first, then expanding and enhancing product capabilities progressively, extension points are reserved in the architecture to avoid concentrating all features into a single release. The roadmap distinguishes the locked V1.0 baseline from future iteration directions that remain open to adjustment.

## Phase Breakdown

- **Phase 0 | V1.0 Baseline**
  - **Strategic Goal**: Deliver the end-to-end core business experience, establish a complete and usable product and architectural baseline, and validate the core exploration journey for users.
  - **Key Deliverables**: Establish the global foundation support module; implement the core capabilities of Turn scenario switching, styling and item browsing; deliver the editorial lookbook and trend content presentation; implement the rule-based AI inspiration simulation with reserved extension interfaces; complete front-end and back-end integration, seed content population and cross-module regression verification.
  - **Alignment**: Full delivery of M-001 / M-002 / M-003 / M-004, corresponding to the MVP Feature List and Module Breakdown.
  - **Constraints & Notes**: Scope is fully locked for this phase, focused on validating the end-to-end core; no external intelligent services are integrated, and no exploratory business features are introduced. M-004 has no prerequisite dependencies and must be completed first; M-003 depends only on M-004 and may proceed in parallel with M-001; M-002 relies on the scenario context provided by M-001 and is sequenced after it. Foundational companion capabilities such as authentication and the user center are delivered in a basic usable form in this phase, with full expansion deferred to Phase 1.

- **Phase 1 | Experience Expansion**
  - **Strategic Goal**: Build on the stable V1.0 baseline by broadening content coverage, refining the end-to-end interaction experience, and completing foundational platform companion capabilities to improve exploration fluency and product completeness.
  - **Key Deliverables**: Expand the Turn scenario library and styling asset inventory to broaden exploration dimensions; refine interaction flows and transitions to improve overall fluency; enhance authentication, the user center and account preference settings on top of the V1.0 basic form to improve platform completeness.
  - **Alignment**: Incremental expansion of M-001 and M-003, supported by foundational services from M-004, corresponding to the Module Breakdown.
  - **Constraints & Notes**: Remain fully compatible with the V1.0 architecture and module dependency rules; no heavyweight new business modules are introduced, and all iterations build on existing business modules.

- **Phase 2 | AI & Personalization Growth**
  - **Strategic Goal**: Activate reserved intelligent extension capabilities, evolve the rule-based simulated interaction into genuine intelligent interaction, and establish initial personalized content matching.
  - **Key Deliverables**: Integrate the external AI service API to replace the local rule-based simulation, enabling genuine, dynamic styling inspiration interaction; begin accumulating user preference data based on scenario selection and browsing behavior to improve content matching precision.
  - **Alignment**: Activation of reserved extension interfaces within M-002, consuming scenario context supplied by M-001.
  - **Constraints & Notes**: Retain the original fallback mechanism; adopt a gradual rollout strategy to ensure a smooth transition and stable live experience.

- **Phase 3 | Ecosystem Extension**
  - **Strategic Goal**: Establish a closed loop across user behavior, preference data and content recommendation, delivering a deeply personalized exploration experience and completing the product ecosystem.
  - **Key Deliverables**: Deepen preference collection and user profile accumulation to enable personalized scenario recommendations and dedicated trend content suggestions; expand intelligent interaction formats to enrich styling exploration paths and build a differentiated shopping exploration experience.
  - **Alignment**: Cross-module incremental optimization across M-001 / M-002 / M-003, without restructuring existing module boundary definitions.
  - **Constraints & Notes**: Follow an incremental release cadence; avoid introducing heavyweight data computation and complex dependencies in a single step to preserve system maintainability and stability.

## Cross-cutting Priorities

- Prioritize the integrity, fluency and consistency of the core Turn exploration experience across all iterations; no feature iteration compromises the core product logic.
- Adhere strictly to the defined module boundaries and dependency rules to preserve architectural consistency across every release and prevent unstructured expansion and architectural drift.
- Continuously refine front-end interaction experience, page loading performance and code quality, maintaining engineering standards throughout the project lifecycle.

## Risks & Dependencies

- External AI capability depends on third-party service stability; the built-in rule-based simulation serves as a permanent fallback to ensure high availability.
- Experience expansion and content iteration rely on a continuous supply of scenarios, styles and trend assets.
- Underlying technical optimizations and tooling upgrades (including MyBatis-Plus adaptation) are introduced cautiously to avoid disruptive refactoring, with business stability prioritized.

## Closing Note

This roadmap serves as directional guidance for long-term iteration rather than a rigid execution plan. It may be adjusted dynamically based on user feedback, technical constraints and product priorities. All iterations continue to evolve around Voyra's core proposition: *Every turn, a new shopping view*.