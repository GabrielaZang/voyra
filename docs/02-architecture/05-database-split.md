# Database Split

This document defines the ownership, domain boundaries and data access constraints for business data in Voyra V1.0. It aligns backend microservice design and table creation, and serves as the data access reference for AI-assisted development.

## Split Principles
- Data is grouped by business domain, following the rule: who owns, who maintains. A business table belongs to only one backend service. Multiple services must not read or write the same business table directly.
- Voyra V1.0 uses a single database instance for all business tables to keep the infrastructure simple for this demo project. Domain boundaries are logically isolated by table ownership and API contracts, without physically separate databases per service. Sharding, table splitting and read-write separation are not introduced.
- Data across domains can only be retrieved through exposed APIs or event notifications. Even within a single database instance, cross-domain SQL JOINs are forbidden in application code.
- Caches, message brokers and authentication context are shared infrastructure, not business data domains.

## Table Ownership Mapping

| Module ID | Module Name | Data Domain | Table Notes |
| :--- | :--- | :--- | :--- |
| **M01** | **Global Layout** | Common Domain | No dedicated business tables. Static navigation configuration belongs to shared base settings. |
| **M02** | **Product Discovery** | Product Domain | `product` stores base product records; `category` stores the category hierarchy. These tables are owned by the product domain and expose the standard product data contract. |
| **M03** | **Cart** | Cart Domain | Cart state in V1.0 is stored in Redis and is not persisted to a relational database. Cart item limits and storage implementation details are defined in the service mapping or technical design document. If persistence is required in a future release, cart tables will belong to the cart domain and be maintained exclusively by the cart service. |
| **M04** | **Checkout & Payment** | Payment Domain | `payment_record` stores the simulated payment channel, payment status and payment result. The payment service publishes a payment success event after simulated payment succeeds. |
| **M05** | **User Account** | User Domain | `user` stores the demo user account record. |
| **M06** | **Turn Outfit** | Lookbook Domain | `scene` stores platform scenes; `scene_image` stores scene images; `outfit` stores outfits under a scene; `outfit_item` links outfits to products. The domain stores outfit composition relationships and references product IDs from the product domain. |
| **M07** | **Order** | Order Domain | `order_main` stores order headers; `order_item` stores snapshot line items. Both tables are owned by the order domain, and records are inserted only after payment succeeds. |

## Shared Storage Notes
- Redis hosts temporary cart state, product caches and other ephemeral data. It is shared infrastructure and does not belong to any single business domain.
- Authentication: User identity is provided through a centralized security component and is not represented as a separate business data domain.
- Gateway, registry and message broker: No business tables.

## Cross-Domain Data Access Rules
- Any module requiring product information must call the public APIs exposed by the product domain instead of reading product tables directly.
- The order domain owns its order tables; other modules cannot query order tables directly.
- Payment records are owned by the payment domain. The order service consumes payment success events to create orders and does not read the payment domain's internal tables directly.
- The payment service publishes a payment success event after simulated payment succeeds. The order service consumes this event to create the order.
- The order service publishes an order creation event after an order is created. The cart service consumes this event and removes only the cart items included in that order. Items not included in the order remain unchanged.
- Lookbook records store outfit composition relationships and reference product IDs from the product domain.

## Event Alignment
The event chain below is referenced here only for data-boundary clarity. The authoritative event contracts are defined in M03 and M07.

- Payment Service publishes `Payment Success Event` after simulated payment succeeds.
- Order Service consumes the event and creates `order_main` and `order_item`.
- Order Service publishes `Order Creation Event` after the order is created.
- Cart Service consumes the event and removes only the cart items included in that order.

## Version Statement
This is the official database split specification for Voyra V1.0. All table creation, service data access and remote API design must follow these boundaries.