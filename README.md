# E-Commerce Backend

A RESTful E-Commerce Backend application developed using **Java, Spring Boot and MySQL**. The project provides APIs for product and category management, user authentication, shopping carts, order processing, address management and online payments.

## Tech Stack

- **Language:** Java 21
- **Backend:** Spring Boot, Spring MVC
- **Database:** MySQL
- **ORM:** Spring Data JPA, Hibernate
- **Security:** Spring Security, JWT Authentication
- **Payment Gateway:** Razorpay
- **Build Tool:** Maven
- **API Testing:** Postman
- **IDE:** IntelliJ IDEA

## Features

### 1. User Management
- User registration and login.
- Password hashing.
- JWT-based authentication.
- Role-based authorization for Admin and Customer.
- Retrieve logged-in user details.

### 2. Product Management
- Create, view, update and delete products.
- Product listing with pagination, searching and sorting.
- Category-based product organization.

### 3. Category Management
- Create, view and delete categories.
- Prevent deletion of categories containing products.

### 4. Shopping Cart
- Add products to cart.
- View cart items.
- Update item quantities.
- Remove items from cart.
- Stock availability validation.

### 5. Order Management
- Place orders using cart items.
- View order history and order details.
- Update order status with admin authorization.
- Cancel orders.
- Restore product inventory when orders are cancelled.

### 6. Address Management
- Add, view, update and delete delivery addresses.
- Set a default delivery address.
- Associate addresses with registered users.

### 7. Payment Integration
- Razorpay payment order creation.
- Payment signature verification.
- Support for UPI, credit card, debit card, net banking and Cash on Delivery.
- Payment status tracking.

### 8. Exception Handling
- Centralized exception handling.
- Custom exceptions for resource not found, bad requests and unauthorized access.
- Validation error responses.


## JWT Authentication and Authorization

The application uses Spring Security and JSON Web Tokens (JWT) to secure protected API endpoints.

### Authentication Flow

1. A new user registers using the registration API.
2. The user's password is hashed before being stored in the database.
3. The user logs in using their email and password.
4. The backend validates the credentials.
5. On successful login, the backend generates a JWT.
6. The client includes the token in the Authorization header when accessing protected APIs.

### Authorization Header

```http
Authorization: Bearer <your-jwt-token>
```

### Role-Based Authorization

The application supports two roles:

- **ADMIN:** Can manage products and categories and access administrative order operations.
- **CUSTOMER:** Can browse products, manage their cart, place orders, manage addresses and access their own resources.

Spring Security validates JWT tokens through a custom authentication filter before allowing access to protected resources.

## Razorpay Payment Integration

The application integrates Razorpay for online payment processing.

### Payment Flow

1. The customer places an order.
2. The client requests payment creation through `POST /api/payments`.
3. The backend creates a Razorpay order using the Razorpay API.
4. The backend returns payment details, including the Razorpay order ID.
5. The client completes the payment through a Razorpay-supported payment interface.
6. The client sends the payment details to `POST /api/payments/verify`.
7. The backend verifies the Razorpay payment signature.
8. After successful verification, the payment status is updated.

### Supported Payment Methods

- UPI
- Credit Card
- Debit Card
- Net Banking
- Cash on Delivery (COD)

The backend stores payment information and tracks payment status.

## Database

The application uses MySQL with Spring Data JPA and Hibernate.

Database entities include:

- User
- Product
- Category
- Cart
- CartItem
- Order
- OrderItem
- Address
- Payment

The database schema and ER diagram are documented in the `database/` directory.

## Project Structure

```text
src/main/java/com/shravani/ecommerce/
├── config/
├── controller/
├── dto/
│   ├── request/
│   └── response/
├── enums/
├── exception/
├── model/
├── repository/
├── security/
└── service/

database/
├── er-diagram.png
└── Relationship_Summary.md

docs/
├── API-Documentation.md
```

## Configuration

Configure the following environment variables before running the application:

| Variable | Description |
|---|---|
| DB_URL | MySQL database connection URL |
| DB_USERNAME | MySQL username |
| DB_PASSWORD | MySQL password |
| JWT_SECRET | Secret key used for JWT signing |
| RAZORPAY_KEY_ID | Razorpay API key ID |
| RAZORPAY_KEY_SECRET | Razorpay API secret |



## Running the Application

1. Clone the repository.

```bash
git clone https://github.com/Shravani2906/E-Commerce-Backend.git
```

2. Open the project in IntelliJ IDEA.

3. Create the MySQL database:

```sql
CREATE DATABASE ecommerce_db;
```

4. Configure the required environment variables.

5. Run `EcommerceApplication.java`.

The application starts on:

```text
http://localhost:8081
```

## API Testing

APIs can be tested using Postman. Protected endpoints require a valid JWT token in the Authorization header.

