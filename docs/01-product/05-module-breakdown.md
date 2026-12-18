# Module Breakdown

## Module Overview

This document defines the V1.0 business module breakdown for Voyra. Modules are organized by business boundary and follow the principles of single responsibility and loose coupling.

V1.0 covers scene-driven outfit exploration, lookbook browsing, preset AI styling Q&A, product discovery, cart operations, demo sign-in, checkout with mock payment, and read-only order viewing.

Capabilities outside this scope are recorded only as post-V1 candidates.

## Platform Technology Baseline

- **Frontend**: React, TypeScript, shared component library, utility functions, constants, and frontend state management.
- **Backend**: JDK 17, Maven, Spring Boot 3, Spring Cloud, Nacos, Spring Security, MyBatis, MySQL, Redis, RabbitMQ, Gateway, Git, and Linux.

## Primary Business Modules

### M01 | Demo Sign-In

- **Responsibility**: Provides the public demo sign-in flow and blocks checkout access until the user signs in.
- **Frontend**: Renders the demo sign-in page and handles the login redirect.
- **Backend**: Receives the demo sign-in request and uses the account and session support provided by M04.
- **V1.0 Scope**: Supports multiple devices remaining signed in at the same time. Registration, password reset, and full account management are not included.
- **Dependencies**: M04.

### M02 | Product Discovery

- **Responsibility**: Provides category browsing, keyword search, and product detail viewing.
- **Frontend**: Renders category pages, search results, product lists, and product detail pages.
- **Backend**: Returns published product information for browsing, search, and detail viewing.
- **V1.0 Scope**: Products have no SKU or variant dimension. V1.0 does not perform inventory stock filtering. Deleted or unpublished products return an empty state or 404.
- **Dependencies**: None.

### M03 | Cart

- **Responsibility**: Manages adding products to the cart and reviewing cart contents.
- **Frontend**: Renders cart item quantities, subtotals, the cart entry point, and the empty state.
- **Backend**: Stores and returns cart items for the signed-in demo user.
- **V1.0 Scope**: Supports a maximum of 10 distinct line items. Invalid cart entry handling is not expanded in this product document.
- **Dependencies**: M02, M04.

### M04 | Account and Authentication Support

- **Responsibility**: Manages the demo account record and authentication session support.
- **Frontend**: Provides shared authentication state handling.
- **Backend**: Maintains the demo account record and supports authenticated sessions.
- **V1.0 Scope**: Supports the public demo account and multi-device sign-in. It does not provide full account management.
- **Dependencies**: None.

### M05 | Checkout and Mock Payment

- **Responsibility**: Lets users review cart items and complete a simulated payment.
- **Frontend**: Renders the checkout page and payment result.
- **Backend**: Returns checkout information and simulates payment success.
- **V1.0 Scope**: No real payment channel is included.
- **Dependencies**: M03, M04.
- **Downstream Flow**: Successful mock payment leads to M07 order creation.

### M06 | Scene & Outfit Exploration

- **Responsibility**: Covers scene browsing, preset outfit suggestions, gender switching, outfit refresh, lookbook collection browsing, and preset AI styling Q&A.
- **Frontend**: Renders scene detail pages, outfit cards, lookbook collections, and the preset Q&A panel.
- **Scene and Outfit Behavior**: Returns scene images and preset outfit suggestions. `New Outfit` requests another outfit set for the current scene and gender and excludes previously shown outfit IDs when possible. When the outfit pool is exhausted, previously shown outfits may appear again.
- **Lookbook Behavior**: Returns backend-configured lookbook cards and linked products.
- **Preset Q&A Behavior**: Returns fixed answers for predefined questions. If no preset QA matches, it returns the predefined fallback reply.
- **V1.0 Scope**: No personalized recommendation algorithm, free-form conversation, chat history, color-pairing guidance, or external AI API call is included. Lookbook items cannot be added to the cart directly.
- **Dependencies**: M02 for product detail links.

### M07 | Order

- **Responsibility**: Creates and displays read-only orders after successful mock payment.
- **Frontend**: Renders the payment result and the Track Order page.
- **Backend**: Creates an order only after successful payment and returns the order details.
- **V1.0 Scope**: Order details are read-only. Order cancellation, refund, confirmation of receipt, reorder, and receipt generation are not included.
- **Dependencies**: M05.

## Key Cross-Module Flows

- The user adds a product from M02 to the M03 cart.
- M03 enters M05 for checkout and mock payment.
- A successful mock payment in M05 leads to M07 order creation and read-only order viewing.
- M06 outfit and lookbook items link to M02 product details.
- M01 uses M04 for demo account authentication.

Cross-service calls, event contracts, idempotency, retry behavior, and database split details are defined in the corresponding module contract and architecture documents.

## Post-V1 Candidates

- **Expanded AI Conversation**: Free-form user input and richer conversational styling guidance.
- **External AI API Integration**: Calls an external AI service for broader question coverage.
- **Operator Content Management**: Backend management for scenes, outfit pools, and lookbooks. In V1.0, this content is maintained through backend configuration, and no operator management interface is provided.
- **Preference-Based Outfit Refinement**: Uses historical interactions to adjust outfit suggestions.

These capabilities depend on free-form input, semantic recognition, or user behavior data. They are not part of V1.0.