# Data Design

This document defines the data model, table responsibilities, field boundaries, constraints, and indexing directions for Voyra V1.0.

This document records data design decisions only. DDL statements are maintained separately in `02-sql-draft.md`.

## Scope

- Covers the demo account, product categories, products, M06 Turn Outfit content, cart items, mock payment results, and orders.
- V1.0 uses a single database on a single instance. No database sharding is introduced.
- No SKUs, inventory, product variants, refunds, order cancellation, or real payment transaction models are included.

## Global Conventions

- Every table uses a meaningless surrogate primary key named `id` with the type `BIGINT UNSIGNED` and auto-increment.
- Pure association tables also have their own `id` column. Composite primary keys are not used.
- Table and column names use `snake_case`.
- Business tables use singular names by default. The order table is named `orders` to avoid the SQL reserved word.
- Core business tables include both `created_at` and `updated_at`.
- Pure association tables only include the required `sort_order` column and do not force timestamp fields.
- `mock_payment_result`, `orders`, and `order_item` are immutable after creation and only include `created_at`.
- Monetary values use `DECIMAL(10,2)`. `FLOAT` and `DOUBLE` are prohibited.
- Status fields use semantic string values, such as `published`, `offline`, `success`, and `paid`, instead of numeric codes.
- `is_deleted` is used only on `product` to represent logical deletion.
- All tables use InnoDB and the `utf8mb4` character set.
- No physical foreign key constraints are created. Relationships are enforced by application logic, and columns used for relationships have regular indexes.
- Business uniqueness is enforced through unique constraints rather than application checks alone.

## Account Domain

### demo_account

The account used for demo login. A general-purpose `user` table is not introduced.

- `id`: Primary key.
- `display_name`: Display name of the demo account.
- `login_identifier`: Demo login identifier, with a unique constraint.
- `status`: Account status. V1.0 uses a fixed value of `active`; the field is retained for future control.
- `created_at`: Creation timestamp.
- `updated_at`: Last update timestamp.

This table does not include passwords, email addresses, phone numbers, roles, avatars, or full registration information. Tokens and sessions are not stored in business tables; they are handled by the security layer and Redis.

## Product Domain

### category

V1.0 uses a flat category structure with no parent-child hierarchy.

- `id`: Primary key.
- `name`: Category name. No unique constraint is applied.
- `sort_order`: Display order on the category page, with a regular index.
- `status`: `published` or `offline`.
- `created_at`: Creation timestamp.
- `updated_at`: Last update timestamp.

No `parent_id` column is included, and recursive category queries are not supported.

### product

The only product form in V1.0. No Variant or SKU model is introduced.

- `id`: Primary key.
- `category_id`: Associated category, with a regular index.
- `name`: Product name.
- `cover_image`: Single cover image.
- `price`: Current selling price, using `DECIMAL(10,2)`.
- `description`: Product description. The column is nullable; the frontend displays it when content exists and hides it otherwise.
- `sort_order`: Display order in product lists.
- `status`: `published` or `offline`, representing publication and offline state only.
- `is_deleted`: Logical deletion flag.
- `created_at`: Creation timestamp.
- `updated_at`: Last update timestamp.

Index directions:

- A regular index is created on `category_id`.
- A composite regular index is created on `(status, is_deleted)` for effective-product filtering.
- A regular index is created on `sort_order` for product list sorting.
- Product lists are sorted by `sort_order ASC`, with `created_at DESC` as the tiebreaker.

`status` and `is_deleted` have separate responsibilities and are not merged. Products are logically deleted instead of physically removed.

## Turn Outfit Content Domain

### scene

A scene is the top-level content dimension in M06.

- `id`: Primary key.
- `name`: Scene name.
- `cover_image`: Scene cover image.
- `sort_order`: Display order, with a regular index.
- `status`: `published` or `offline`.
- `created_at`: Creation timestamp.
- `updated_at`: Last update timestamp.

Scene does not include a `gender` field. Men's and women's switching is an independent filter dimension and is not bound to scene content. Scene does not include a subtitle.

### lookbook

A lookbook is an editorial collection that aggregates preset outfits.

- `id`: Primary key.
- `title`: Lookbook title.
- `cover_image`: Lookbook cover image.
- `display_order`: Display order, with a regular index.
- `status`: `published` or `offline`.
- `created_at`: Creation timestamp.
- `updated_at`: Last update timestamp.

Lookbook does not include a subtitle.

### preset_outfit

A preset outfit maintained by the backend. No personalized recommendation is implemented.

- `id`: Primary key.
- `scene_id`: Associated scene, representing the one-to-many relationship from Scene to Preset Outfit.
- `title`: Outfit title.
- `cover_image`: Dedicated outfit cover image, providing a stable visual for editorial-style presentation.
- `sort_order`: Display order within the scene.
- `status`: `published` or `offline`.
- `created_at`: Creation timestamp.
- `updated_at`: Last update timestamp.

Index directions:

- A composite regular index is created on `(scene_id, status)`.
- A regular index is created on `sort_order`.

### lookbook_outfit

An association table for the many-to-many relationship between Lookbook and Preset Outfit.

- `id`: Primary key.
- `lookbook_id`: Associated lookbook, with a regular index.
- `preset_outfit_id`: Associated preset outfit, with a regular index.
- `sort_order`: Display order of the outfit within the lookbook.

A unique constraint is created on `(lookbook_id, preset_outfit_id)` to prevent the same outfit from being attached to the same lookbook more than once.

### outfit_product

An association table for the many-to-many relationship between Preset Outfit and Product.

- `id`: Primary key.
- `preset_outfit_id`: Associated preset outfit, with a regular index.
- `product_id`: Associated product, with a regular index.
- `sort_order`: Display order of the product within the outfit.

A unique constraint is created on `(preset_outfit_id, product_id)`. This table does not duplicate product names, cover images, or prices. Display data is read from the current valid Product record.

### preset_qa

Fixed preset Q&A content belonging to a Scene.

- `id`: Primary key.
- `scene_id`: Associated scene.
- `question`: Preset question.
- `answer`: Preset answer, stored as text.
- `sort_order`: Display order of the Q&A item.
- `status`: `published` or `offline`.
- `created_at`: Creation timestamp.
- `updated_at`: Last update timestamp.

Index directions:

- A composite regular index is created on `(scene_id, status)`.

User questions, conversations, raw AI responses, and chat history are not recorded.

## Transaction Domain

### cart_item

A cart item belonging to the demo account.

- `id`: Primary key.
- `demo_account_id`: Owning demo account, with a regular index.
- `product_id`: Associated product, with a regular index.
- `quantity`: Product quantity. The application ensures it is greater than or equal to 1; the database does not enforce an upper limit.
- `created_at`: Creation timestamp.
- `updated_at`: Last update timestamp.

A unique constraint is created on `(demo_account_id, product_id)`. When the same product is added repeatedly, the existing item quantity is updated instead of creating a second row.

The cart limit is 10 distinct Product entries, not the total number of units. This limit is validated by the application. Product names, cover images, and price snapshots are not stored in this table.

When a Product is taken offline or logically deleted, the corresponding `cart_item` is permanently hard-deleted. Invalid grayed-out entries are not retained.

### mock_payment_result

A successful mock payment receipt that also controls order creation idempotency.

- `id`: Primary key.
- `demo_account_id`: Owning demo account, with a regular index.
- `idempotency_key`: Idempotency key, with a unique constraint.
- `status`: Payment result status. V1.0 uses a fixed value of `success`.
- `created_at`: Creation timestamp.

Only successful mock payment results are recorded. Failed attempts are not persisted. This table does not include payment channels, third-party transaction IDs, callback payloads, refunds, or reconciliation fields.

### orders

The order main table. An order is created only after a mock payment succeeds.

- `id`: Primary key.
- `demo_account_id`: Owning demo account, with a regular index.
- `mock_payment_result_id`: Associated mock payment result, with a unique constraint.
- `status`: V1.0 uses a fixed value of `paid`.
- `created_at`: Creation timestamp.

An order is immutable after creation and does not include `updated_at`. One payment result can create at most one order. No pending, canceled, refunded, or confirmed-receipt states are introduced.

### order_item

An order line item that stores a snapshot taken at order creation time.

- `id`: Primary key.
- `order_id`: Associated order, with a regular index.
- `product_id`: Associated product, with a regular index.
- `product_name`: Product name at the time of order creation.
- `cover_image`: Product cover image at the time of order creation.
- `price`: Transaction unit price at the time of order creation, using `DECIMAL(10,2)`.
- `created_at`: Creation timestamp.

Later product renames, price changes, offline actions, or deletions do not update historical order items.

## Key Business Rules

- `cart_item`, `orders`, and `order_item` belong to `demo_account` and are not split by Session or device.
- Signing in from another device still reads data under the same demo account.
- No standalone checkout table is created. During checkout, the current demo account's cart and the current valid Product data are read in real time.
- If any product is offline or logically deleted during checkout, the process stops and prompts the user to remove it. Items are not removed automatically.
- An order is created only after a mock payment succeeds.
- `mock_payment_result.idempotency_key` and `orders.mock_payment_result_id` together prevent duplicate order creation for the same payment result.
- Only `product` uses logical deletion.
- `category`, `scene`, `lookbook`, `preset_outfit`, and `preset_qa` are controlled only through publication status.
- `cart_item`, `mock_payment_result`, `orders`, and `order_item` do not use logical deletion.

## Reset Demo Data

Tables included in the reset scope:

- `cart_item`
- `mock_payment_result`
- `orders`
- `order_item`

Tables excluded from the reset scope:

- `demo_account`
- `category`
- `product`
- `scene`
- `lookbook`
- `preset_outfit`
- `lookbook_outfit`
- `outfit_product`
- `preset_qa`

## Non-Goals

- A general-purpose user system.
- A parent-child category structure.
- SKUs, Variants, specifications, and inventory.
- Real payment, refund, and reconciliation flows.
- A complete order state machine.
- AI chat history and user behavior tracking.
- DDL in this document.