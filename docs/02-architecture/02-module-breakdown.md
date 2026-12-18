# Module Breakdown

This document lists all business modules for Voyra V1.0. These modules are organized by business domain and do not map one-to-one to backend microservices. The module-to-service mapping is defined in `03-module-contract/00-service-mapping.md`.

## Global Business Rules

The following rules apply across the entire system:

- **Orders**
  - An order record is created only after a successful payment. Orders that are unpaid or abandoned at checkout are not persisted and will not appear in the Track Order list.
  - Order pages are read-only. No cancel, refund, confirm-receipt, or repurchase actions are provided.
  - On the empty order page, show the message "You don't have any orders yet" with a Continue shopping button that links back to the home page.

- **Login and Demo Data**
  - Login uses a fixed demo account; no personal-center page is built.
  - Account display rules: when logged out, only Sign in is shown; when logged in, Sign out and Reset demo data are shown.
  - Reset demo data clears all cart and order demo data under the demo account.
  - Login redirect: return to the page from which the login was triggered. A logged-out user who clicks the cart is redirected to the login page.

- **Payment**
  - The payment flow is simulated. Selectable payment methods (PayPal, Apple Pay) are displayed; choosing one directly simulates a successful payment, with no secondary confirmation and no integration with a real payment gateway.
  - The shipping address on the checkout page is a preset fixed address; no address creation, editing, or deletion is supported.
  - After a successful payment, the cart line items included in the completed order are removed from the cart. Items not included in the order remain unchanged.

- **AI Chat**
  - Replies are returned by matching preset questions and answers.
  - No multi-turn conversation context is maintained, and no lookbook or product context is carried over.
  - When no preset match is found, a fallback message is returned.

- **Frontend Styling**
  - Page layout and basic styling use Tailwind CSS.
  - shadcn/ui is used only for selected basic interactive components.
  - Business components, including the lookbook-style outfit display, are implemented separately.
  - Icons use `lucide-react`.
  - Specific colors, fonts, spacing tokens, and dark mode are not finalized in V1.0.

## Module List

| Module ID | Module Name | Functional Details |
| :--- | :--- | :--- |
| M01 | Global Layout | **Navigation bar:** Voyra logo, search entry, cart, account menu, and a standalone Track Order entry.<br>**Search:** clicking the search entry opens the search page; no clear-search or search-history features are provided; an empty state is shown when there are no results.<br>**Login interception:** when a logged-out user clicks the cart, they are redirected to the login page and returned to the original page after signing in.<br>**Footer:** the bottom of the page shows static links for About Us, Contact Us, FAQ, and Terms/Privacy, along with social icons and copyright information. These links land on static display pages; no form submission, newsletter signup, careers, or other interactive features are provided. |
| M02 | Product Discovery | **Primary categories:** Men and Women; clicking a category opens the category list page, which includes subcategory filters and an outfit scenario entry. Clicking a scenario opens the scenario list. The product list is returned by the backend; no personalized algorithmic recommendations are used.<br>**Recommendation list:** displayed when entering the category list page. The backend returns the items in an unordered order; this is an initial result set rather than a user-triggered refresh.<br>**Product search:** results are returned only when a keyword is entered; no results are shown with an empty input, and an empty state appears when nothing matches.<br>**Product detail:** shows basic product information, including image, name, price, and category. Spec selection and add-to-cart controls belong to M03 Cart. V1.0 does not perform stock-based sell-out filtering. Unpublished or deleted products return empty data or a 404 response.<br>**Navigation:** clicking an item inside a lookbook opens the corresponding product detail page. |
| M03 | Cart | **Basic operations:** select items, select all, adjust quantities, and delete individual items or batches.<br>**Item limit:** the cart holds a maximum of 10 distinct line items (the total number of distinct line items in the cart, not a per-item quantity limit). When the limit is reached, adding another item is rejected and an inline text notice is shown; no modal popup is used. The underlying storage verification logic is an implementation detail defined in technical design documents, not business rules.<br>**Checkout control:** the checkout button is disabled when no item is selected.<br>**Empty state:** an illustration with the message "Your cart is empty" and a Continue shopping button that returns to the home page. |
| M04 | User Account | **Login status display:** logged out shows only Sign in; logged in shows Sign out and Reset demo data.<br>**Operations:** Sign in performs the login; Sign out clears the login state. Clicking Reset demo data opens a confirmation dialog stating that cart and order data will be cleared. After confirmation, the current demo data (cart and order data) is cleared while the user remains signed in. Canceling the dialog leaves the data unchanged.<br>**Login redirect:** return to the page that initiated the login.<br>**Page limits:** no personal-center or profile-edit page is provided; order viewing goes through the Track Order entry in the navigation bar. |
| M05 | Checkout | **Product display:** the checkout page shows product information; quantities cannot be changed from the checkout page.<br>**Amount summary:** item subtotal, shipping fee, and total payable amount are displayed.<br>**Shipping address:** one fixed preset address (name, phone number, and full address) is shown; address CRUD is not supported, and the address is read-only on the checkout page.<br>**Mock payment:** submitting the order navigates to the mock payment page, where a payment-method sheet pops up with PayPal and Apple Pay. Selecting either method directly shows a payment-success state; no secondary confirmation is performed.<br>**Payment result:** after a successful payment, the order number and total paid amount are displayed, with buttons to view the order detail and return to the home page.<br>**Order creation:** an order is created only after a successful payment; abandoned checkout does not produce an order record.<br>**Cart cleanup:** after a successful payment, the cart line items included in the completed order are removed. Unrelated cart items remain unchanged. |
| M06 | Turn Outfit | **Lookbook trends:** items are laid out as lookbook cards; no masonry layout is used. The lookbook detail shows a large image, description, and related products; clicking a product opens the product detail page. An AI chat entry is placed on the lookbook page; clicking it opens the chat panel without automatically carrying over lookbook context.<br>**Scene-based outfit recommendation (Turn):** outfit scenarios are displayed. The number of outfit scenarios is determined by backend data. The current estimate is 5–7 total scenarios for the whole platform, and the final count is subject to UI layout review. Entering a scenario loads women's outfits by default, and the sidebar can toggle between Men and Women to refresh outfits for the selected gender. Each scene detail displays an estimated 5–7 scene banner images in a horizontal carousel, and the exact quantity is subject to UI design review. The outfits available for the selected scene and gender are fully returned by the backend; the frontend renders all provided outfit data, and displays an empty state if no outfits are returned. The items included in each outfit are displayed below the corresponding outfit. Clicking an item card opens the product detail. The New Outfit button randomly refreshes a new outfit set within the current scenario and gender, with a lightweight loading animation; clicking it triggers a styled transition with a UI visual effect, rather than a plain swap.<br>**AI chat:** a chat interface that matches preset questions to return the corresponding answer. Quick-prompt buttons sit above the input box; clicking one sends the question automatically. If no preset Q&A matches, the fallback message "Hmm, that's beyond my fashion knowledge for now." is returned. The actual preset Q&A content is filled in during a later content stage and is out of scope for this release; it does not block development. |
| M07 | Order | **Order list:** only paid orders are shown, sorted by creation time in descending order; the order number and order time are displayed.<br>**Order detail:** shows order number, order time, order status, shipping address, item line items, amount breakdown, and payment method.<br>**Operation limits:** everything is read-only; no order action buttons are provided. |

## Pending Items

- The exact total number of platform outfit scenarios, currently estimated at 5–7, remains to be confirmed after UI layout review.
- The exact number of banner images displayed in each single scene detail page, currently estimated at 5–7, remains to be confirmed after UI design review.
- Preset question-and-answer content for the AI chat: to be filled in a later content iteration, out of scope for the V1.0 release.