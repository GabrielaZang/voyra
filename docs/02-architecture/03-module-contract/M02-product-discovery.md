# M02 Product Discovery

## Overview
The Product Discovery module covers product-facing pages including the home page product showcase, category listing page, search result page and product detail page. It retrieves product data based on category filters or validated search terms, renders product cards and handles empty-result scenarios.

## Business Scope
- Load and display a list of recommended product cards on the home page.
- Category listing page: load products under the selected primary category when a primary category is clicked. The backend returns the initial category product set in an unordered sequence. Only primary category navigation is supported in V1.0; pop-up filters are out of scope.
- Search result page: accept valid search terms passed from M01 and return matching products for display.
- Product card: render product image, name and price. Clicking a card navigates to the product detail page.
- Product detail page: display only base product information, including product image, name, price and associated category. Add-to-cart interactions are owned by M03 Cart.
- Empty state handling: show a consistent "no results" prompt when a valid category or keyword query returns no matches.
- Pagination: implement basic paginated product loading in V1.0.
- Fetch the primary category list from the Product Service to power category navigation.

## Non-Goals / Limitations
- Search input handling in the navigation bar, including blank-value blocking and over-length prompts, is owned by M01. Backend validation rules are defined in Business Rules.
- Does not implement inventory deduction, order placement or payment workflows (owned by M05 Checkout / M07 Order).
- Advanced multi-faceted filtering and custom sorting are not implemented in V1.0.
- Does not cover Turn scene-based outfits, lookbook recommendations or AI Q&A (owned by M06).
- The product detail page does not implement add-to-cart interactions (owned by M03 Cart).
- Multi-variant selection is not implemented in V1.0; the product model has no variant / SKU dimension.
- V1.0 does not perform stock-based sell-out filtering. Out-of-stock products remain visible in product lists. Only unpublished or logically deleted products are filtered at the database layer.

## Domain & Backend Service Mapping
- Backend ownership: Product Service.
- Frontend pages within this module call the Product Service to retrieve product lists, category data and product details.

### Core Entities
- Product: core product entity containing ID, name, price, image, associated category, published status and createdAt timestamp.
- Category: product category entity containing ID, name and sort order.

## External Dependencies

| Dependency | Direction | Invocation | Notes |
|---|---|---|---|
| Product Service | Called by this module | HTTP API | Fetch primary category list, paginated category product lists, search results and individual product details. |
| M01 Global Layout | Navigated into via global entry | Frontend route | Search entry routes to the search result page. |

## API Contracts
Frontend consumes these endpoints exposed by the Product Service:
- Get home page recommended product list.
- Get primary category list.
- Get paginated product list by category ID.
- Get paginated product list by search term.
- Get single product detail by product ID.

Search terms are pre-validated by M01 frontend rules. M02 applies backend validation and security sanitization as defined in Business Rules.

## Business Rules and Hard Constraints
- Search terms are intercepted by M01 in the navigation bar. M02 validates trimmed search terms on the backend and rejects terms shorter than 1 or longer than 50 characters. Security sanitization is applied as an additional safeguard.
- Clicking a product card navigates to the corresponding product detail page.
- When no products match a valid category or keyword query, return an empty list and render the empty-state prompt without an error response.
- When the supplied category ID does not exist, return HTTP 404; the frontend renders an error prompt.
- Return HTTP 404 when the requested product ID cannot be found; the frontend presents an error prompt.
- Page numbers start at 1.
- Fixed page size: 12 items per page.
- Return an empty product list when the requested page number exceeds the total available pages.
- Normalize page number to 1 if the input value is zero, negative or non-numeric.
- Search matches only against product names using case-insensitive fuzzy matching in the database. Keyword highlighting is not implemented in V1.0.
- Home page recommendation logic: home page products are sorted by creation time descending to surface newly added items.
- Category page initial list logic: category page initial products are returned in an unordered sequence with no custom sorting.
- Unpublished and deleted products are filtered out at the database query layer and never returned to the frontend. Inventory-based filtering is out of scope for V1.0.
- Show loading placeholders while product data is being fetched.
- Display an error message with a retry button on API failures such as network errors or 5xx responses; blank broken pages are prohibited.
- Only primary categories are supported. Secondary category filtering is out of scope for V1.0.

## Acceptance Criteria
- The home page loads and renders recommended product cards sorted by creation time correctly.
- Clicking a primary category loads an unordered initial product list for that category.
- Valid search terms passed from M01 return matching products correctly.
- A predefined empty-state prompt appears when no products match the query.
- A non-existent category ID returns HTTP 404 and renders an error prompt.
- Clicking a product card navigates successfully to the product detail page.
- The product detail page renders only base product information (image, name, price, category).
- An error prompt is shown when accessing a non-existent or unpublished product detail page.
- Pagination switches load the correct page of products.
- Loading placeholders appear during data fetching.
- API failures display an error message with a functional retry action.
- Unpublished and deleted products are excluded from all product listings.
- Out-of-stock products remain visible in all product lists (no stock filtering in V1.0).

## Pending Items
- Global frontend styling follows unified project rules: base layout and styling use Tailwind CSS; basic interactive components are imported from shadcn/ui on demand; business components and layout structures are self-implemented; icons use `lucide-react`. Specific colors, spacing tokens, typography and dark mode scheme are not finalized in V1.0 and pending UI confirmation.
- Visual specifications for product cards, empty states, loading states and error states are pending UI confirmation.
- The volume and operational configuration rules for primary categories are pending confirmation.