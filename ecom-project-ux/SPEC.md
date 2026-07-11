# YKart - Ecommerce Frontend Application Specification

## Project Overview
**Application Name:** YKart  
**Type:** Ecommerce Frontend Application (React)  
**Purpose:** A product browsing and shopping platform with product listing, details viewing, and cart functionality.

---

## Page Structure

### 1. Home Page
- **Route:** `/`
- **Description:** Landing page for the YKart application
- **Content:** Hero section, "Shop by Category" section
- **Navigation:** Accessible via YKart logo/button and Home button in navbar

### 2. Products Listing Page
- **Route:** `/products`
- **Description:** Displays all available products in a grid/list layout, optionally filtered by category
- **Content:** Category filter bar + product cards grid
- **URL Parameter:** `?category={categoryName}` (optional) — pre-selects a filter when navigating from Home Page
- **Navigation:** Accessible via Products button in navbar or category cards on Home Page

### 3. Product Details Page
- **Route:** `/products/:productId`
- **Description:** Detailed view of a single product
- **Navigation:** Accessible by clicking on a product card from Products Listing Page

### 4. Add Product Page
- **Route:** `/add-product`
- **Description:** Form page for creating and adding a new product to the inventory
- **Content:** Form with fields for product details
- **Navigation:** Accessible via Add Product button in navbar

## Navigation Bar (Navbar)
Located at the top of every page.

### Navbar Elements:
1. **YKart Logo/Button**
   - Action: Navigate to Home Page
   - Route: `/`

2. **Home Button**
   - Action: Navigate to Home Page
   - Route: `/`

3. **Products Button**
   - Action: Navigate to Products Listing Page
   - Route: `/products`

4. **Search Box with Go Button**
   - Input Field: Text box accepting search queries
   - Behavior: User types a search term and clicks "Go" button
   - API Call: Sends `GET /api/products/search?q={query}` to backend
   - Results Display: Shows dropdown with search results below search box
   - Result Items: Each result displays product name with product ID
   - Empty State: If no results found, displays "No results available" in dropdown
   - Result Selection: Clicking a result navigates to `/products/{productId}`
   - Validation: "Go" button disabled if search box is empty

5. **Add Product Button**
   - Action: Navigate to Add Product Page
   - Route: `/add-product`

---

## Components

### CategoryFilter (CategoryFilter.jsx)
**Used On:** Products Listing Page  
**Props:**
- `selectedCategory`: Currently active category (string, or `null` for "All")
- `onCategoryChange`: Callback when user selects a category

**Display:**
- Horizontal scrollable row of pill/tab buttons
- Categories: All, Electronics, Laptop, Fashion, Beauty, Grocery, Home, Sports, Books, Toys
- Active category button is visually highlighted

**Functionality:**
- Clicking a category button calls `onCategoryChange` with the category name
- Clicking "All" resets the filter (passes `null`)
- Active state persisted via URL query param `?category=`

---

### SearchBar (SearchBar.jsx)
**Used On:** Navbar (all pages)  
**Props:**
- None (uses navigation context)

**Display:**
- Text input field with placeholder "Search products..."
- "Go" button next to the input field
- Dropdown menu below search box (appears only on search)

**Functionality:**
- User types search query in text input
- Clicking "Go" button or pressing Enter triggers search
- Sends `GET /api/products/search?q={query}` to backend API
- Displays results in dropdown showing product name and ID
- **On result item click:** Navigates to `/products/{productId}` (Product Details page)
- Empty state: Shows "No results available" if backend returns empty list
- Validation: "Go" button disabled when search box is empty
- Closes dropdown when user navigates away or clicks outside

---

### Product Card (ProductCard.jsx)
**Used On:** Products Listing Page  
**Props:**
- `productId`: Unique product identifier
- `name`: Product name
- `category`: Product category
- `description`: Brief description snippet (truncated)
- `price`: Product price

**Display Information:**
- Product name
- Category
- Description snippet
- Price

**Functionality:**
- Clickable to navigate to Product Details Page
- Click action: Navigate to `/products/{productId}`

---

## Pages Details

### Home Page (HomePage.jsx)
**Content:**
- **Hero Section** — Full-width banner with tagline and "Shop Now" CTA button
- **"Shop by Category" Section** — Grid of category cards, one per category

**"Shop by Category" Section:**
- Section title: "Shop by Category"
- Category cards displayed in a responsive grid (3–4 columns on desktop, 2 on tablet, 1–2 on mobile)
- Each card shows a category icon/emoji and category name
- Categories: Electronics, Laptop, Fashion, Beauty, Grocery, Home, Sports, Books, Toys
- Clicking a category card navigates to `/products?category={categoryName}`

---

### Products Listing Page (ProductsListingPage.jsx)
**Content:**
- **CategoryFilter component** at the top — horizontal row of category pill buttons
- Grid of product cards filtered by the selected category

**Functionality:**
- Reads `?category=` query param from URL on mount and pre-selects the matching filter
- Selecting a category updates the URL query param and filters displayed product cards
- Selecting "All" removes the query param and shows all products
- All filtering is done client-side on the full product list fetched from API
- Display multiple ProductCard components
- Handle navigation to ProductDetailsPage on card click

---

### Product Details Page (ProductDetailsPage.jsx)
**Route Parameter:** `productId` (from URL)

**Display Information:**
- Product name
- Product price
- Full product description
- Brand
- Category
- Available quantity
- Release date
- Product image

**Buttons:**
- "Add to Cart" button
  - Action: Add product to shopping cart
  - Behavior: Store product in cart state/context/redux
  - User Feedback: Success notification or cart count update

- "Update Product" button
  - Action: Navigate to product update/edit page
  - Route: `/products/{productId}/edit`
  - Functionality: Opens form with pre-filled product details for editing

- "Delete Product" button
  - Action: Show confirmation dialog before deletion
  - Dialog: "Are you sure you want to delete this product?"
  - Dialog Buttons:
    - "Delete" button: Confirms deletion, sends `DELETE /api/products/{id}` request
    - "Cancel" button: Closes dialog without action
  - On Success: Show success notification and redirect to Products Listing Page
  - On Error: Display error notification

---

### Edit Product Page (EditProductPage.jsx)
**Route:** `/products/{productId}/edit`
**Description:** Form page for updating an existing product's details

**Initial Load:**
- Fetches current product data via `GET /api/products/{productId}`
- Pre-fills all form fields with existing product data
- Displays current product image with preview

**Form Fields:**
- Product name (text input) - pre-filled
- Brand (text input) - pre-filled
- Category (dropdown) - pre-filled
- Price (number input) - pre-filled
- Description (textarea) - pre-filled
- Quantity (number input) - pre-filled
- Product Image (file upload - optional)
  - Shows preview of current image
  - Allows replacing with new image
  - Validates file size (max 5MB)

**Buttons:**
- "Update Product" button
  - Action: Submit form data to backend API
  - Endpoint: `PUT /api/products/{id}`
  - Body: Updated product details from form fields
  - Response: Success message or error notification
  - Redirect: Navigate to Product Details page on success

- "Cancel" button
  - Action: Navigate back to Product Details page without saving
  - Route: `/products/{productId}`

---

### Add Product Page (AddProductPage.jsx)
**Route:** `/add-product`
**Description:** Form for creating and adding a new product to inventory

**Form Fields:**
- Product name (text input)
- Brand (text input)
- Category (text input)
- Price (number input)
- Description (textarea)
- Quantity (number input)
- Product Image (file upload - accepts JPG, PNG, GIF, WebP)
  - Auto-generates image URL from filename: `/images/{filename}`
  - Shows image preview after selection
  - Validates file size (max 5MB)

**Buttons:**
- "Add Product" button
  - Action: Submit form data to backend API
  - Endpoint: `POST /api/products`
  - Body: Product details from form fields
  - Response: Success message or error notification
  - Redirect: Navigate to Products Listing page on success

---

## Data Model

### Product Object
```json
{
  "productId": "string",
  "name": "string",
  "category": "string",
  "description": "string (full)",
  "descriptionSnippet": "string (truncated for card view)",
  "price": "number",
  "brand": "string",
  "quantity": "number",
  "releaseDate": "date string"
}
```

### Cart Item Object
```json
{
  "productId": "string",
  "name": "string",
  "price": "number",
  "quantity": "number"
}
```

---

## Routing Structure

| Route | Component | Description |
|-------|-----------|-------------|
| `/` | HomePage | Home/Landing page |
| `/products` | ProductsListingPage | List of all products |
| `/products/:productId` | ProductDetailsPage | Details of a specific product |
| `/add-product` | AddProductPage | Form to add a new product |

---

## Functional Requirements

1. **Navigation:** Users can navigate between pages using the navbar buttons
2. **Product Display:** Products are displayed as cards on the Products page
3. **Product Details:** Users can click on a product card to view full details
4. **Add to Cart:** Users can add products to cart from the Product Details page
5. **Add Product:** Users can create and submit new products via the Add Product form
5. **Cart Management:** Cart state persists across navigation (use Context API or Redux)

---

## Technical Stack

- **Framework:** React
- **Routing:** React Router (v6+)
- **State Management:** Context API or Redux (recommended for cart management)
- **Build Tool:** Vite
- **Styling:** CSS Modules or styled-components (optional)

---

## Project Structure (Recommended)

```
src/
├── components/
│   ├── Navbar.jsx
│   ├── ProductCard.jsx
│   └── Layout.jsx (optional wrapper)
├── pages/
│   ├── HomePage.jsx
│   ├── ProductsListingPage.jsx
│   └── ProductDetailsPage.jsx
├── context/ (or redux/)
│   └── CartContext.jsx
├── data/
│   └── products.js (mock data)
├── App.jsx
├── main.jsx
└── index.css
```

---

## Future Enhancements (Out of Scope)

- Search and filter functionality
- Product reviews and ratings
- User authentication and account management
- Checkout process
- Order history
- Wishlist feature
