### M03 Cart

#### Overview
The Cart module manages the shopping cart of an authenticated user. It provides cart list display, item addition, per-item quantity adjustment, item removal, selection state, and amount subtotal, while validating the validity of products in the cart on the backend.

#### Business Scope
- Load the shopping cart list for the current authenticated user.
- Add a product to the cart.
- Adjust the quantity of an existing cart item.
- Remove one or more specified cart items.
- Select or deselect cart items. Select all applies to all currently loaded valid cart items.
- Calculate the subtotal of currently selected items.
- Provide an entry to the checkout page and carry the selected valid cart item IDs.

#### Non-Goals / Limitations
- Does not handle order placement, inventory deduction, or payment logic; these belong to M05 Checkout and M07 Order.
- Guest carts are not supported in V1.0.
- Coupon, discount, and promotion calculations are not implemented in V1.0.
- Product detail display is not owned here; M02 Product Discovery provides basic product information.
- Variant / SKU selection is not implemented in V1.0, and the product model has no variant / SKU dimension. Multi-variant support is deferred to a later iteration.
- No price snapshot is taken at add-to-cart time, and no price-change notification is provided in V1.0.

#### Domain & Backend Service Mapping
- Backend ownership: Cart Service.
- Frontend pages within this module call the Cart Service for cart operations; product validity is checked internally by the Cart Service via the Product Service.

##### Core Entities
- **Cart**: cart aggregate containing ID, user ID, item list, and createdAt.
- **CartItem**: cart line item containing ID, owning cart ID, product ID, per-item quantity, selection state, and createdAt.

#### External Dependencies

| Dependency | Direction | Invocation | Notes |
|---|---|---|---|
| Cart Service | Called by this module | HTTP API | Cart item CRUD and amount subtotal. |
| Product Service | Called internally by the Cart Service | HTTP API | Validate that the product exists and is published. |
| M01 Global Layout | Navigated into via global entry | Frontend route | Navigation bar cart icon routes to the cart page. |
| M05 Checkout | Navigated to by this module | Frontend route | Routes to the checkout page after products are selected. |

#### API Contracts
The frontend consumes these endpoints exposed by the Cart Service:
- Get the current user's cart list.
- Add a product to the cart.
- Update the per-item quantity of a specified item.
- Remove specified items (batch deletion supported).
- Update the selection state of an item.

#### Business Rules and Hard Constraints
- Only authenticated users may access the cart. An unauthenticated user visiting the cart page is redirected to the login page.
- If add-to-cart is triggered while unauthenticated, the user is redirected to the login page. After login, the user returns to the page that initiated the login action. The add-to-cart request is not automatically retried, and the user repeats the action.
- On add-to-cart, the backend validates that the product exists and is published. Invalid products are rejected.
- When loading the cart list, the backend validates each item against the Product Service. Items whose products have been unpublished or deleted are permanently removed from the cart and are not returned to the frontend. Republishing a product does not restore its previously removed cart items.
- Two quantity limits are kept strictly separate:
  - **Cart line-item count** (the total number of distinct product entries in the cart): capped at 10. Once the limit is reached, adding a new product is rejected with an inline text prompt; no modal popup is used.
  - **Per-item quantity** (the quantity of a single product within one line item): between 1 and 20. The quantity cannot be set to 0; removing a product requires calling the item-removal endpoint.
- Repeatedly adding the same product accumulates its quantity. If the accumulated quantity exceeds the per-item cap of 20, the current addition is rejected with an inline text prompt, without automatic clamping.
- When an add-to-cart request fails because a limit is exceeded, the user remains on the current product page. The inline prompt is displayed near the add-to-cart control. The page does not navigate to the cart page, and no modal popup is used.
- Select all is a frontend operation that applies to all currently loaded valid cart items.
- After a successful payment, only the cart items included in the paid order are removed. Cart items that were not included in the order remain unchanged.
- M03 owns the cart data and item-removal operation. M05 triggers this cleanup after payment success; M03 does not handle payment or order creation logic.
- No price snapshot is taken at add-to-cart time. The cart list and subtotal use the products' current selling prices at query time.
- The checkout button is disabled when no valid item is selected.
- Checkout navigation carries only the CartItem ID list of selected valid items. M05 fetches the latest data by ID and does not receive a product snapshot through the route.
- The cart may be empty. The empty state shows an illustration, `Your cart is empty`, and a Continue shopping button that returns to the home page. No recommended products are shown.
- Show a loading placeholder while the cart list is being fetched.
- On API failures such as network errors or 5xx responses, display an error message with a retry button. Blank or broken pages are prohibited.
- Cart page layout and basic styling use Tailwind CSS. shadcn/ui components may be used for basic interactive controls; cart-specific layout and selection behavior are implemented by this module. Icons use `lucide-react`.

#### Acceptance Criteria
- An authenticated user can load the cart list and see valid items with correct names, prices, and images.
- An authenticated user can add a published product to the cart, and the item appears in the list with quantity 1 (or accumulated if existing).
- An unauthenticated user attempting to view the cart or add an item is redirected to login.
- Adding a product that does not exist or is unpublished fails with an error and does not modify the cart.
- Increasing quantity beyond 20 is rejected with an inline error.
- Adding an 11th distinct product is rejected with an inline error.
- Removing an item immediately removes it from the list and updates the subtotal.
- Selecting/deselecting items updates the subtotal calculation in real time.
- The Checkout button is disabled when 0 items are selected and enabled when 1 or more are selected.
- Clicking Checkout navigates to M05 with the correct CartItem IDs.
- Empty cart state displays the correct illustration and "Continue shopping" link.