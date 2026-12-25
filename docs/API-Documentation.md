# API Documentation

**Base URL:**

```text
http://localhost:8081
```

All request and response bodies use JSON unless otherwise specified.

## 1. User APIs

**Base path:** `/api/users`

| Method | Endpoint | Description | Access |
|---|---|---|---|
| POST | `/register` | Register a new user | Public |
| POST | `/login` | Authenticate user and generate JWT | Public |
| GET | `/me` | Get logged-in user details | Authenticated |

### Register User

**POST** `/api/users/register`

Request Body:

```json
{
  "name": "Jordan",
  "email": "Jordan@example.com",
  "password": "password123"
}
```

Validation:
- Name and email are required.
- Email must have a valid format.
- Password must contain at least 8 characters.

Representative Response:

```json
{
  "id": 1,
  "name": "Jordan",
  "email": "Jordan@example.com"
}
```

### Login User

**POST** `/api/users/login`

Request Body:

```json
{
  "email": "Jordan@example.com",
  "password": "password123"
}
```

Representative Response:

```json
{
  "userId": 1,
  "name": "Jordan",
  "email": "Jordan@example.com",
  "message": "Login successful",
  "token": "your-jwt-token"
}
```

### Get Current User

**GET** `/api/users/me`

Authentication: Required.

Representative Response:

```json
{
  "id": 1,
  "name": "Jordan",
  "email": "Jordan@example.com"
}
```

## 2. Product APIs

**Base path:** `/api/products`

| Method | Endpoint | Description | Access |
|---|---|---|---|
| POST | `/` | Create a product | ADMIN |
| GET | `/` | Get all products | CUSTOMER, ADMIN |
| GET | `/{id}` | Get product by ID | CUSTOMER, ADMIN |
| PUT | `/{id}` | Update a product | ADMIN |
| DELETE | `/{id}` | Delete a product | ADMIN |
| GET | `/search?keyword={keyword}` | Search products | CUSTOMER, ADMIN |
| GET | `/page` | Get paginated and sorted products | CUSTOMER, ADMIN |

### Create Product

**POST** `/api/products/`

Request Body:

```json
{
  "name": "Bluetooth Speaker",
  "description": "Portable Bluetooth speaker",
  "price": 1999.00,
  "rating": 4.5,
  "quantity": 20,
  "categoryId": 1
}
```

Validation:
- Product name is required.
- Price must be greater than zero.
- Quantity cannot be negative.
- Category ID is required.

Representative Response:

```json
{
  "id": 1,
  "name": "Bluetooth Speaker",
  "description": "Portable Bluetooth speaker",
  "price": 1999.00,
  "rating": 4.5,
  "quantity": 20,
  "categoryId": 1,
  "categoryName": "Electronics"
}
```

### Get All Products

**GET** `/api/products/`

Representative Response:

```json
[
  {
    "id": 1,
    "name": "Bluetooth Speaker",
    "description": "Portable Bluetooth speaker",
    "price": 1999.00,
    "rating": 4.5,
    "quantity": 20,
    "categoryId": 1,
    "categoryName": "Electronics"
  }
]
```

### Get Product by ID

**GET** `/api/products/{id}`

Example:

```text
GET /api/products/1
```

Response: A single `ProductResponse` object, as shown in Create Product.

### Update Product

**PUT** `/api/products/{id}`

Uses the same request body as Create Product.

### Delete Product

**DELETE** `/api/products/{id}`

Example:

```text
DELETE /api/products/1
```

### Search Products

**GET** `/api/products/search?keyword={keyword}`

Example:

```text
GET /api/products/search?keyword=speaker
```

Returns matching product records.

### Pagination and Sorting

**GET** `/api/products/page`

Example:

```text
GET /api/products/page?page=0&size=5&sort=price,asc
```

- `page`: Page number (starts from 0).
- `size`: Number of records per page.
- `sort`: Field and direction, such as `price,asc`.

Response structure depends on the pagination implementation.

## 3. Category APIs

**Base path:** `/api/categories`

| Method | Endpoint | Description | Access |
|---|---|---|---|
| POST | `/` | Create a category | ADMIN |
| GET | `/` | Get all categories | No method-level role restriction |
| GET | `/{id}` | Get category by ID | No method-level role restriction |
| DELETE | `/{id}` | Delete a category | ADMIN |

### Create Category

**POST** `/api/categories/`

Request Body:

```json
{
  "name": "Electronics",
  "description": "Electronic gadgets and accessories"
}
```

Representative Response:

```json
{
  "id": 1,
  "name": "Electronics",
  "description": "Electronic gadgets and accessories"
}
```

### Get All Categories

**GET** `/api/categories/`

Representative Response:

```json
[
  {
    "id": 1,
    "name": "Electronics",
    "description": "Electronic gadgets and accessories"
  }
]
```

### Get Category by ID

**GET** `/api/categories/{id}`

Example:

```text
GET /api/categories/1
```

Returns a single `CategoryResponse` object.

### Delete Category

**DELETE** `/api/categories/{id}`

Example:

```text
DELETE /api/categories/1
```

## 4. Cart APIs

**Base path:** `/api/cart`

| Method | Endpoint | Description | Access |
|---|---|---|---|
| POST | `/items` | Add product to cart | Authenticated |
| GET | `/` | Get current user's cart | Authenticated |
| PUT | `/items/{itemId}` | Update cart item quantity | Authenticated |
| DELETE | `/items/{itemId}` | Remove item from cart | Authenticated |

### Add Product to Cart

**POST** `/api/cart/items`

Request Body:

```json
{
  "productId": 1,
  "quantity": 2
}
```

Validation:
- Product ID is required.
- Quantity must be at least 1.

### Get Cart

**GET** `/api/cart/`

Representative Response:

```json
{
  "cartId": 1,
  "items": [
    {
      "productId": 1,
      "productName": "Bluetooth Speaker",
      "price": 1999.00,
      "quantity": 2,
      "subtotal": 3998.00
    }
  ],
  "totalPrice": 3998.00
}
```

### Update Cart Item

**PUT** `/api/cart/items/{itemId}`

Request Body:

```json
{
  "quantity": 3
}
```

### Remove Cart Item

**DELETE** `/api/cart/items/{itemId}`

Example:

```text
DELETE /api/cart/items/1
```

## 5. Order APIs

**Base path:** `/api/orders`

| Method | Endpoint | Description | Access |
|---|---|---|---|
| POST | `/` | Place a new order | Authenticated |
| GET | `/` | Get user's order history | Authenticated |
| GET | `/{orderId}` | Get order details | Authenticated |
| PUT | `/{orderId}/cancel` | Cancel an order | Authenticated |
| GET | `/admin/all` | Get all orders | ADMIN |
| PUT | `/admin/{orderId}/status` | Update order status | ADMIN |

### Place Order

**POST** `/api/orders/`

No request body is documented here because the exact controller implementation and order response DTO were not included in the shared classes. The order is created using the application's existing cart/order flow.

### Get Order History

**GET** `/api/orders/`

Authentication: Required.

### Get Order by ID

**GET** `/api/orders/{orderId}`

Example:

```text
GET /api/orders/1
```

### Cancel Order

**PUT** `/api/orders/{orderId}/cancel`

Example:

```text
PUT /api/orders/1/cancel
```

### Get All Orders (Admin)

**GET** `/api/orders/admin/all`

Access: ADMIN.

### Update Order Status (Admin)

**PUT** `/api/orders/admin/{orderId}/status`

Request Body:

```json
{
  "status": "CONFIRMED"
}
```

The status must be a valid value from the `OrderStatus` enum.

## 6. Address APIs

**Base path:** `/api/addresses`

| Method | Endpoint | Description | Access |
|---|---|---|---|
| POST | `/` | Create an address | Authenticated |
| GET | `/` | Get all user addresses | Authenticated |
| GET | `/{addressId}` | Get address by ID | Authenticated |
| PUT | `/{addressId}` | Update an address | Authenticated |
| DELETE | `/{addressId}` | Delete an address | Authenticated |
| PUT | `/{addressId}/default` | Set default address | Authenticated |

### Create Address

**POST** `/api/addresses/`

Request Body:

```json
{
  "fullName": "Jordan Lee",
  "phoneNumber": "9876543210",
  "addressLine": "123 Main Street",
  "city": "NCR",
  "state": "Delhi",
  "pincode": "493899",
  "country": "India",
  "defaultAddress": true
}
```

Validation:
- Required address fields cannot be blank.
- Phone number must contain exactly 10 digits.

Representative Response:

```json
{
  "addressId": 1,
  "fullName": "Jordan Lee",
  "phoneNumber": "9876543210",
  "addressLine": "123 Main Street",
  "city": "NCR",
  "state": "Delhi",
  "pincode": "493899",
  "country": "India",
  "defaultAddress": true
}
```

### Get All Addresses

**GET** `/api/addresses/`

Returns a list of address records.

### Get Address by ID

**GET** `/api/addresses/{addressId}`

Example:

```text
GET /api/addresses/1
```

### Update Address

**PUT** `/api/addresses/{addressId}`

Request Body:

```json
{
  "fullName": "Jordan Lee",
  "phoneNumber": "9876543210",
  "addressLine": "456 Updated Street",
  "city": "NCR",
  "state": "Delhi",
  "pincode": "493899",
  "country": "India"
}
```

### Delete Address

**DELETE** `/api/addresses/{addressId}`

Example:

```text
DELETE /api/addresses/1
```

### Set Default Address

**PUT** `/api/addresses/{addressId}/default`

Example:

```text
PUT /api/addresses/1/default
```

## 7. Payment APIs

**Base path:** `/api/payments`

| Method | Endpoint | Description | Access |
|---|---|---|---|
| POST | `/` | Create a payment and Razorpay order | Authenticated |
| GET | `/{paymentId}` | Get payment details | Authenticated |
| POST | `/verify` | Verify payment signature | Authenticated |

### Create Payment

**POST** `/api/payments/`

Request Body:

```json
{
  "orderId": 1,
  "paymentMethod": "UPI"
}
```

Supported payment methods:

- `CREDIT_CARD`
- `DEBIT_CARD`
- `UPI`
- `NET_BANKING`
- `COD`

Representative Response:

```json
{
  "paymentId": 1,
  "orderId": 1,
  "amount": 3998.00,
  "status": "PENDING",
  "paymentMethod": "UPI",
  "transactionId": null,
  "paymentUrl": null,
  "razorpayOrderId": "order_example123"
}
```

### Get Payment by ID

**GET** `/api/payments/{paymentId}`

Example:

```text
GET /api/payments/1
```

Returns a `PaymentResponse` object.

### Verify Payment

**POST** `/api/payments/verify`

Request Body:

```json
{
  "razorpayOrderId": "order_example123",
  "razorpayPaymentId": "pay_example123",
  "razorpaySignature": "example_signature"
}
```

The payment signature is verified by the backend before the payment is marked as successful.

## Authentication

Authenticated endpoints require a valid JWT in the request header:

```text
Authorization: Bearer your-jwt-token
```

Obtain the token using the Login API.

**Note:** ADMIN and CUSTOMER restrictions are based on the controller-level authorization annotations. Other access restrictions may also be applied through Spring Security configuration.

## General Notes

- Send request bodies with `Content-Type: application/json`.
- IDs in URL paths represent database record IDs.
- Validation errors are handled by the application's centralized exception handling.
- Payment verification requires valid Razorpay-generated payment details.
- Do not share actual JWT tokens, passwords, or Razorpay secrets in public documentation.