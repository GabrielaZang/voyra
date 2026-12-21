# Cache Strategy

## Purpose

This document is the authoritative cache standard for Voyra. It covers cache selection, data ownership, key naming, lifecycle, update and invalidation, database consistency, risk protection, and serialization.

Other documents reference this document for cache-related rules and do not redefine them.

This document defines:

- Overall cache design principles.
- Redis usage rules.
- Cache update, invalidation, and consistency strategies.
- Cache penetration, breakdown, and avalanche protection principles.
- Cache policies for individual business modules.

## Core Design Principles

- Cache is an auxiliary data source, not a replacement for the database. Final business data is governed by MySQL.
- Each data entity belongs to exactly one service. The owning service is responsible for cache writes, updates, deletes, and invalidation.
- Other services must not read, write, delete, or evict caches they do not own. Cross-service data access goes through the service API, and the owning service controls cache behavior.
- Data that is queried frequently, changes rarely, and tolerates short-term inconsistency may be cached.
- Strongly consistent data such as payment results, order status, and payment records must not rely on cache; it is queried directly from the database.
- Cache mirrors existing data state; it must not carry new business states or process nodes.

## Cache Selection

### Distributed Cache

Voyra V1.0 uses Redis as the only distributed business cache for:

- Data shared across sessions, devices, or multiple instances.
- Frequently queried data.
- Temporary state, rate limiting, and duplicate prevention.

### Local Cache

- Voyra V1.0 does not use in-process local business caches such as Caffeine or Guava Cache.
- Null result caches also use Redis; no local null-cache exception is allowed.
- If a future performance issue requires local caching, it must be evaluated separately and this document updated; business code must not enable local caching independently.
- Multi-level caching patterns that combine Caffeine with Redis, commonly seen in external tutorials, do not apply to V1.0 unless this document is explicitly revised.

## Cache Key Naming

The unified key format is:

`voyra:{env}:{module}:{biz-type}:{unique-key}`

- `voyra`: global project prefix.
- `env`: environment identifier, such as `dev`, `test`, or `prod`.
- `module`: business module identifier, such as `cart`, `product`, or `order`.
- `biz-type`: business category, such as `info`, `list` (reserved), `temp`, `lock`, or `rate`.
- `unique-key`: business unique identifier, such as a user ID, product ID, or defined composite key.

Constraints:

- Complete keys or key segments must not be hardcoded in business code; they are defined through module constants.
- The same module and data category must share a consistent prefix.
- The environment identifier comes from centralized configuration and must not be hardcoded in business code.
- Different environments should use dedicated Redis instances. When an instance is shared, isolation must be enforced through the environment prefix.
- Traceable cache keys must be documented in the corresponding module contract.
- Incompatible cache structure changes should be isolated with a version identifier, such as `voyra:v2:...`.

## Lifecycle and TTL

- Every business cache key must have a TTL; permanent caching is prohibited.
- TTL is the final fallback for cache invalidation. If a cache update or delete fails, data does not remain indefinitely.
- Base static reference data uses an hourly TTL.
- Frequently changing business data uses a minute-level TTL.
- Temporary state, locks, and rate-limiting data use a second-level or short minute-level TTL.
- Null result caches use a shorter TTL, clearly shorter than normal data caches.
- Redis instance-level memory eviction must not be relied on as a business data invalidation mechanism.
- `maxmemory-policy` belongs to deployment and operations configuration and is not controlled by business code.

## Update and Invalidation

Regular business data follows:

**Update the database first, then delete the cache.**

- When adding, modifying, or deleting data, the database operation must succeed first.
- After the database operation succeeds, delete the corresponding cache instead of writing the updated value back into cache from business code.
- Subsequent queries repopulate the cache from the database on a cache miss.
- Deleting the cache before updating the database is prohibited.
- Multiple services must not modify the same cache key.
- Whether MQ-based asynchronous invalidation is used in high-traffic scenarios must be decided against the actual consistency requirements; compensation tasks must not be added in code on their own.
- Patterns that use `@CachePut` or similar mechanisms to write updated values back to cache, commonly seen in external tutorials, do not apply to V1.0 unless this document is explicitly revised.

## Cache-Database Consistency

- Ordinary cacheable data in Voyra V1.0 follows an eventual consistency model.
- Brief inconsistency between a cache deletion and the database becoming visible to queries is within the accepted design range.
- Strongly consistent scenarios such as payment results and order status do not rely on cache; they query the database directly.
- Retries, alerts, and compensation boundaries for failed cache deletion follow `08-high-risk-logic.md`.
- Consistency issues must not be masked by extending TTL or repeatedly refreshing cache.

## Risk Protection

### Cache Penetration

- A null result may be cached in Redis with a short TTL.
- Invalid parameters and invalid IDs must be intercepted before the cache lookup.
- Null result caches must use a distinct business category from normal data caches.

### Cache Breakdown

- When a hot key expires, a per-key mutex may be used to rebuild the cache and prevent concurrent database hits.
- The mutex must have a timeout. If lock acquisition fails, the request should wait briefly or query the database directly; infinite queuing is prohibited.
- Keys that are expensive to rebuild and accessed very frequently may be evaluated for logical expiration and background asynchronous rebuild.
- TTL random offsets only reduce the chance of multiple keys expiring together; they do not solve a single hot-key breakdown.
- Whether logical expiration is used in V1.0 depends on actual access patterns; it is not committed to in advance.

### Cache Avalanche

- Keys generated in the same batch should add random offsets to the base TTL.
- Large numbers of keys must not share the exact same expiration time.
- Degradation and response behavior when the cache service is unavailable must be decided per interface scenario; default data fallbacks must not be added on their own.

## Serialization and Version Compatibility

- Redis cache values use Jackson serialization consistently.
- Time format, null-value policy, and enum serialization must be unified.
- Modules must not define incompatible serialization approaches independently.
- New fields should provide defaults so old caches can still be deserialized.
- When changing field names, field types, enum values, or removing fields, old cache compatibility must be assessed.
- Incompatible changes should be isolated with a key version number, or the relevant old keys must be explicitly cleared.
- Incompatible cache structure changes require manual confirmation.

## Module Cache Policies

### M03 Cart

V1.0 stores the authoritative cart in MySQL. Redis caches the cart read model; it does not own cart state or participate in cart settlement.

- **Cached data**: the signed-in user's cart items, including product ID, snapshot name, snapshot cover image, snapshot unit price, quantity, and calculated line subtotal.
- **Not cached**: the raw MySQL entity as the source of truth, stock state, settlement results, and payment state.
- **Key**: `voyra:{env}:cart:info:{userId}`.
- **TTL**: minute-level, with a random offset on initial write or rebuild.
- **Read path**: read Redis first; on a miss, query MySQL and rebuild the cache.
- **Add, quantity change, or item removal**: update MySQL first, then delete `voyra:{env}:cart:info:{userId}`. The next cart read rebuilds it from MySQL.
- **Item limit**: the 10-item limit is enforced against MySQL state; the cache does not make the limit authoritative.
- **Invalid item handling**: when a product is removed or delisted and its cart item is permanently hard-deleted in MySQL, delete the affected cart cache key after the database operation succeeds.
- **Product snapshot**: the cart stores the product name, cover image, and unit price captured when the item was added. Product master-data changes do not rewrite existing cart snapshots. V1.0 does not display price or image change notices.
- **Multiple devices**: all devices signed in to the demo account share the same `userId` cart key. A cart mutation on any device deletes that shared key; other devices rebuild it on their next read. No per-device cart cache is maintained.
- **Cross-device concurrency**: V1.0 does not promise strong cross-device cart concurrency. MySQL remains authoritative, and brief stale cache reads are accepted eventual-consistency behavior.
- **Cache deletion failure**: follow `08-high-risk-logic.md` for retry and alerting. Do not extend the TTL to hide the inconsistency, and do not compensate by writing business data back from cache.
- **Empty cart**: an empty cart is a valid business state, not a missing-entity lookup. It therefore does not fall under the null-result cache rule. An empty MySQL cart returns no items and may be rebuilt as an empty read model with the normal cart TTL. V1.0 does not use a separate null-result cache for the cart.
- **Demo reset**: after `Reset Demo data` clears the demo cart data in MySQL, delete the affected cart cache key.

### Products, Pictorials, and Outfits

To be decided later based on actual access patterns:

- Whether cache is used.
- Cached objects.
- Key and TTL.
- Update and invalidation approach.

No cache policy is assumed before a clear scenario exists.

## Document References

- `03-development-standards/01-ai-coding-guidelines.md`: keeps only the approval boundary for cache scheme changes and references this document.
- `03-development-standards/02-engineering-baseline.md`: keeps only pre-submission checks and references this document.
- `08-high-risk-logic.md`: references this document for cache consistency, deletion failure, retry, and alerting.
- `09-coding-rules.md`: references this document for cache keys, serialization, cache behavior rules, and coding rules.
- Module Contract: describes the cache behavior required by the corresponding module and references this document.

## Version Note

- V1.0: defines general cache rules and the M03 cart read-model policy. Product, pictorial, and outfit cache policies are added only when their actual access patterns are confirmed.