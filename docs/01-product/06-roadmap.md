# Roadmap

## Roadmap Overview

This roadmap defines the phased product evolution strategy for Voyra. The core iteration principle is: stabilize the Turn-style exploration baseline first, then progressively expand content, interaction intelligence, and personalized capabilities.

This document strictly distinguishes between locked V1.0 baseline scope and adjustable post-V1 iteration directions. All V1.0 deliverables fully align with finalized user journeys, MVP feature scope, and official M01–M07 module boundaries.

Technical implementation details, internal service splitting, event contracts, and database governance rules are excluded from this product roadmap and defined in dedicated architecture and module contract documents.

## Phase Breakdown

### Phase 0 | V1.0 Baseline (Locked Scope)

- **Strategic Goal**: Deliver a complete, closed-loop MVP product baseline, covering scene-based outfit exploration, content browsing, product discovery, shopping cart transaction flow, demo account authentication, and read-only order experience, forming a fully usable end-to-end product foundation.
- **Key Deliverables**:
  - Complete core exploration experience: scene browsing, preset outfit presentation, gender switching, and outfit refresh capabilities.
  - Implement backend-configured lookbook collection browsing.
  - Deliver preset AI styling Q&A with fixed question-answer pairs and standardized fallback responses.
  - Complete full product transaction baseline: product category browsing, keyword search, product detail display, cart management with a 10-distinct-item upper limit, demo sign-in interception, mock checkout and payment, and read-only order viewing.
  - Complete initial content configuration for scenes, outfits, and lookbooks.
- **Alignment**: Full delivery of official V1.0 modules (M01, M02, M03, M04, M05, M06, M07), fully matching finalized Module Breakdown and MVP Feature List scope.
- **Constraints & Notes**:
  - V1.0 scope is completely locked, focusing on stabilizing core exploration and shopping closed-loop experience.
  - No personalized recommendation algorithm, no free-form AI conversation, no external AI API integration, and no user center preference system are included in V1.0.
  - V1.0 authentication capability only supports public demo account login, multi-device concurrent sign-in, and route interception for cart, checkout, and order pages. Complete user system management is not included.
  - Module dependencies strictly follow finalized rules: M04 provides basic account support; M01 relies on M04 for authentication capabilities; M02 is independently deployed; M03 relies on M01 login interception and M02 product data; M05 relies on M01 and M03; M06 relies only on M02 for product detail jump logic; M07 relies on M05 payment completion and M01 login protection.

### Phase 1 | Experience Expansion (Post-V1 Iteration)

- **Strategic Goal**: Based on the stable V1.0 baseline, expand content richness and refine interaction fluency, optimizing user end-to-end exploration and shopping experience.
- **Key Deliverables**:
  - Expand configured scene libraries and preset outfit asset coverage to enrich exploration dimensions.
  - Optimize page transition logic and interactive feedback for scene and outfit exploration flows.
  - Improve global UI interaction consistency and standardize error states and empty states across core business pages.
- **Alignment**: Incremental capability expansion based on existing M02, M03, and M06 modules, without changing V1.0 module boundaries.
- **Constraints & Notes**:
  - All iterations remain fully compatible with the V1.0 architecture and module dependency rules.
  - No heavyweight new business modules or disruptive structural adjustments are introduced.
  - Independent user center systems and account preference management are not scheduled in this phase.

### Phase 2 | AI Capability Upgrade (Post-V1 Iteration)

- **Strategic Goal**: Evolve basic fixed preset Q&A into richer intelligent interaction capabilities, breaking the limitation of purely static question-answer matching in V1.0.
- **Key Deliverables**:
  - Expand AI interactive forms to support richer scenario-based styling consultation capabilities.
  - Optimize intelligent response accuracy and scene matching relevance.
  - Enable more flexible styling guidance to support diverse user exploration demands.
- **Alignment**: Incremental capability iteration based on the M06 preset Q&A foundation.
- **Constraints & Notes**:
  - Retain stable fallback mechanisms to ensure consistent user experience during capability upgrades.
  - No external API integration or technical architecture commitments are defined at the product roadmap level.

### Phase 3 | Personalization & Ecosystem Polishing (Post-V1 Iteration)

- **Strategic Goal**: Build preliminary user preference awareness and content adaptive matching capabilities, realizing differentiated exploration experience and completing product ecosystem polishing.
- **Key Deliverables**:
  - Leverage historical user interaction patterns to refine outfit suggestion relevance.
  - Implement lightweight adaptive content optimization based on exploration habits.
  - Further enrich scene exploration paths and styling reference dimensions.
- **Alignment**: Cross-module incremental optimization for M02 and M06, without restructuring existing module boundary definitions.
- **Constraints & Notes**:
  - Adopt gradual, incremental release strategies to avoid large-scale breaking changes and complex business dependency adjustments.
  - Ensure system stability and maintainability throughout iteration cycles.

## Cross-cutting Priorities

- **Core experience priority**: All iterations must guarantee the stability, fluency, and consistency of the Turn-based scene exploration core journey; no new features compromise core product logic.
- **Architectural consistency priority**: Strictly comply with finalized module boundaries and dependency rules to prevent scope creep and architectural drift.
- **Engineering quality priority**: Continuously optimize frontend interaction experience, page performance, and overall code quality to maintain unified engineering specifications.

## Risks & Dependencies

- Intelligent interaction capability upgrades rely on subsequent detailed technical design; V1.0 fixed preset Q&A mechanism provides a stable baseline experience.
- Product content expansion depends on continuous iteration and supplementation of configured scene and outfit assets.
- All underlying technical optimizations follow incremental upgrade principles, prioritizing business stability to avoid large-scale breaking changes.

## Closing Note

This roadmap serves as long-term product iteration guidance rather than rigid execution specifications. All post-V1 directions are adjustable based on actual user feedback, technical constraints, and product priority arrangement.

Official Voyra product proposition: *Every turn, a new shopping view*

This slogan encapsulates the core Turn-driven design: every user adjustment of scenes and styles reshapes a brand-new personalized shopping exploration perspective.