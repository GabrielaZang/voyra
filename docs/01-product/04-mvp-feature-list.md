# MVP Feature List

## Document Overview

This list defines the minimum viable feature set for Voyra V1.0. It is based on the defined user personas, finalized user journeys, and V1.0 scope boundaries.

Features are organized by priority. Capabilities outside the defined V1.0 scope are recorded only as post-V1 candidates and are not delivery targets for this release.

## Feature Classification

### Must-Have (Required for V1.0)

- **F-001 | Turn Scene Entry and Navigation**
  - **Alignment**: Occasion-Driven Scene Browsing
  - **Purpose**: Allow users to access and move between predefined Turn scenes.
  - **V1.0 Behavior**:
    - The user browses the scene list without signing in.
    - The user selects a scene to open the scene detail page.
    - The system loads the scene images and preset outfit suggestions for that scene.
    - Selecting another scene navigates to that scene and loads its images and outfit set.
  - **Boundary**: Scene switching is navigation, not an outfit refresh. V1.0 does not provide an unstructured browsing feed.

- **F-002 | Preset Outfit Suggestion Rendering**
  - **Alignment**: Occasion-Driven Scene Browsing
  - **Purpose**: Display preset outfit suggestions for the selected scene.
  - **V1.0 Behavior**:
    - The scene detail page defaults to Women's preset outfit suggestions.
    - The system renders the returned outfit cards in the supplied order.
    - The user opens an outfit to view the items included in it.
    - Outfit items lead to product detail pages.
  - **Boundary**: V1.0 provides no personalized recommendation algorithm and does not infer preferences from user history.

- **F-003 | Gender-Based Outfit Switching**
  - **Alignment**: Occasion-Driven Scene Browsing
  - **Purpose**: Let the user switch between Men and Women within the current scene.
  - **V1.0 Behavior**:
    - The user selects Men or Women on the scene detail page.
    - The system loads preset outfit suggestions for the current scene and selected gender.
    - Scene images and the current scene context remain unchanged.
  - **Boundary**: This is an explicit user selection, not system-driven personalization.

- **F-004 | Preset Outfit Refresh**
  - **Alignment**: Outfit Refresh Journey
  - **Purpose**: Request another set of preset outfit suggestions for the current scene and gender.
  - **V1.0 Behavior**:
    - The user clicks the `New Outfit` button.
    - The outfit area shows a lightweight loading state.
    - The system returns a random outfit set from the preset pool and excludes previously shown outfit IDs when possible.
    - When the outfit pool is exhausted, previously shown outfits may appear again.
  - **Boundary**: `New Outfit` does not switch scenes, reload scene images, or reshuffle individual items within an outfit.

- **F-005 | Lookbook Collection Browsing**
  - **Alignment**: Lookbook Browsing Journey
  - **Purpose**: Let users browse backend-configured lookbook collections and related products.
  - **V1.0 Behavior**:
    - The user browses lookbook cards in the supplied order.
    - The user opens a lookbook to view its cover visual, description, and linked products.
    - The user selects a linked product to open its product detail page.
  - **Boundary**: Lookbooks do not have a refresh action in V1.0, and lookbook items cannot be added to the cart directly.

- **F-006 | Preset AI Styling Q&A**
  - **Alignment**: Preset AI Styling Q&A Journey
  - **Purpose**: Provide fixed preset styling answers for predefined questions.
  - **V1.0 Behavior**:
    - The user opens the AI chat panel on the scene detail page.
    - The user selects a quick preset question or another predefined question.
    - The system returns a fixed preset answer.
    - If the question does not match any preset QA content, the system returns the predefined fallback reply.
  - **Boundary**: The AI is stateless, does not maintain chat history, and does not support free-form conversation, or color-pairing guidance.

- **F-007 | Product Category Browsing and Keyword Search**
  - **Alignment**: Product Discovery Journey (M02)
  - **Purpose**: Help users discover products through categories or keywords.
  - **V1.0 Behavior**:
    - The user browses the Men's or Women's product category from global navigation.
    - The user enters keywords to search for matching products.
    - The user browses the product list and opens a product detail page.
  - **Boundary**: Category browsing and search support anonymous access. V1.0 does not provide inventory stock filtering.

- **F-008 | Product Detail View**
  - **Alignment**: Product Discovery Journey (M02)
  - **Purpose**: Show basic information for a valid published product.
  - **V1.0 Behavior**:
    - The page displays the product image, name, price, category, and other basic information.
    - Deleted or unpublished products return an empty state or 404.
  - **Boundary**: V1.0 products have no SKU or variant dimension. Specification selection and adding items to the cart belong to M03.

- **F-009 | Cart Entry and Cart Management**
  - **Alignment**: Cart Operation Journey (M03)
  - **Purpose**: Let users add products to the cart and review cart contents.
  - **V1.0 Behavior**:
    - The user adds a valid published product to the cart.
    - The cart supports a maximum of 10 distinct line items.
    - If the limit is reached, the system rejects the additional item and shows an inline message.
    - The user views cart item quantities, subtotals, and the cart empty state.
  - **Boundary**: The 10-item limit refers to distinct line items, not the total quantity of one product. Cleanup of invalid cart entries is handled by implementation rules and is not expanded in this product document.

- **F-010 | Public Demo Sign-In**
  - **Alignment**: Demo Sign-In Journey (M01 and M04)
  - **Purpose**: Let users sign in through the predefined public demo account to continue checkout.
  - **V1.0 Behavior**:
    - The system blocks unauthorized checkout access and routes the user to demo sign-in.
    - The user signs in with the predefined public demo account.
    - The demo account can be signed in from multiple devices, and multiple devices may remain signed in at the same time.
  - **Boundary**: V1.0 does not provide registration, password reset, or full account management. Concurrent write behavior is left to later development rules.

- **F-011 | Checkout and Mock Payment**
  - **Alignment**: Checkout and Mock Payment Journey (M05)
  - **Purpose**: Let users review cart items and complete a simulated payment.
  - **V1.0 Behavior**:
    - The user reviews valid cart items on the checkout page.
    - The user submits the checkout request.
    - The user completes the mock payment simulation.
    - The user sees the payment result.
  - **Boundary**: V1.0 does not provide real payment channels.

- **F-012 | Payment Result and Read-Only Order View**
  - **Alignment**: Order View Journey (M07)
  - **Purpose**: Show the payment result and the generated read-only order.
  - **V1.0 Behavior**:
    - An order is created only after successful payment.
    - After a successful mock payment, the user views the generated order.
    - The user can also open the Track Order page and view read-only order details.
  - **Boundary**: V1.0 does not provide order cancellation, refund, reorder, confirmation of receipt, or receipt generation.

### Should-Have (V1.0 Enhancements)

No separate Should-have features are defined for V1.0.

The former confidence-reference feature is part of basic scene and outfit browsing. The former predefined-keyword feature is merged into the preset AI QA feature.

### Further Pipeline (Post-V1 Candidates)

These are candidate extensions beyond the V1.0 core journey. They are not committed deliverables for the current release.

- **FP-001 | Expanded AI Conversational Q&A**
  - **Alignment**: Preset AI Styling Q&A
  - **Purpose**: Explore broader user input and richer conversational styling guidance.
  - **Potential Behavior**:
    - Support a wider range of user questions.
    - Provide more natural, contextually relevant answers.
  - **Boundary**: Free-form conversation is not part of V1.0.

- **FP-002 | Operator Content Management**
  - **Alignment**: Operator workflow enablement
  - **Purpose**: Let operators maintain scenes, styling assets, and lookbook content.
  - **Potential Behavior**:
    - Manage scene entries.
    - Maintain preset outfit pools.
    - Configure lookbook collections.
  - **Boundary**: Operator management is outside the V1.0 end-user journey. V1.0 content is maintained through backend configuration.

- **FP-003 | Preference-Based Outfit Refinement**
  - **Alignment**: Turn-centered exploration
  - **Purpose**: Refine outfit suggestions using historical interactions and inferred preferences.
  - **Potential Behavior**:
    - Use user interaction history to adjust outfit suggestions.
    - Refine results based on inferred style preferences.
  - **Boundary**: This depends on user behavior data and preference reasoning, so it is not a V1.0 feature.

## Traceability and Rationale Board

This section records how the feature list aligns with the finalized experience principles and user journeys. It also records intentional V1.0 scope trade-offs.

### Design Decision: Turn-Centered Exploration Mechanism

- **Traceable Source**: Experience Principle - Turn-centered exploration.
- **Core Rationale**: Turn scene navigation is the main exploration path. Scene switching loads another scene's images and preset outfit set, while `New Outfit` requests another outfit set for the current scene and gender.
- **Selected Direction**: V1.0 uses discrete scene navigation and outfit refresh rather than an infinite browsing feed.
- **Intentional Omission and Trade-off**: The current outfit set is not reshuffled item by item, and the page is not turned into a continuous recommendation stream.
- **Open Questions**: The exact transition animation for outfit refresh remains pending UI confirmation.

### Design Decision: Scenario-Aware Styling Presentation

- **Traceable Source**: Experience Principle - Scenario-aware styling.
- **Core Rationale**: The system prioritizes preset outfit suggestions that match the selected scene.
- **Selected Direction**: Scene images and outfit sets correspond to the active scene.
- **Intentional Omission and Trade-off**: Matching is prioritized rather than guaranteed. When the outfit pool is exhausted, previously shown outfits may appear again.
- **Open Questions**: No additional filtering is introduced in V1.0.

### Design Decision: End-to-End Shopping Journey

- **Traceable Source**: End-to-End Journey Summary.
- **Core Rationale**: V1.0 covers the path from scene or product exploration to product detail, cart entry, demo sign-in, checkout, mock payment, and read-only order viewing.
- **Selected Direction**: The feature list follows the finalized nine user journeys and the M01-M07 module boundaries.
- **Intentional Omission and Trade-off**: Complex multi-branch navigation and scattered shortcut entries are not added in V1.0, keeping the journey focused.
- **Open Questions**: Additional quick-access paths may be considered in later versions based on usage.

### Design Decision: AI Assistant Progressive Enhancement Strategy

- **Traceable Source**: Further Pipeline - FP-001.
- **Core Rationale**: V1.0 keeps the AI assistant limited to preset QA. Broader conversational capability is reserved for later evaluation.
- **Selected Direction**: V1.0 supports predefined question selection and fixed answers.
- **Intentional Omission and Trade-off**: Free text instructions, semantic intent parsing, and open-ended color guidance are not delivered in V1.0.
- **Open Questions**: Future capability boundaries require continuous verification against real user intent types.

### Design Decision: V1.0 Overall Scope Control and Boundary Definition

- **Traceable Source**: Full-document boundary regulation.
- **Core Rationale**: V1.0 stabilizes the core experience by focusing on Turn-centered exploration, scenario-based preset styling, and the complete shopping loop.
- **Selected Direction**: The Must-have list covers scene browsing, outfit refresh, lookbooks, preset QA, product discovery, product details, cart entry, demo sign-in, checkout, mock payment, and read-only order viewing.
- **Intentional Omission and Trade-off**: Personalized recommendations, SKU and variants, inventory filtering, real payment, favorite saving, free-form AI conversation, operator management, and post-purchase workflows are deferred.
- **Open Questions**: Subsequent iteration priorities will be determined based on user feedback and technical complexity assessment.