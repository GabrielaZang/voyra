# SQL Draft

This document contains draft `CREATE TABLE` statements for Voyra V1.0.

These statements are for review only. Do not execute them without checking against the current environment and `01-data-design.md`.

## Conventions

- Single MySQL database for V1.0.
- InnoDB and `utf8mb4`.
- No physical foreign key constraints.
- `created_at` uses `DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP`.
- `updated_at` uses `DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP`.
- Status columns use `VARCHAR(32)`.
- Monetary columns use `DECIMAL(10,2)`.
- No seed data, stored procedures, triggers, or database migration scripts are included.

## Account Domain

```sql
CREATE TABLE demo_account (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    display_name VARCHAR(128) NOT NULL,
    login_identifier VARCHAR(64) NOT NULL,
    status VARCHAR(32) NOT NULL DEFAULT 'active',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_demo_account_login_identifier (login_identifier)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

```

## Product Domain

```sql
CREATE TABLE category (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    name VARCHAR(128) NOT NULL,
    sort_order INT NOT NULL DEFAULT 0,
    status VARCHAR(32) NOT NULL DEFAULT 'published',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_category_sort_order (sort_order)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE product (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    category_id BIGINT UNSIGNED NOT NULL,
    name VARCHAR(255) NOT NULL,
    cover_image VARCHAR(512) NOT NULL,
    price DECIMAL(10,2) NOT NULL,
    description TEXT,
    sort_order INT NOT NULL DEFAULT 0,
    status VARCHAR(32) NOT NULL DEFAULT 'published',
    is_deleted TINYINT(1) NOT NULL DEFAULT 0,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_product_category_id (category_id),
    KEY idx_product_status_is_deleted (status, is_deleted),
    KEY idx_product_sort_order (sort_order)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

```

## Turn Outfit Content Domain

```sql
CREATE TABLE scene (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    name VARCHAR(128) NOT NULL,
    cover_image VARCHAR(512) NOT NULL,
    sort_order INT NOT NULL DEFAULT 0,
    status VARCHAR(32) NOT NULL DEFAULT 'published',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_scene_sort_order (sort_order)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE lookbook (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    title VARCHAR(128) NOT NULL,
    cover_image VARCHAR(512) NOT NULL,
    display_order INT NOT NULL DEFAULT 0,
    status VARCHAR(32) NOT NULL DEFAULT 'published',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_lookbook_display_order (display_order)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE preset_outfit (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    scene_id BIGINT UNSIGNED NOT NULL,
    title VARCHAR(128) NOT NULL,
    cover_image VARCHAR(512) NOT NULL,
    sort_order INT NOT NULL DEFAULT 0,
    status VARCHAR(32) NOT NULL DEFAULT 'published',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_preset_outfit_scene_status (scene_id, status),
    KEY idx_preset_outfit_sort_order (sort_order)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE lookbook_outfit (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    lookbook_id BIGINT UNSIGNED NOT NULL,
    preset_outfit_id BIGINT UNSIGNED NOT NULL,
    sort_order INT NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    UNIQUE KEY uk_lookbook_outfit_lookbook_preset_outfit (lookbook_id, preset_outfit_id),
    KEY idx_lookbook_outfit_lookbook_id (lookbook_id),
    KEY idx_lookbook_outfit_preset_outfit_id (preset_outfit_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE outfit_product (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    preset_outfit_id BIGINT UNSIGNED NOT NULL,
    product_id BIGINT UNSIGNED NOT NULL,
    sort_order INT NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    UNIQUE KEY uk_outfit_product_preset_outfit_product (preset_outfit_id, product_id),
    KEY idx_outfit_product_preset_outfit_id (preset_outfit_id),
    KEY idx_outfit_product_product_id (product_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE preset_qa (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    scene_id BIGINT UNSIGNED NOT NULL,
    question VARCHAR(255) NOT NULL,
    answer TEXT NOT NULL,
    sort_order INT NOT NULL DEFAULT 0,
    status VARCHAR(32) NOT NULL DEFAULT 'published',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_preset_qa_scene_status (scene_id, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

```

## Transaction Domain

```sql
CREATE TABLE cart_item (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    demo_account_id BIGINT UNSIGNED NOT NULL,
    product_id BIGINT UNSIGNED NOT NULL,
    quantity INT UNSIGNED NOT NULL DEFAULT 1,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_cart_item_demo_account_product (demo_account_id, product_id),
    KEY idx_cart_item_demo_account_id (demo_account_id),
    KEY idx_cart_item_product_id (product_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE mock_payment_result (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    demo_account_id BIGINT UNSIGNED NOT NULL,
    idempotency_key VARCHAR(128) NOT NULL,
    status VARCHAR(32) NOT NULL DEFAULT 'success',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_mock_payment_result_idempotency_key (idempotency_key),
    KEY idx_mock_payment_result_demo_account_id (demo_account_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE orders (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    demo_account_id BIGINT UNSIGNED NOT NULL,
    mock_payment_result_id BIGINT UNSIGNED NOT NULL,
    status VARCHAR(32) NOT NULL DEFAULT 'paid',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_orders_mock_payment_result_id (mock_payment_result_id),
    KEY idx_orders_demo_account_id (demo_account_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE order_item (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    order_id BIGINT UNSIGNED NOT NULL,
    product_id BIGINT UNSIGNED NOT NULL,
    product_name VARCHAR(255) NOT NULL,
    cover_image VARCHAR(512) NOT NULL,
    price DECIMAL(10,2) NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_order_item_order_id (order_id),
    KEY idx_order_item_product_id (product_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

```

## Notes

- These statements do not create the database itself.
- They do not include physical foreign key constraints.
- They do not include initial demo content.
- Any execution should happen only after manual review in the target environment.