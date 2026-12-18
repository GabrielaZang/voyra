# Voyra — User Journey

## Document Overview

This document describes the user journeys and experience goals for Voyra V1.0.
It covers end-to-end user actions and visible system feedback across scene exploration, product discovery, cart operation, demo sign-in, checkout, and order viewing.
This document aligns with the V1.0 product scope defined in Product Architecture. It describes user-facing behavior and experience logic only. Backend implementation details, service splitting, message queue logic, database rules, and concurrent write strategies are outside its scope.

## Target User Profile

This section defines the core user persona for Voyra V1.0 and serves as the baseline for feature and journey design decisions.

### Persona: Fashion Explorer

- **Basic attributes**:
  - **Browsing habits**:
    - Scene exploration: Users enter specific wear scenarios without a clear purchase target and explore preset outfit sets for styling inspiration.
    - Style discovery: Users explore apparel through scene browsing, preset outfit suggestions, and product browsing.
  - **Information preferences**:
    - Visual-first: Users rely on scene visuals, outfit looks, and product imagery to evaluate styling suitability.
    - Inspiration-driven: Users discover new aesthetics from scenario-based outfit content and respond to preset styles that match their personal taste.
- **Core motivations**:
  - **Decision drivers**:
    - Scene fit: Users look for outfit solutions that match specific occasions or wear scenarios.
    - Style match: Users explore apparel items and preset outfits that align with their aesthetic preferences.
  - **Emotional drivers**:
    - Inspiration seeking: Users browse scenarios and outfits to expand styling ideas and move beyond fixed dressing habits.
    - Decision confidence: Users review outfit and product references to support purchasing decisions.
- **Primary scenarios**:
  - Occasion-driven outfit scene browsing.
  - Gender-based preset outfit exploration and refresh.
  - Lookbook collection browsing and style reference viewing.
  - Preset AI styling Q&A for outfit evaluation.
  - Product category browsing and keyword-based product discovery.
  - Adding items to the cart and managing cart contents within the entry limit.
  - Demo account sign-in, checkout, and order result viewing.
- **Excluded roles**:
  - Professional stylists and commercial merchandisers requiring styling workflow tools.
  - Platform merchants and backend operators.
  - Resellers and second-hand apparel vendors.
  - Professional content creators and influencer management systems.

## Core User Journeys

This section defines the standardized, V1.0-scoped end-to-end user journeys. All flows match the finalized module boundaries of M01–M07.

### Occasion-Driven Scene Browsing

- **Trigger**: The user enters the Turn scene module from global navigation.
- **User Goal**: Explore scenario-based preset outfit inspiration for a specific occasion.
- **Key Steps**:
  - The user browses the scene list anonymously.
  - The user selects a scene to enter the scene detail page.
  - The system loads scene images and defaults to women's preset outfit suggestions.
  - The user switches between Men and Women to load outfit sets for the current scene and selected gender.
  - The user browses preset outfit cards in the order returned by the system.
  - The user opens an outfit to view the items included in it.
- **Success Outcome**: The user finds scenario-matched styling references for further product exploration.

### Outfit Refresh Journey

- **Trigger**: The user wants a new outfit set under the current scene.
- **User Goal**: Refresh the preset outfit set without switching scenes.
- **Key Steps**:
  - The user clicks the `New Outfit` button on the scene detail page.
  - The system shows a lightweight loading state and requests a new outfit set.
  - The system returns a random outfit set from the preset pool and excludes previously shown outfit IDs when possible.
  - If the outfit pool is exhausted, previously shown outfits may appear again.
  - Scene images and the current scene context remain unchanged.
- **Success Outcome**: The user receives a new set of preset outfit suggestions for the same scene and gender.

### Lookbook Browsing Journey

- **Trigger**: The user browses the lookbook collection.
- **User Goal**: Browse curated style collections and related apparel products.
- **Key Steps**:
  - The user browses lookbook cards in the order returned by the system.
  - The user opens a lookbook to view its cover visual, description, and linked products.
  - The user clicks a linked product to navigate to its product detail page.
- **Success Outcome**: The user discovers complete lookbook styling solutions and related products.

### Preset AI Styling Q&A Journey

- **Trigger**: The user needs styling guidance while exploring scenes and outfits.
- **User Goal**: Receive preset fashion-related answers for evaluating an outfit.
- **Key Steps**:
  - The user opens the AI chat panel on the scene detail page.
  - The user clicks a quick preset question or selects another predefined question.
  - The system returns a fixed preset answer without maintaining a chat history.
  - If the question does not match any preset QA content, the system returns the predetermined fallback reply.
- **Success Outcome**: The user receives styling guidance from preset QA content.

### Product Discovery Journey (M02)

- **Trigger**: The user intends to browse or search for specific apparel products.
- **User Goal**: Explore products through categories or keywords.
- **Key Steps**:
  - The user browses the men's or women's product category from global navigation.
  - The user enters keywords to search for matching products.
  - The user browses the product list and opens a product detail page.
  - The page displays basic information for valid published products. Deleted or unpublished products return an empty state or 404.
- **Success Outcome**: The user finds target products and moves toward the purchase stage.

### Cart Operation Journey (M03)

- **Trigger**: The user wants to add products to the cart for checkout.
- **User Goal**: Add items to the cart and manage cart contents within the system limit.
- **Key Steps**:
  - The user adds a valid published product to the cart.
  - The cart supports a maximum of 10 distinct line items.
  - If the limit is reached, the system rejects the additional item and shows an inline message.
  - The user views cart item quantities, subtotals, and the cart empty state as applicable.
- **Success Outcome**: The user completes cart entry within the stated limit.

### Demo Sign-In Journey (M01 and M04)

- **Trigger**: The user starts checkout or enters a login-required flow.
- **User Goal**: Sign in through the public demo account to continue the purchase flow.
- **Key Steps**:
  - The system blocks unauthorized checkout access and routes the user to demo sign-in.
  - The user signs in with the predefined public demo account.
  - The demo account can be signed in from multiple devices, and multiple devices may remain signed in at the same time.
- **Success Outcome**: The user can continue to cart checkout and order viewing.

### Checkout and Mock Payment Journey (M05)

- **Trigger**: The user confirms the cart items and proceeds to checkout.
- **User Goal**: Complete the simulated payment experience.
- **Key Steps**:
  - The user reviews valid cart items on the checkout page.
  - The user submits the checkout request.
  - The user completes the mock payment simulation.
  - The user sees the payment result.
- **Success Outcome**: The user sees a successful payment result and can proceed to view the order.

### Order View Journey (M07)

- **Trigger**: The user reaches the order view after a successful mock payment, or opens the Track Order page.
- **User Goal**: View the generated order information.
- **Key Steps**:
  - An order is created only after successful payment.
  - The user views read-only order detail information.
  - Order cancellation, refund, reorder, and receipt generation are unavailable in V1.0.
- **Success Outcome**: The user views the generated read-only order.

## Experience Principles

These principles guide all V1.0 interaction and exploration behavior.

- **Turn-centered exploration**: Turn scene exploration is the core visual product experience. Scene switching and outfit refresh expose users to varied styling directions and a varied visual browsing rhythm.
- **Scenario-aware styling**: The system prioritizes scenario-matched preset outfit content for the selected occasion, subject to preset outfit pool availability.
- **Styling inspiration first**: The product prioritizes aesthetic exploration and style inspiration over a pure merchandise listing, matching the user's main browsing motivation.
- **Clarity for confident decisions**: Interfaces maintain a clear information hierarchy and reduce cognitive load, helping users evaluate styling and purchase choices.
- **Preset and deterministic content**: Outfits, lookbooks, and QA content are preset. V1.0 provides no personalized recommendation or user-generated content.
- **Lightweight anonymous exploration**: Scenes, outfits, lookbooks, and preset QA can be browsed without signing in. Sign-in is required for cart and checkout flows.

## End-to-End Journey Summary

### Unified User Flow

The V1.0 user journeys follow this unified experience path:

**Anonymous Scene and Style Exploration → Product Discovery → Cart Entry → Demo Sign-In → Checkout and Mock Payment → Read-Only Order View**

- **Intent Entry**: Users start from scene exploration or product browsing with styling intent or purchase intent.
- **Turn-Based Exploration**: Users switch scenes, change genders, and refresh preset outfits to explore different styling options.
- **Product Verification**: Users follow outfit items to product detail and evaluate the merchandise.
- **Cart Consolidation**: Users add valid products to the cart within the entry limit.
- **Authenticated Checkout**: Users complete demo sign-in to access checkout.
- **Order Closure**: Users finish mock payment and view the read-only order result.

### Journey-Level Experience Outcomes

- **Predictable exploration rhythm**: Users follow a stable and consistent browsing and shopping path.
- **Progressive discovery**: Scenario-based preset content provides new styling references.
- **Aesthetic resonance**: Users can efficiently evaluate content that matches their visual taste.
- **Clear purchase closure**: Style exploration naturally leads to product selection and checkout.

### Closed Loop Alignment

User exploration intent, standardized journeys, and experience outcomes form a consistent loop.

Aesthetic exploration drives scene and outfit browsing. The unified journey keeps the experience predictable. The resulting product selection and checkout give exploration a clear purchase outcome and complete the V1.0 MVP loop.

## Journey Scope and Limitations

### In Scope for V1.0

- Anonymous scene, outfit, and lookbook browsing.
- Preset outfit refresh, gender switching, and scene navigation.
- Stateless preset AI fashion Q&A.
- Category and keyword-based product discovery.
- Cart entry with a maximum of 10 distinct line items.
- Demo sign-in and login-gated checkout.
- Mock payment and read-only order detail viewing.

### Out of Scope for V1.0

- Personalized recommendation algorithms and user-behavior-based content sorting.
- Product SKU/variant selection and inventory stock filtering.
- Real payment channels, order cancellation, refund, reorder, and receipt functions.
- Outfit collection, favorite saving, and personal wardrobe management.
- Free-form AI conversation and custom outfit generation.
- User-generated content, collaborative styling, and merchant backend management.
- Post-purchase logistics, delivery, and after-sales workflows.

All out-of-scope capabilities are excluded from V1.0 design and may be considered for future iterations.