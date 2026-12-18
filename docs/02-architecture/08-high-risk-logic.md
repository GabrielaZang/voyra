# High Risk Logic

This document defines the high-risk core business logic, mandatory constraints, prohibited behaviors, failure-handling strategies, minimum fault-tolerance boundaries, and human decision scope for Voyra V One Point Zero.

This document does not replace the M zero two, M zero three, M zero four, M zero six, and M zero seven module contracts. It only covers logic where implementation errors could cause incorrect payment results, duplicate orders, inconsistent data, accidental cart deletion, broken cross-service data boundaries, sensitive information leaks, or abnormal demo data.

All code involving orders, payments, event consumption, data consistency, cart cleanup, and demo data reset must follow this document.

## High-Risk Logic Criteria

A logic qualifies as high-risk in Voyra V One Point Zero when it meets any of the following:

- Affects payment result determination or order creation.
- May produce duplicate data, dirty data, residual data, or data loss.
- May accidentally delete cart items or incorrectly clean business data.
- Breaks microservice data boundaries or causes cross-service unauthorized reads and writes.
- May record sensitive information or print full payloads.
- May incorrectly reset demo data or compromise demo environment stability.
- May involve duplicate message consumption, retry on failure, or idempotency checks.

## Payment Result and Order Idempotency

### Core Rule

Only one order can be created per `paymentId`.

### Mandatory Implementation Rules

- Every payment success event must carry a unique and stable `paymentId` as the single identifier for that payment result.
- When consuming a payment success event, the Order Service first looks up the order by `paymentId`:
  - If the corresponding order already exists, consumption ends without creating another order.
  - If no order exists, order creation proceeds.
- `order_main.payment_id` must have a database unique constraint to prevent duplicate orders from concurrent consumption or duplicate messages.
- Idempotency is determined only by `paymentId`. User ID, product ID, amount, or payment time must not be used to judge whether two results are the same payment.
- Different `paymentId` values represent different payment results and may create new orders normally.
- When the same `paymentId` appears again, a second order must not be created.

### Unique Constraint Conflict Handling

If the first consumption is judged as failed due to a network timeout but the order was actually inserted successfully, a retry may trigger a unique constraint conflict.

The following rules apply:

- Catch the `paymentId` unique constraint conflict.
- Treat it as an idempotent success result indicating that the order already exists.
- Do not attempt a second insert.
- Do not log it as `ERROR` and do not print the exception stack trace.
- Acknowledge the message and end the consumption process.
- If the order still cannot be found after the unique constraint conflict, log it as `ERROR` and handle it as a consumption failure according to the message disposition rules below.

### Order Creation Failure Handling

A light-weight retry is allowed for transient exceptions.

Retriable exceptions include:

- Brief database connection failures.
- Brief database timeouts.
- Temporary network jitter.

Handling rules:

- On a transient exception, wait briefly and retry at most once.
- Re-run the `paymentId` idempotency check before retrying.
- If the retry succeeds, acknowledge the message normally and end consumption.
- If the retry still fails, log `ERROR` and handle the message according to the current RabbitMQ infrastructure:
  - If a dead-letter queue is configured, use `nack/reject` to route the message to the dead-letter queue for retention, without putting it back on the original queue.
  - If no dead-letter queue is configured, log `ERROR` and acknowledge the message without unlimited redelivery.
- Unrecoverable exceptions such as a missing `paymentId`, invalid field format, or invalid event data are not retried. Log `ERROR` directly and apply the same message disposition rules.
- The message must not be immediately redelivered to the original queue after failure, to avoid infinite retries and message buildup.

Voyra V One Point Zero does not include the following:

- Multiple retry rounds.
- Scheduled compensation scans.
- Automatic order rebuild.
- State repair tasks.
- Manual order backfill backend.
- Automatic dead-letter message replay.
- Dead-letter queue manual handling page.

The dead-letter queue only retains failed messages for later troubleshooting. Whether a dead-letter queue is configured depends on the existing RabbitMQ infrastructure, and no business compensation flow is developed additionally.

### Risk Consequences

- Without an idempotency check, duplicate message delivery, service restart, or consumption timeout may create duplicate orders.
- Code-only check-then-insert without a database unique constraint still allows concurrent consumption to bypass the check.
- Treating a unique constraint conflict as an ordinary failure causes false alerts, repeated errors, or improper message discarding.
- Infinite redelivery of failed messages causes queue buildup and amplifies exception logs.

### Human Decision Boundaries

- The `paymentId` generation rule and unique constraint field are confirmed by humans.
- The retriable exception scope and single-retry strategy are locked by humans.
- Whether a dead-letter queue is configured is decided by the existing infrastructure.
- AI must not add retry rounds, expand the exception scope, or develop a message replay flow on its own.

## Order Creation Event and Cart Cleanup

### Core Rule

On cart cleanup failure, no application-layer retry and no automatic compensation are performed.

### Mandatory Implementation Rules

- The order creation event must carry an explicit and precise `cartItemIds` list.
- The Cart Service may delete only the `cartItemIds` specified in the event.
- It must not re-query the current cart and dynamically determine which items belong to this order during consumption.
- The entire cart must not be cleared.
- On consumption failure, log `ERROR`, end consumption, and handle the message according to the existing RabbitMQ infrastructure: route it to the dead-letter queue for retention if one is configured; otherwise acknowledge it after logging, without unlimited redelivery.
- No application-layer retry is performed.
- No scheduled scan, residual-data repair, or manual compensation panel is built.

### Preventing New Items from Being Deleted by Mistake

The user may continue adding items between payment success and order creation completion. Because the event carries the `cartItemIds` determined at order time, items added afterward are not on that list and therefore will not be deleted by mistake.

Even in later manual handling, only the `cartItemIds` recorded in the event may be deleted; decisions must not be re-derived from the current cart contents.

### Payload Size Boundary

The Voyra V One Point Zero cart holds at most ten distinct line items, so the `cartItemIds` list length stays controlled. No message partitioning or additional payload-size truncation logic is required.

If the cart item limit expands significantly later, the payload-size limit should be reassessed at that time.

### Acceptable Outcome

Cart cleanup failure may leave purchased items temporarily in the cart even after the order is created successfully.

This does not affect order data or the payment result. It is an acceptable demo-level residual issue in Voyra V One Point Zero and can be resolved through Reset Demo Data.

### Human Decision Boundaries

- The `cartItemIds` event contract is locked by humans.
- No retry and no compensation for cart cleanup are fixed Voyra V One Point Zero policies.
- AI must not add retry or compensation logic on its own.

## Order Snapshot

### Mandatory Rules

- `order_item` stores the product snapshot captured at order time, including fields needed for order display such as product name, price, and cover image.
- Historical orders always read the snapshot; the product service is not queried in real time during order detail retrieval.
- Later price changes, delisting, or deletion of a product must not overwrite the historical order snapshot.
- Historical orders for a delisted or deleted product still return the snapshot saved at order time and must not return HTTP 500.

### Prohibited Behaviors

- Order details reading the real-time product price.
- Product data changes overwriting historical orders.
- A missing product causing the order detail API to throw a system exception.

### Human Decision Boundary

The exact fields included in the order snapshot are confirmed by humans.

## Product Status and Search

### Product Status Rules

- Voyra V One Point Zero does not filter out-of-stock products.
- Only delisted and deleted products are handled.
- A missing, delisted, or deleted product returns empty data or a not-found response.
- A missing or delisted product must not be treated as a system exception and return a server error.

### Search Keyword Rules

- After `trim`, the search keyword must be between one and fifty characters long.
- If the length is invalid, log `WARN` and reject the search.
- Voyra V One Point Zero does not filter, escape, or sanitize special characters in search keywords.
- Length validation is a business rule only and does not serve as SQL injection protection.

### SQL Injection Protection

- The persistence layer must bind search parameters with the MyBatis prepared-statement placeholder `#{}`.
- Business parameters must not be concatenated into SQL through `${}`.
- Keyword length validation must not be relied on to prevent SQL injection.

### Prohibited Behaviors

- Adding out-of-stock filtering on its own.
- Treating a missing product as a system exception.
- Using `${}` to concatenate search parameters.
- Adding custom keyword special-character sanitization logic.

## Cart Item Limit

### Mandatory Rules

- The cart allows at most ten distinct line items.
- This limit refers to the number of distinct cart line entries, not the total product quantity.
- When the limit is exceeded, the add is rejected with an inline frontend prompt.
- A modal dialog is not used.
- Old items must not be deleted automatically.

### Prohibited Behaviors

- Interpreting the limit as total product quantity.
- Automatically clearing the user's cart when the limit is exceeded.
- AI adjusting the ten-item limit on its own.

## Reset Demo Data

### Mandatory Rules

- A confirmation dialog must appear after the reset is triggered.
- If the user cancels, no data change is performed.
- After confirmation, only cart data and order data are cleared.
- The logged-in state is retained.
- Base demo data such as products, categories, scenes, outfits, and lookbooks are retained.
- The demo account itself must not be deleted.

### Frontend State Refresh

After the reset API succeeds, the frontend must:

- Refresh the frontend global state.
- Re-fetch cart data.
- Re-fetch the order list.
- Clear the stale cart count and order-list cache.

The backend data must not be cleared while stale frontend state is retained; otherwise the page still shows data that has been reset.

### Prohibited Behaviors

- Clearing data without confirmation.
- Deleting base demo assets.
- Resetting the user's logged-in session.
- Continuing to use stale frontend cache after a successful reset.

## Cross-Service Data Access

### Mandatory Rules

- One business table belongs to exactly one service.
- Cross-service SQL JOIN is forbidden.
- A service must not read another service's business tables directly.
- Cross-service data may be obtained only through public APIs or event notifications.
- The Order Service must not read internal tables of the Payment Service.
- The Cart Service must not read the Order Service's tables.

### Feign Call Failure Handling

When the Order Service calls the Product Service through Feign to obtain order data and the call times out or the service is unavailable:

- Log `ERROR`.
- Abort the current order creation flow.
- Do not return fabricated default product data.
- Do not return a default product snapshot.
- Do not introduce a fallback degradation.

Feign timeout and related configuration are managed centrally under Configuration Management and are not hard-coded in business code.

After order creation completes, order details rely on the saved order snapshot and do not call the Product Service in real time to fetch product data.

### Human Decision Boundary

Any cross-service table read, cross-service join, or fallback requirement must stop development and wait for human confirmation.

## Logs and Sensitive Information

### Log Levels

- Normal business rejections, invalid parameters, invalid search keyword length, and cart limit exceeded are logged at `WARN`.
- Database exceptions, system exceptions, and core-flow interruptions are logged at `ERROR`.
- A unique constraint conflict is handled as an idempotent success and is not logged as `ERROR`.

`WARN` denotes a business rule rejection, not a system exception. Even if a malicious user triggers invalid parameters at high frequency and increases `WARN` volume, it must not be treated as a system exception. Voyra V One Point Zero does not connect to an alerting platform; if alerting is added later, `WARN` should not directly trigger a system exception alert.

### Forbidden to Log

- Passwords, tokens, sessions, and cookies.
- The Authorization request header.
- Full payment payloads.
- Full request bodies and full event bodies.
- Large object snapshots.
- Private user information and sensitive payment channel fields.

### Allowed in Logs

- `eventType`.
- `orderId`.
- `paymentId`.
- `cartItemId`.
- `productId`.
- `sceneId`.
- `outfitId`.
- Execution result and short failure reason.
- `traceId`.

Chain troubleshooting relies on `traceId` and necessary business IDs, not on full payloads.

## Mandatory AI Stop Rules

When encountering the following scenarios, AI must stop generating code and wait for human confirmation:

- Order creation, idempotency checks, or duplicate payment events.
- Unique constraint conflict handling.
- Cart cleanup or data deletion.
- Retry, compensation, or message consumption failure handling.
- Demo data reset.
- Direct cross-service database reads or writes.
- Fallback or default-data degradation.
- New log fields or sensitive information output.
- Requirements that conflict with the rules defined in this document.

## Voyra V One Point Zero Fixed Boundaries

- Only one order can be created per `paymentId`.
- A unique constraint conflict is handled as an idempotent success.
- Order creation retries a transient exception at most once.
- If order creation still fails after the retry, the message goes to the dead-letter queue if one is configured; otherwise it is acknowledged after logging `ERROR`, without unlimited redelivery.
- Cart cleanup failure is not retried and not compensated; the message follows the existing RabbitMQ infrastructure.
- No Seata or full compensation framework is introduced.
- No compensation state table is added.
- No manual compensation page is built.
- No fabricated product data or default snapshot is returned.
- No special-character sanitization is applied to search keywords.
- No out-of-stock filtering is performed.

## Version Note

This document is the official specification for high-risk business logic in Voyra V One Point Zero. Payment and order idempotency, order creation retry, cart cleanup, order snapshot, product status, search validation, cart limit, demo data reset, cross-service access, and log handling all follow the final rules defined in this document.

No code may add retry rounds, compensation logic, cross-service table reads, fallback behavior, or an expanded log recording scope without authorization.