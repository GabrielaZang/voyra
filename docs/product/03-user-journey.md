# Voyra — User Journey

## Document Overview

Voyra outlines user journeys and experience goals for its V1.0 release.
It describes user actions and visible system feedback.
It excludes the implementation details covered in the Product Architecture document and aligns with the MVP scope defined in the Product Brief.

## Target User Profile

This section defines who Voyra V1.0 is built for, with user experience as the core perspective. The persona serves as the reference baseline for subsequent feature design and user-journey decisions.

### Persona: Fashion Explorer
- **Basic attributes**:
  - **Browsing habits**:
    - Scene exploration: Has a defined wear scenario but no clear purchase target, and browses to identify a suitable outfit.
    - Style discovery: Browses to discover new styles and pieces.
  - **Information preferences**:
    - Visual-first: Relies on look and product imagery to evaluate outfit presentation.
    - Inspiration-driven: Draws trend signals from style content and responds to outfits and pieces that align with personal taste.
- **Core motivations**:
   - **Decision drivers**:
     - Scene fit: Users have a defined occasion in mind but lack styling direction, and look for an outfit that fits that specific context.
     - Style match: Users have a clear personal style preference and look for suitable pieces, reached through active search or recommended options.
  - **Emotional drivers**:
    - Inspiration seeking: Users browse with exploration in mind, hoping to gain fresh styling ideas, broaden their aesthetic sense, and break out of fixed outfit habits.
    - Decision confidence: Users look for useful references while browsing outfits and pieces, building the assurance they need to feel confident in their styling choices.
- **Primary scenarios**:
  - Occasion-driven outfit browsing: User browses outfit recommendations for a defined occasion, seeking a suitable look for that occasion.
  - Style-based item matching: User draws on personal style preferences to discover matching pieces through search, Turn-powered view reshuffling, or recommendation feeds.
  - Open-ended outfit browsing: User browses outfit recommendations during open-ended sessions to gather styling inspiration.
  - Decision-oriented comparison browsing: User reviews and compares outfit recommendations, or converses with the AI assistant to evaluate suitability and build confidence in outfit decisions.
- **Excluded roles**:
  - Professional stylists & merchandisers: Users requiring commercial styling workflows, bulk assortment planning and fashion analytics.
  - Brand merchants & operators: Users seeking self-service tools for product listing, inventory and campaign management. This capability is on the product roadmap.
  - Resellers & second-hand vendors: Users whose core objective is listing and reselling apparel.
  - Professional creators & influencers: Users requiring publishing dashboards, follower management, audience growth and monetization tools.

## Core User Journeys

This section presents the end-to-end user journeys aligned with the core scenarios in Voyra V1.0. It covers user actions, visible feedback, success outcomes and boundary considerations while avoiding implementation details. These journeys serve as the basis for subsequent feature design and interaction decisions.

### Occasion-driven outfit browsing
- **Trigger**: The user enters the occasion-based browsing view via the Turn module.
- **User Goal**: The user has a defined occasion but no styling direction, and seeks outfit references suited to that occasion.
- **Key Steps**:
  - The user selects the target occasion.
  - The system loads and displays a collection of outfit cards curated for the selected occasion.
  - The user browses the outfit card list.
  - The user opens an outfit card to view the full look and its item breakdown.
- **Success Outcome**: The user identifies an outfit suited to the occasion and obtains an actionable styling reference.

## Experience Principles

This section establishes the core experience principles for Voyra V1.0, providing top-level guidance for interaction, browsing, and styling exploration, while guiding design reviews and trade-offs.

- **Turn-centered exploration**: Turn serves as the core vehicle for exploration. Each trigger switches to a distinct outfit scenario, unlocking fresh horizons for styling discovery and embodying the product's distinctive browsing experience.
- **Scenario-aware styling**: Deliver content aligned with the scenario selected by the user, and refrain from serving content irrelevant to that scenario.
- **Styling inspiration first**: Prioritize the delivery of styling inspiration over mere merchandise display, enabling users to appreciate styling aesthetics ，and aligning with their core intent of seeking outfit references.
- **Clarity for confident decisions**: Maintain clear, manageable interface information to reduce cognitive load, progressively helping users build styling judgment and bolstering confidence when making styling choices.

## End-to-End Journey Summary
### Journey Overview

This section summarizes the complete end-to-end user journey of Voyra V1.0: a single closed-loop mainline that starts with a defined scenario and ends with wearable outfit references. Users enter the product with a defined scenario, switch between outfit scenarios via the Turn mechanism, select preferred outfits, and inspect the corresponding styling and item compositions before saving chosen looks as practical dressing references. Grounded in established user profiles, core motivations, and experience principles, the design delivers a self-consistent style discovery pathway and verifies the alignment between this journey and the original design intent.

### Unified User Flow
- **Intent Entry**: Users initiate product exploration from a defined scenario, establishing the directional premise of each styling discovery journey.
- **Turn-based Scenario Exploration**: Users traverse multiple outfit scenarios through interactive Turn switching, unlocking diverse styling possibilities.
- **Aesthetic Filtering & Styling In-depth Inspection**: Users screen outfits against their personal aesthetics, then examine outfit structures and constituent items in depth.
- **Solution Settlement & Decision Closure**: Users consolidate satisfactory styling solutions, converting explored content into practical and wearable dressing references.

Whether users hold definite scenario demands, pursue specific styling directions, or casually seek aesthetic inspiration, all exploration follows this unified phase framework. Specific scenarios and styling content shift dynamically through Turn interactions, yet the overall experiential pathway remains standardized and consistent, establishing stable and predictable logic for product exploration.

### Journey-level Experience Outcomes
- **Predictable exploration rhythm**: From scenario entry to saved dressing references, users follow a consistent pathway; at any point, they can clearly identify their current stage and the next step ahead.
- **Progressive discovery**: Content is released progressively through the Turn mechanism, exposing users to styling possibilities beyond their initial expectations as they advance through the journey.
- **Aesthetic resonance**: During browsing and in-depth inspection, users encounter outfits aligned with their personal taste, which they identify with and respond to emotionally.
- **Styling confidence building**: Through filtering, comparison, and consolidation of chosen looks, users develop clearer styling judgment and gradually build confidence in their styling decisions.

These outcomes arise from the interplay between dynamically updated scenario content and a stable, consistent exploration pathway, and they address the core user motivations defined upfront.

### Closed Loop Alignment

Voyra's journey loop comprises user motivations, unified pathways, and experience outcomes. Rather than a unidirectional linear sequence, these elements continuously calibrate one another.

Motivations define the boundary for exploration and guide users into the standardized journey framework. A stable structural foundation, paired with dynamically refreshed scenario content, governs how experience outcomes take shape. Resultant aesthetic resonance and styling confidence reinforce the original motivations, reducing activation overhead and clarifying the direction of subsequent exploration.

This loop embodies the deliberate trade-off between Turn-driven dynamic content and a consistent exploration structure, and remains aligned with the predefined user persona and core motivations.

## Journey Scope and Limitations

This set of core user journeys covers the four defined primary scenarios. Centered on Turn-driven styling exploration and aligned with predefined core user motivations, it addresses the end-to-end experience chain of styling discovery, browsing evaluation, and styling-confidence building.

This journey definition is bounded to styling-exploration flows and does not encompass the full post-purchase lifecycle. Capabilities of higher complexity, including merchant backend operations, collaborative styling workflows, and advanced UGC governance, are reserved for consideration within journey design for subsequent releases.

The design rests on the foundational premise that scenario content and styling recommendations remain reliably available to sustain the exploration pathways outlined herein. User journeys falling outside these bounds are not treated as inputs for current design decisions and may be explored in future product iterations.