# M01 Global Layout

## Overview

The Global Layout module provides the persistent page shell across the application: the top navigation bar and the footer. It handles global entry navigation, login-state display, and static link entries, without owning concrete business logic.

## Business Scope

### Navigation Bar

- Displays the Voyra brand logo.
- Search box: focusing the search box only activates the input field and does not navigate away. After entering a keyword, clicking the search button navigates to the search results page with the keyword.
- Empty-input interception and its inline prompt are handled at the navigation-bar level. M02 does not need to handle empty-keyword prompts or return search results for empty keywords.
- Keywords longer than 50 characters are intercepted at the navigation-bar level with an inline prompt, and the user is not navigated to the search results page. Length validation for search requests belongs to M02.
- Provides the cart entry.
- Account area:
  - When logged out, shows Sign in, which navigates to the login page.
  - When logged in, shows Sign out and Reset demo data. Clicking Reset demo data triggers the M04 confirmation dialog before clearing data.
- Provides a standalone Track Order entry. Track Order requires login, and logged-out users cannot access the order list.

### Global Footer

- Displays static links for About Us, Contact Us, FAQ, Terms / Privacy, along with social icons and copyright information.
- Contact Us is clickable and opens a standalone static page showing the personal email address; no contact form submission is provided.
- For the remaining links: if ready static copy exists, the link lands on the corresponding static page; if content is not ready yet, the outer link is rendered as a non-clickable placeholder.
- All footer content is purely static and is not connected to any backend.

### Frontend Styling

- The navigation bar and footer use Tailwind CSS for layout and basic styling.
- shadcn/ui may be used for selected basic interactive components.
- Business-specific layout and components are implemented separately.
- Icons use `lucide-react`.
- Specific colors, fonts, spacing tokens, and dark mode are not finalized in V1.0 and must not be hardcoded here.

## Non-Goals / Limitations

- Does not implement search querying, backend keyword validation, or result rendering; these belong to M02 Product Discovery.
- Does not implement cart business logic; owned by M03 Cart.
- Does not implement login, logout, or demo-data reset logic; owned by M04 User Account. This module only renders the corresponding entries and triggers the M04 confirmation flow.
- Does not implement order querying; owned by M07 Order. This module only provides the Track Order navigation entry and its login interception.
- The footer does not provide any interactive features such as form submission, newsletter signup, or careers.
- Does not implement gateway business logic; the gateway only handles routing and authentication.

## Domain & Backend Service Mapping

- Backend ownership: frontend + API Gateway; no dedicated backend business service (see row M01 in `00-service-mapping.md`).
- The navigation bar and footer are rendered on the frontend; the gateway layer handles route forwarding and global authentication without carrying business rules.

### Core Entities

- No persistent entity belongs to this module in V1.0. The login state rendered in the navigation bar originates from the M04 User & Auth Service; this module reads it and does not persist it.

## External Dependencies

| Dependency | Direction | Invocation | Notes |
| --- | --- | --- | --- |
| M04 User Account (User & Auth Service) | Read by this module | Synchronous session / login-state read | Determines account area rendering (Sign in vs Sign out / Reset demo data). Reset demo data opens the M04 confirmation dialog. |
| M02 Product Discovery | Navigated to by this module | Frontend route navigation | Search entry leads to the search results page. M02 owns search request validation. |
| M03 Cart | Navigated to by this module | Frontend route navigation | Cart entry; logged-out users are redirected to the login page first. |
| M07 Order | Navigated to by this module | Frontend route navigation | Track Order entry leads to the order list; logged-out users are redirected to the M04 login page first. |
| M05 Checkout | No active dependency | - | The checkout flow is not triggered from this module. |

## API Contracts

- This module does not define an independent backend business API.
- Frontend route entries (navigation targets):
  - Search entry → search results page (M02)
  - Cart → cart page (M03; logged-out users go through the M04 login page first)
  - Track Order → order list page (M07; logged-out users go through the M04 login page first)
  - Sign in → login page (M04)
- The login-state read API is provided by M04; this module only consumes it and does not redefine it here.
- Search keyword validation for backend requests belongs to M02 and is not defined in this module.

## Business Rules and Hard Constraints

- Focusing the search box only activates the input field; it does not navigate automatically.
- On clicking the search button:
  - If the trimmed keyword is non-empty and at most 50 characters: navigate to the search results page.
  - If the trimmed keyword is empty or whitespace-only: intercept at the navigation-bar level, show an inline prompt to enter a keyword, and do not navigate. M02 does not handle this prompt.
  - If the trimmed keyword exceeds 50 characters: intercept at the navigation-bar level, show an inline prompt that the maximum input length is exceeded, and do not navigate. M02 owns the corresponding backend length validation.
- When logged out, the account area shows only Sign in.
- When logged in, the account area shows Sign out and Reset demo data.
- Clicking Reset demo data opens the M04 confirmation dialog before any data is cleared. The confirmation copy, cancel behavior, and actual reset logic belong to M04.
- When a logged-out user clicks the Cart entry or the Track Order entry: redirect to the login page, and after successful login return to the page that initiated the login.
- Track Order is inaccessible to logged-out users.
- Clicking Sign in in the navigation bar from any page: redirect to the login page, and after successful login return to the page that initiated the login.
- The search entry does not provide a clear button or search history; the empty state for no results is handled by M02.
- Footer links without ready static content are rendered as non-clickable placeholders and must not lead to blank pages or errors.
- The navigation bar and footer are persistent on every page; their layout and basic styling use Tailwind CSS and remain consistent across the site. Icons are rendered through `lucide-react`.

## Acceptance Criteria

- Every page shows the navigation bar at the top and the footer at the bottom, with all entries present.
- The account area renders correctly under both logged-out and logged-in states, matching the rules above.
- Entering valid text (1–50 characters after trimming) and clicking search navigates to the search results page.
- With an empty or whitespace-only search box, clicking search shows an inline prompt and does not navigate; M02 is not required to show an empty-keyword prompt.
- Entering text over 50 characters and clicking search shows a length-exceeded prompt and does not navigate.
- When logged out, clicking Cart or Track Order redirects to login and returns to the page that initiated the login after login.
- A logged-out user cannot access Track Order.
- Clicking Sign in from any page returns to the page that initiated the login after login.
- Clicking Reset demo data opens the M04 confirmation dialog before any data is cleared.
- The search, cart, and Track Order entries navigate to the correct pages.
- Footer links behave per the static display rules; links without content remain non-clickable placeholders.
- The navigation bar and footer use Tailwind CSS for layout and basic styling, with icons rendered through `lucide-react`.
- This module contains no search, cart, account, or order business processing logic.

## Pending Items

- The copy and landing pages for each footer static link are to be filled in during the content stage.
- The specific email address shown on Contact Us is pending confirmation.
- The exact inline prompt copy for empty and over-length search input is to be finalized during the UI content stage.