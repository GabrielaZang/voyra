# M05 Checkout

## Overview
The Checkout module provides the settlement process for authenticated users. It validates selected cart items, calculates order totals, coordinates order creation and payment initiation, and displays checkout and payment status feedback. This module focuses on the V1.0 core happy path and does not own post-creation order state transitions or order retrieval, which are fully owned by M07 Order.

## Business Scope
- Render the checkout page based on selected cart line items.
- Validate that all selected products exist and are published.
- Calculate item subtotals and the final payable order amount.
- Trigger M07 Order to create an order with a pending-payment state after successful checkout validation.
- Initiate the payment flow and display success or failure feedback.
- Automatically clear settled cart items after successful payment.
- Prevent duplicate checkout submissions based on checkout session constraints.

## Non-Goals / Limitations
- Order cancellation, refund, and return workflows are not implemented in V1.0.
- Persistent inventory reservation with automatic expiration is not implemented in V1.0.
- Inventory deduction logic is excluded from V1.0 scope. No stock reduction occurs upon order creation or successful payment. Potential overselling is accepted as a deliberate limitation for demo simplification.
- Discounts, coupons, and promotional pricing rules are unsupported in V1.0.
- Shipping address selection and shipping fee calculation are out of scope.
- No full distributed transaction framework such as Seata AT is introduced. The checkout flow adopts lightweight eventual consistency with business compensation. The primary inconsistent window exists between order creation and payment completion, where orders may remain in a non-confirmed state indefinitely in V1.0.
- Order modification after submission is not supported.

## Domain & Backend Service Mapping
- Backend ownership: Checkout Service.
- Frontend checkout pages rely on the Checkout Service for validation, calculation, and payment triggering.
- Order persistence is owned by M07 Order, product validity verification by M02 Product Discovery, and cart data sourcing by M03 Cart.

### Core Entities
- **CheckoutSession**: a temporary checkout record containing ID, authenticated user ID, selected cart item references, calculated totals, checkout status, and createdAt.

## External Dependencies

| Dependency | Direction | Invocation | Notes |
| :--- | :--- | :--- | :--- |
| Checkout Service | Called by this module | HTTP API | Checkout validation, amount calculation, and payment triggering. |
| M03 Cart | Called internally by the Checkout Service | HTTP API | Read selected cart items for validation; clear settled items after successful payment. |
| M02 Product Discovery | Called internally by the Checkout Service | HTTP API | Verify all referenced products are published and valid. |
| M07 Order | Called internally by the Checkout Service | HTTP API | Create pending-payment orders after checkout validation. |
| Payment Provider | Called internally by the Checkout Service | External API | Initiate third-party payment workflows. |
| Gateway + Security | Global dependency | Filter / internal validation | Restrict checkout routes to authenticated users only. |

## API Contracts
The frontend consumes the following endpoints exposed by the Checkout Service:

- **Prepare Checkout**: Load selected cart items, perform product validity checks, and return calculated order amounts.
- **Submit Checkout**: Generate a pending-payment order and initiate the payment process.

## Business Rules and Hard Constraints
- Only authenticated users can access the checkout flow. Unauthenticated users accessing checkout routes are redirected to the login page; after successful login, users return to the original checkout route without automatic replay of checkout submission actions.
- All selected cart items are validated during checkout. The entire checkout submission is rejected if any product is unpublished or deleted.
- Final payable amounts are calculated using real-time published product prices at checkout time; historical cart price snapshots are not trusted.
- Each checkout session is bound exclusively to one authenticated user.
- Orders are created with a pending-payment state before payment initiation. Only successful payment transitions an order to a confirmed valid state. Failed or abandoned payments leave orders in non-confirmed states, which are not displayed in the user order list in V1.0.
- Duplicate submission protection is enforced at the checkout session level. A single CheckoutSession can only be submitted once; all subsequent submissions for the same session are strictly rejected.
- Successfully paid orders trigger automatic removal of the corresponding settled items from the user’s shopping cart.
- No long-term inventory locks are held during the V1.0 checkout process.

## Acceptance Criteria
- Unauthenticated users accessing the checkout page are redirected to the login page.
- Valid selected cart items load correctly on the checkout page with accurate total calculations.
- Checkout submission fails if any included product is unpublished or deleted.
- Valid checkout submissions successfully create pending-payment orders and trigger the payment flow.
- Successful payment updates the order to a confirmed state and clears settled cart items.
- Payment failures display clear inline error prompts on the checkout page without page navigation.
- Duplicate submissions within the same checkout session are rejected and do not generate duplicate orders.
- The checkout page renders consistent loading, empty state, and error state UI.

## Pending Items
- Low-level implementation for checkout session duplicate submission prevention is pending backend confirmation.
- Third-party payment provider integration details and error code mapping are pending backend confirmation.
- Checkout page layout, loading states, and error presentation specifications are pending UI confirmation.
- Cleanup compensation strategy for unresolved non-confirmed zombie orders is pending backend confirmation.