# M06 Turn Outfit

## Overview
The Turn Outfit module provides outfit-discovery capabilities at the product level: scene-based outfit recommendations, lookbook recommendations, and preset outfit Q&A. Users can browse scenes, switch between Men and Women, refresh outfit recommendations, view scene images and outfit details, explore lookbook recommendations, and ask preset outfit-related questions.

This module is split into three independent backend services: Turn Service, Lookbook Service, and AI Chat Service. This separation prevents high-latency AI workflows from blocking the core outfit-discovery flow.

## Business Scope

### Turn Scene-Based Outfit Recommendation
- Display the list of outfit scenes.
- Load women's outfit recommendations by default when entering a scene. Users can switch between Men and Women from the sidebar to load recommendations for the selected gender.
- Display a set of scene images on the scene detail page. The expected range is 5–7 scene images, subject to final UI design.
- Display outfit recommendation cards returned by the backend. The backend determines how many outfits are returned for a scene and gender; the frontend renders exactly the outfits returned, in the order supplied by the backend. If no outfits are returned, the outfit list is not displayed.
- Clicking an outfit card opens the outfit detail view.
- The outfit detail view shows the outfit's item hotspots. Each hotspot binds to one constituent item. Clicking an item navigates to the M02 product detail page.
- The `New Outfit` button lets the user actively refresh the outfit set for the current scene and gender. Turn Service returns outfits randomly from the backend-maintained outfit pool, excluding previously shown outfit IDs when possible. The refresh uses lightweight loading and visual transition states.

### Lookbook Recommendations
- V1.0 provides lookbook recommendations as a backend-configured collection. Lookbooks are presented as cards, and the frontend renders the collection returned by the backend in the supplied order; the frontend does not apply client-side recommendation logic.
- The lookbook detail page shows a large hero image, description, and linked products. Clicking a linked product navigates to its product detail page.
- An AI chat entry is available on the lookbook page. Opening the chat panel does not automatically carry lookbook context.

### AI Chat Preset Q&A
- Provide a chat-style interface that matches incoming questions with predefined answers.
- Quick-action question buttons sit above the input box. Clicking a button sends the corresponding question automatically.
- Return a fallback message when no matching preset answer exists.

## Non-Goals / Limitations
- No live large-language model is integrated for V1.0. Q&A relies only on preconfigured preset QA and does not support open-ended AI generation.
- Users cannot create custom outfits, upload images, or define custom scenes.
- Outfit recommendations and lookbook recommendations do not expose direct add-to-cart actions. Cart operations belong to M03 Cart and must be performed on the product detail page.
- No personalized recommendation algorithm is implemented in V1.0. The outfit recommendation pool is refreshed on user request; the lookbook recommendation collection is limited to backend-configured lookbooks. Rule-based ranking or personalization may be added in later releases.
- User browsing history and outfit collections are not persisted; collection features are out of scope for V1.0.
- The V1.0 AI Chat Service is stateless. It does not persist chat history, and each request matches against preset content independently.

## Domain & Backend Service Mapping
- Product module ownership: M06 Turn Outfit.
- Backend service breakdown:
  - Turn Service: scene list, scene images, gender switching, outfit recommendation sets, outfit details, and item hotspots.
  - Lookbook Service: lookbook cards, lookbook details, and linked-product hotspots.
  - AI Chat Service: preset Q&A configuration, quick questions, and answer resolution.
- Base product information is provided by M02 Product Discovery after navigation to the detail page.

### Core Entities
- Scene: ID, scene name, gender classification, `coverImage`, `sceneImages`, description, `sortOrder`, `createdAt`.
- OutfitRecommendation: ID, scene ID, gender, `coverImage`, `itemHotspots`, `createdAt`.
- ItemHotspot: maps to one product item through `productId` and carries `displayOrder` to control hotspot rendering sequence.
- Lookbook: ID, `coverImage`, description, linked-product hotspots, display copy, `createdAt`.
- PresetQA: question, fixed reply, category tag, `sortOrder`, `createdAt`.

## External Dependencies

| Dependency | Direction | Invocation | Notes |
|---|---|---|---|
| Turn Service | Called by this module | HTTP API | Retrieve scene list, scene images, gender-specific outfit recommendations, and outfit details. |
| Lookbook Service | Called by this module | HTTP API | Retrieve lookbook recommendation cards, lookbook details, and linked-product hotspots. |
| AI Chat Service | Called by this module | HTTP API | Return preset outfit Q&A results. |
| M02 Product Discovery | Navigation call | Frontend route / HTTP API | Navigate to product detail on item click and validate that the product is published. |
| Gateway + Security | Global dependency | Filter / internal validation | Routes allow anonymous access; no authentication is required for scene, outfit, and lookbook endpoints. |

## API Contracts
Frontend consumes endpoints exposed by the corresponding services within this module:
- List Scenes: Fetch all available scenes, including scene metadata.
- Get Scene Images: Fetch the scene images for a scene.
- Get Outfits by Scene: Fetch outfit recommendations by scene ID and gender. Accepts `excludeIds` to filter out previously displayed outfits for `New Outfit` refreshes.
- Get Outfit Detail: Fetch outfit details and item hotspots by recommendation ID.
- List Lookbooks: Fetch the backend-configured lookbook recommendation collection.
- Get Lookbook Detail: Fetch the lookbook hero image, description, and linked products by lookbook ID.
- Get Preset QA: Fetch available quick preset questions; submit a question to receive the predefined answer.

## Business Rules and Hard Constraints
- Scenes, scene images, outfit recommendations, and lookbook recommendations are available to unauthenticated users; login is not required.
- If a scene has no scene images, the scene detail page renders the predefined empty state. If a scene has no outfit recommendations for the selected gender, the outfit list is hidden and the predefined empty-state prompt is displayed.
- Items bound to outfit recommendations and lookbooks must be published products. Hotspots for deleted or unpublished products are silently hidden; the frontend renders only valid hotspots.
- Scenes and outfit recommendations are sourced from backend preconfiguration. V1.0 does not implement personalized recommendation algorithms.
- Scene list items and quick preset questions are rendered in the order supplied by the backend. Scene and PresetQA ordering is controlled by the backend through `sortOrder`; the frontend does not apply client-side sorting.
- The lookbook recommendation collection is configured and returned by the backend. The frontend renders lookbooks in the supplied order and does not apply client-side sorting or recommendation logic. If the backend returns no lookbooks, the lookbook area renders the predefined empty state.
- `New Outfit` requests are handled by Turn Service. The endpoint accepts `sceneId`, `gender`, and `excludeIds`, and returns outfits from the backend-maintained pool, excluding any supplied IDs that exist in the pool. IDs that do not exist in the pool are silently ignored. If the pool is exhausted, `excludeIds` is ignored and a new random set is returned.
- `excludeIds` is optional and accepts at most 50 outfit IDs. A request containing more than 50 IDs fails validation with `400 Bad Request`.
- The number of outfits returned for a scene and gender is determined by the backend. The frontend renders the returned outfits in the supplied order and does not assume a fixed number.
- The number of constituent items in an outfit is determined by the backend. The frontend renders the returned item hotspots and does not assume a fixed item count.
- Q&A matching works only against predefined questions. The fallback reply is: `Hmm, that's beyond my fashion knowledge for now.`
- Waterfall layout is not used for lookbooks.
- All items within this module only support navigation to product detail. Purchase flows are completed on the product detail page and within M03 Cart.

## Acceptance Criteria
- Unauthenticated users can load the scene list and scene images.
- Switching between Men and Women loads the correct set of outfit recommendations for the selected gender.
- The scene detail page renders the returned scene images.
- The scene detail page renders exactly the outfit recommendations returned by the backend, in the supplied order; if none are returned, the outfit list is hidden.
- The outfit detail view renders its item hotspots.
- Clicking recommendation items or lookbook linked products navigates to the corresponding product detail page.
- Hotspots for deleted or unpublished items are hidden automatically, and the page renders without errors.
- Lookbooks render as cards; the lookbook detail page displays the hero image, description, and linked products.
- The lookbook recommendation area renders the backend-configured collection; if none are returned, the predefined empty state is displayed without errors.
- Clicking quick preset questions returns the configured answer; unmatched questions return the predefined fallback message.
- A scene with no scene images renders the predefined empty state without errors.
- A scene with no outfits for the selected gender hides the outfit list and renders the predefined empty-state prompt without errors.
- An `excludeIds` list containing non-existent IDs is handled without errors. A list containing more than 50 IDs returns `400 Bad Request`.
- Scene list items and quick preset questions render in the order supplied by the backend without client-side reordering.
- Scene list, scene detail, and lookbook list show loading placeholders during initial data fetch.
- The `New Outfit` refresh shows a lightweight loading state on the outfit list area.
- All empty states (no scene images, no outfits, no lookbooks) render the predefined empty-state prompt.

## Pending Items
- Expected platform scene count: 5–7. Final count is subject to UI layout review.
- Expected scene images per scene: 5–7. Final count is subject to UI design.
- Exact preset QA content will be filled in a later content phase and does not block V1.0 development.
- New Outfit refresh animation and lookbook UI specifications are pending UI confirmation.
- Rule-based ranking or personalized lookbook recommendations are deferred to later releases.