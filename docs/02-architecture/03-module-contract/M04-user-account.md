# M04 User Account

## Overview
The User Account module handles identity authentication, login, and session management. It provides the account login entry, session validation, and a demo data reset utility for demonstration purposes; it does not own complex personal profile maintenance.

## Business Scope
- Serve the login page and support authentication for the pre-seeded demo account.
- Validate authentication credentials and maintain sessions for authenticated users.
- Expose the demo data reset capability, orchestrated from the frontend.
- Support logout to invalidate the current user session.

## Non-Goals / Limitations
- V1.0 ships with a single pre-seeded demo account; multi-user registration is not supported. The data model retains the `userId` dimension to allow multi-user support in a later iteration.
- Password reset and password modification are not implemented in V1.0.
- Creation or editing of personal profiles, avatars, and shipping addresses is not supported.
- Order business logic is not owned here; order retrieval belongs to M07 Order.
- No extra business data validation is performed beyond authentication and authorization checks.

## Domain & Backend Service Mapping
- Backend ownership: User Service.
- Frontend pages within this module call the User Service for login and logout. Global authentication checks are handled by the Gateway combined with Spring Security.

### Core Entities
- User: user aggregate containing ID, account identifier, role, and `createdAt`.
- UserSession: session record containing session ID, user ID, expiry timestamp, and `createdAt`.

## External Dependencies

| Dependency | Direction | Invocation | Notes |
|---|---|---|---|
| User Service | Called by this module | HTTP API | Login and logout operations. |
| Gateway + Security | Global dependency | Filter / internal validation | Authentication, authorization and session interception. |
| M03 Cart | Called by this module (frontend orchestration) | HTTP API | Clear cart data during demo data reset. |
| M07 Order | Called by this module (frontend orchestration) | HTTP API | Clear order data during demo data reset. |

> Note: The clear-cart and clear-order endpoints belong to M03 and M07 respectively and are invoked directly by the frontend during reset orchestration; they are not exposed by the User Service.

## API Contracts
The frontend consumes these endpoints exposed by the User Service:
- Login: authenticate against the demo account and return authentication credentials.
- Logout: invalidate the current active session.

## Business Rules and Hard Constraints
- When an unauthenticated user is redirected to the login page from a protected page, the original target route is preserved and the user is returned to it after successful login; no pending action (such as add-to-cart) is automatically replayed.
- If add-to-cart or another protected action is triggered while unauthenticated, the same redirect and post-login return behaviour applies.
- All login requests undergo basic parameter validation; on authentication failure, the API returns a standard error response and the frontend displays an inline error prompt on the login page without navigation.
- Demo reset clears only this account's cart and order records; base product data remains unchanged.
- An authenticated session remains valid until expiry or explicit logout.
- Session expiry redirects the user to the login page on access to protected routes.

## Acceptance Criteria
- An unauthenticated user accessing a protected page is redirected to the login page.
- The valid pre-seeded demo account can log in successfully and establish an authenticated session.
- An authenticated user can log out, and the session becomes invalid.
- After triggering demo data reset, cart and order records for the account are cleared.
- Demo reset does not remove base product records.
- Authentication failures render an inline error prompt on the login page.
- Accessing protected content with an expired session redirects the user to log in again.

## Pending Items
- Session timeout duration is pending backend confirmation.
- Login page UI styling and error presentation are pending UI confirmation.
- Confirmation modal interaction for the demo reset action is pending product and UI confirmation.