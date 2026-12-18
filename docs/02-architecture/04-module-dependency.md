# Module Dependency

This document defines the explicit dependencies between the product business modules (M01–M07) of Voyra V1.0. It serves as the authoritative reference for frontend module integration and backend service interaction planning.

## Dependency Principles
- One-way dependency: dependencies flow from high-level business modules to lower-level base modules wherever possible. Circular dependencies are strictly prohibited.
- Contract isolation: modules interact only through defined API contracts, events, or approved shared state. Direct access to another module's database tables is prohibited.
- UI component reuse: shared UI components, such as product cards and common buttons, are managed by the global layout or a unified UI kit and must not be reimplemented in each module.
- Boundary separation: shared infrastructure such as the registry, gateway, centralized authentication, database, and cache are cross-cutting concerns and are not counted as business module dependencies.
- Module dependency ≠ microservice dependency: business module dependencies do not equal runtime call relationships between backend microservices. The authoritative service mapping is maintained in `00-service-mapping.md`.

## Module Dependency Matrix
The table below lists the direct dependencies of each module. A dependency refers to another business module required for the subject module to operate.

| Module ID | Module Name | Dependencies | Notes |
| :--- | :--- | :--- | :--- |
| **M01** | **Global Layout** | None | Provides the page shell, navigation, and shared layout elements. |
| **M02** | **Product Discovery** | M01 | Renders within the global layout and defines the shared product data contract. |
| **M03** | **Cart** | M01, M02 | Renders within the global layout and uses the shared product data contract from M02. Add-to-cart behavior belongs to M03. |
| **M04** | **Checkout & Payment** | M01, M03 | Reads selected cart items from M03 and creates an order only after successful payment. |
| **M05** | **User Account** | M01 | Renders within the global layout. Authentication remains a cross-cutting concern rather than a business-module dependency. |
| **M06** | **Turn Outfit** | M01, M02 | Renders within the global layout and uses the shared product data contract to render products inside scenes and outfits. |
| **M07** | **Order** | M01, M04 | Renders within the global layout. It displays read-only orders created by M04 after successful payment. M07 depends on the order creation contract, not on a runtime call to M04. |

## Key Interaction Flows
### Checkout Flow
- M03 passes the selected cart item snapshot to M04 for checkout.
- M04 processes the simulated payment. An order is persisted only after payment succeeds.
- After successful payment, the purchased cart line items are removed from M03; items not included in the order remain unchanged.
- M07 displays the persisted orders as read-only records.

### Discovery to Cart Flow
- M03 owns the add-to-cart action and uses the shared product data contract from M02.
- M03 updates its local cart state using the selected product snapshot.
- M03 enforces the cart limit of 10 distinct line items and shows an inline message when the limit is exceeded.
- M04 checks whether selected products are still available during checkout.
- V1.0 does not filter products by stock or disable add-to-cart based on stock.

### Turn Outfit Flow
- M06 loads scene images and outfits returned by the backend.
- M06 uses the shared product data contract from M02 to render products inside each outfit.
- `New Outfit` is a user-triggered random refresh handled by the backend outfit pool.
- V1.0 does not include personalized outfit recommendation logic.
- AI Chat in M06 only matches preset Q&A and does not maintain conversation context.

## Backend Service Mapping
This document defines dependencies at the product/business module level. The detailed mapping between business modules and backend microservices is maintained in `00-service-mapping.md`. Runtime service-to-service calls are not defined here.

## Version Statement
This document is the official module dependency specification for Voyra V1.0. Frontend integration, API design, and module development should follow the dependency topology defined here.