# M07 Order

## Overview
The Order module is responsible for persisting order records and providing read-only lookup after a successful payment. It powers the "Track Order" page, where users can view their paid orders and open order details.

An order record is created only after payment succeeds. Abandoned checkout flows and failed payments do not produce stored order data. This module maps to an independent **Order Service** on the backend.

Order items store product name, cover image, and unit price snapshots captured at checkout. Historical orders therefore remain intact if the product is later renamed, re-imaged, repriced, or removed.

## Business Scope
- **Order Creation:** Create an order record only after payment succeeds.
- **Track Order:** Display a paginated list of the current user's paid orders on the "Track Order" page.
- **Order Details:** Show read-only details for a single order.
- **Order Information:** Display the order number, order status, creation time, purchased line items, product name, cover image, quantity, unit price, currency, and total order amount.
- **Cart Cleanup:** Remove the purchased line items from the cart after a successful order; items not included in the order remain unchanged.

## Non-Goals / Limitations
- **No Unpaid Orders:** No provisional orders are retained. If payment fails or the user leaves checkout, no order data is persisted.
- **V1.0 Scope:** Order cancellation, refunds, returns, receipt confirmation, and reordering are out of scope.
- **Single Status:** V1.0 supports only the `PAID` status, with no subsequent state transitions. The status field is reserved for future extensibility.
- **No Notifications:** No order notifications, such as email or push messages, are provided in this version.
- **No Payment Method Display:** Payment method display is not included in V1.0 order details.
- **Read-Only Pages:** The order list and detail pages do not provide actions that modify or delete orders.

## Domain & Backend Service Mapping
- **Business Module:** M07 Order
- **Backend Service:** Order Service
- **Dependencies:**
  - Order creation is triggered by the successful payment callback workflow.
  - Checkout line-item snapshots come from M03 Cart at the time of payment.
  - M02 Product Discovery provides product reference data during checkout preparation. Order Service does not call M02 when querying stored orders.
  - The payment success callback only confirms payment and triggers order creation; it does not carry product name, image, or price snapshots.
  - Persistence details are handled by the Order Service data access layer using native MyBatis. MyBatis-Plus is not used in V1.0.

### Core Entities
- **Order:** Contains the internal order ID, order number, `orderStatus`, `totalAmount`, `currency`, payment time, and creation time.
- **OrderItem:** Contains the order ID, product ID, `productName`, `productImage`, `unitPrice`, `currency`, and `quantity`.

## External Dependencies

| Dependency | Direction | Invocation | Description |
| :--- | :--- | :--- | :--- |
| **Order Service** | Called by Client | HTTP API | Retrieve the paginated order list and order details. |
| **Payment Service** | Inbound Trigger | Webhook | Successful payment callback that triggers order creation. |
| **M03 Cart** | Indirect / Checkout Snapshot | Data Reference | Provides selected cart item snapshots used to create order items. |
| **M02 Product Discovery** | Indirect Reference | Product Lookup Before Checkout | Supplies product reference data while preparing checkout; Order Service does not call M02 when querying orders. |
| **Gateway + Security** | Global Dependency | Filter / Authentication | Requires login before allowing access to the order list or details. |

## API Contracts
- **List Orders:** Fetch a paginated list of paid orders visible to the current authenticated user, sorted by payment time in descending order.
- **Get Order Detail:** Fetch a specific order's read-only details by order ID.

## Business Rules and Hard Constraints
- **Creation Trigger:** An order is created only after the successful payment callback is fully processed.
- **Access Rule:** Track Order requires login. Logged-out users cannot access the order list or order details.
- **Read-Only:** Order records are immutable in V1.0. No update or delete operation is exposed.
- **Snapshot Data:** Each order item stores the product name, cover image, and unit price at checkout. Later changes to the product name, image, or price, as well as product removal, do not affect stored orders.
- **Currency:** V1.0 uses the platform-specified currency. The currency is persisted with the order and its monetary values to keep the contract consistent.
- **Order Number:** The order number is a backend-generated business identifier. It must be globally unique, human-readable, and safe to display. The database auto-increment primary key is not exposed directly. The exact format is an implementation detail of Order Service.
- **Order List:** The order list is paginated and sorted by payment time in descending order. The page size and pagination UI are pending UI review.
- **Status:** The fixed V1.0 status is `PAID`. The field is reserved for future iterations.
- **Cart Cleanup:** After successful payment, only the cart items included in that order are removed. Cart items not included in the order remain unchanged.
- **Empty State:** When the user has no orders, Track Order displays `You don't have any orders yet` and a `Continue shopping` button that returns to the home page. No recommended products are added.
- **Detail Access:** If the requested order does not exist or is not visible to the current user, the service returns an appropriate not-found response rather than exposing another user's order.

## Persistence Note
- The Order Service data access layer uses native MyBatis for single-table CRUD, pagination, and required SQL queries.
- MyBatis-Plus is not included in the V1.0 technical stack.
- This section records the stack decision at the contract boundary; detailed mapper and SQL design belongs to the service technical design document.

## Acceptance Criteria
- **List Visibility:** After successful payment, the new order appears in Track Order with the status shown as `Paid`.
- **List Ordering and Pagination:** Orders are sorted by payment time in descending order and returned according to the agreed pagination rule.
- **Detail View:** Selecting an order opens a read-only detail view showing the order number, status, creation time, line items, product name, cover image, quantity, unit price, currency, and total amount.
- **Snapshot Integrity:** Later changes to a product's name, cover image, or price, as well as product removal, do not modify the stored order snapshot.
- **Login Guard:** Logged-out users cannot open Track Order or order details. After login, they return to the page that initiated the login flow.
- **Failed Checkout:** Failed payments and abandoned checkout sessions create no order record.
- **Cart Cleanup:** The purchased items are removed from the cart, while unrelated cart items remain.
- **Empty State:** An orderless user sees `You don't have any orders yet` and `Continue shopping`, with no product recommendations.
- **Payment Method:** The order detail page does not display a payment method in V1.0.
- **Persistence Stack:** The Order Service implementation uses native MyBatis and does not introduce MyBatis-Plus.

## Pending Items
- Track Order page layout, page size, and pagination control style are pending UI review.
- The exact not-found response behavior for an inaccessible order is pending API contract review.