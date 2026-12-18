# Voyra — Product Architecture

## Layered Architecture Overview

Voyra organizes V1.0 into three layers from a product perspective: presentation, business logic, and data. This separation keeps UI interactions, Turn scene exploration, preset outfit suggestions, and underlying data resources decoupled, so each product area can be refined independently.

### Presentation Layer

#### Views and Pages

This section covers all user-facing views, including global navigation, the Turn scene explorer, product listings, product detail, cart, checkout, order tracking, demo sign-in, and the preset AI chat embedded in the scene detail page.

#### Interactive Controls and UI Feedback

- **User interaction points**
  - Turn scene entry and outfit refresh actions.
  - Keyword search submission.
  - Page navigation and browsing clicks.
  - Demo sign-in submission.
  - Add-to-cart and checkout actions.
  - Preset AI QA submission.
- **Basic UI feedback states**
  - Loading states.
  - Empty states.
  - Error and simple feedback messages.

#### Responsibility Boundary

- **In-Scope**
  - Capture user interactions.
  - Dispatch events upward.
  - Render views and async results.
  - Present basic UI feedback states.
- **Out-Of-Scope**
  - Evaluate business rules and action eligibility.
  - Transform raw data, process payloads, or persist records.
  - Run authentication and authorization verification.
  - Implement advanced interaction logic and sophisticated feedback.

### Business Logic Layer

The Business Logic Layer sits between the presentation layer and the data layer. It receives commands from the presentation layer, evaluates business rules, orchestrates core product workflows, and packages results for the presentation layer.

- **In-Scope**
  - Validate incoming requests and enforce business-level constraints.
  - Orchestrate multi-step workflows and coordinate execution logic.
  - Transform and aggregate data into structured response models for the presentation layer.
  - Handle cart summary, checkout flow, and order result presentation.
- **Out-Of-Scope**
  - Render views, UI layouts, or interactive feedback mechanisms.
  - Write raw SQL or implement low-level persistence details.
  - Handle HTTP routing, infrastructure configuration, or low-level serialization details.

### Data Layer

The data layer is the lowest-level persistence abstraction in the system. It exposes standardized data access interfaces, encapsulates storage internals, and abstracts away underlying implementation differences. It is invoked by the business logic layer and holds no business rules.

- **In-Scope**
  - Execute CRUD operations and construct queries against the underlying storage.
  - Map database records to domain entities and vice versa.
  - Enforce data constraints and preserve data integrity.
- **Out-Of-Scope**
  - Evaluate business rules or perform semantic validation.
  - Define transaction boundaries or orchestrate cross-service workflows.
  - Assemble response models for the presentation layer.

## Product Experience Areas

This section groups Voyra by user-facing experience areas. Each area maps to the corresponding architecture module; backend service split, inter-service contracts, messaging, and persistence details are defined in the architecture documents.

### Global Navigation and Entry (M01 Global Layout)

- Deliver global navigation, men's and women's category entry, search entry, and footer content.
- Intercept entry to sign-in-required features and route users to the demo sign-in flow.
- Does not own the sign-in business itself; sign-in belongs to M04 User Account.

### Product Discovery (M02 Product Discovery)

- Provide category pages, keyword search results, product lists, and product detail.
- Product detail shows images, name, price, category, and other basic information. No size or color variants are available in V1.0.
- Provide the entry into the add-to-cart flow; cart interaction belongs to M03 Cart.
- Missing or delisted products return empty results or a 404 state; stock-out filtering is not applied.

### Cart Experience (M03 Cart)

- Support add-to-cart interaction, cart line items, quantity and subtotal display, and the cart empty state.
- The cart holds up to 10 distinct line items. Adding beyond the limit is rejected with an inline prompt; the exact prompt control and copy are defined in later UI rules.
- Cart cleanup rules tied to order creation are handled at the architecture level and are not described in this product document.

### Demo Sign-in (M04 User Account)

- Sign in through a public predefined demo account. Registration, password reset, and full account management are excluded.
- The demo account can be signed in from multiple devices, and multiple devices may remain signed in at the same time.
- Demo data can be reset to its initial state.

### Turn Outfit Experience (M06 Turn Outfit)

Scenes, preset outfit suggestions, lookbooks, and preset Q&A can be browsed without signing in.

#### Scene Entry and Gender Default

- Users click scene imagery to enter the scene detail page.
- Women's outfit suggestions are loaded by default. Switching between Men and Women loads the outfit set for the same scene and selected gender.

#### Lookbook-style Outfit Display

- Outfits are presented as pictorial collections rather than a flat product list.
- Clicking an item opens the product detail.
- The lookbook collection is backend-configured. The frontend renders the collection in the supplied order and does not apply client-side recommendation or sorting logic.

#### Refresh and Scene Navigation

- Selecting another scene is scene navigation, not a refresh. It loads the new scene's images and outfit set.
- The `New Outfit` button re-requests an outfit set for the current scene and gender. Turn Service randomly returns outfits from the backend-maintained pool and excludes previously shown outfit IDs when possible.
- When the outfit pool is exhausted, `excludeIds` is ignored, and the returned outfit set may include previously shown outfits.
- `New Outfit` does not switch scenes, reload scene images, or reshuffle individual items within an outfit.
- The outfit list displays a lightweight loading state while a new outfit set is requested. The exact transition animation is pending UI confirmation.
- Lookbook recommendations do not have a refresh action in V1.0. The frontend renders the backend-configured lookbook collection in the supplied order.

#### Preset AI Chat

- Embedded in the scene detail page, it answers predefined outfit-related questions based on the current scene or outfit context.
- It is stateless, does not store chat history, and does not support free-form conversation or personalized styling in V1.0.

### Shopping and Checkout Journey (M03 Cart, M05 Checkout, M07 Order)

- **Cart Review**: Review selected items and the total before checkout.
- **Checkout and Mock Payment**: Confirm order details and complete mock payment. No real payment is processed in V1.0.
- **Payment Result**: Display success or failure feedback after payment.
- **Read-only Order Detail and Track Order**: View the order created after successful payment. Order detail is read-only. Cancel, refund, order confirmation receipt, and reorder are excluded.

## Product Boundaries

- V1.0 does not include personalized recommendations, stock-out filtering, or product variants and SKUs.
- AI chat is preset QA only; free-form conversation, chat history, and AI-generated visuals are not supported.
- This document describes user-facing areas and responsibilities only. Backend service ownership, inter-service events, database structure, and transaction rules are defined in the architecture documents.