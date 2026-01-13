# Food Delivery Service API

A comprehensive REST API for a food delivery service built with Spring Boot. This application enables customers to browse restaurants, place orders, and allows restaurant owners to manage their restaurants, meals, and orders.

## 🚀 Getting Started

### Prerequisites
- Java 17 or higher
- Maven 3.6+ (or use the Maven Wrapper if available)

### Run the Application

```bash
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

**Note:** By default, the application uses H2 in-memory database. No database setup is required for development/testing.

## 📋 API Endpoints

### Authentication
- `POST /api/auth/register` - Register a new user (returns JWT token)
- `POST /api/auth/login` - Login and get JWT token

### Restaurants
- `GET /api/restaurants` - List all restaurants (public)
- `GET /api/restaurants/{id}` - Get restaurant by ID (public)
- `POST /api/restaurants` - Create restaurant (Restaurant Owner only)
- `PUT /api/restaurants/{id}` - Update restaurant (Restaurant Owner only)
- `DELETE /api/restaurants/{id}` - Delete restaurant (Restaurant Owner only)
- `GET /api/restaurants/my-restaurants` - Get my restaurants (Restaurant Owner only)

### Meals
- `GET /api/restaurants/{restaurantId}/meals` - List meals for a restaurant (public)
- `GET /api/restaurants/{restaurantId}/meals/{id}` - Get meal by ID (public)
- `POST /api/restaurants/{restaurantId}/meals` - Create meal (Restaurant Owner only)
- `PUT /api/restaurants/{restaurantId}/meals/{id}` - Update meal (Restaurant Owner only)
- `DELETE /api/restaurants/{restaurantId}/meals/{id}` - Delete meal (Restaurant Owner only)

### Orders
- `POST /api/orders` - Create order (Customer only)
- `GET /api/orders/my-orders` - Get my orders (Customer only)
- `GET /api/orders/restaurant/{restaurantId}` - Get restaurant orders (Restaurant Owner only)
- `GET /api/orders/{id}` - Get order by ID
- `PUT /api/orders/{id}/status` - Update order status

### User Management
- `POST /api/restaurants/{restaurantId}/blocked-users/{userId}` - Block user (Restaurant Owner only)
- `DELETE /api/restaurants/{restaurantId}/blocked-users/{userId}` - Unblock user (Restaurant Owner only)

## 🔑 Authentication

All endpoints except `/api/auth/**` and public GET endpoints require authentication. Include the JWT token in the Authorization header:

```
Authorization: Bearer <your-jwt-token>
```

## 👥 User Roles

### Customer
- Browse restaurants and meals
- Place orders
- View own orders
- Update order status (cancel, mark as received)

### Restaurant Owner
- Create and manage restaurants
- Create and manage meals
- View and manage restaurant orders
- Update order status (processing, in route, delivered, cancel)
- Block/unblock users from ordering

## 📝 Example API Flow

### 1. Register a Customer
```json
POST /api/auth/register
{
  "email": "customer@example.com",
  "password": "password123",
  "name": "John Customer",
  "role": "CUSTOMER"
}
```

### 2. Register a Restaurant Owner
```json
POST /api/auth/register
{
  "email": "owner@restaurant.com",
  "password": "password123",
  "name": "Jane Owner",
  "role": "RESTAURANT_OWNER"
}
```

### 3. Create Restaurant (as Restaurant Owner)
```json
POST /api/restaurants
Authorization: Bearer <owner-token>
{
  "name": "Pizza Palace",
  "description": "Best pizza in town"
}
```

### 4. Create Meal (as Restaurant Owner)
```json
POST /api/restaurants/{restaurantId}/meals
Authorization: Bearer <owner-token>
{
  "name": "Margherita Pizza",
  "description": "Classic tomato and mozzarella",
  "price": 12.99
}
```

### 5. Create Order (as Customer)
```json
POST /api/orders
Authorization: Bearer <customer-token>
{
  "restaurantId": 1,
  "items": [
    {
      "mealId": 1,
      "quantity": 2
    }
  ],
  "tipAmount": 2.50,
  "couponCode": "SAVE10"
}
```

## 🎯 Order Status Flow

Order status follows this flow:
- **PLACED** → Initial status when customer places order
- **CANCELED** → Customer or Restaurant Owner cancels
- **PROCESSING** → Restaurant Owner starts preparing
- **IN_ROUTE** → Meal is on the way
- **DELIVERED** → Restaurant Owner marks as delivered
- **RECEIVED** → Customer confirms receipt

Status transitions are validated based on user role and current status.

## 💰 Coupons

The application includes pre-configured coupons:
- **SAVE10** - 10% discount
- **SAVE20** - 20% discount

These are automatically created when the application starts. Use the coupon code in the order request to apply the discount.

## 🛠️ Technology Stack

- **Spring Boot 4.0.1** - Framework
- **Spring Security** - Authentication & Authorization
- **Spring Data JPA** - Database access
- **H2 Database** - In-memory database (default)
- **PostgreSQL** - Production database (optional)
- **JWT** - Token-based authentication
- **Maven** - Build tool

## 📦 Postman Collection

Import `FoodDeliveryAPI.postman_collection.json` into Postman for ready-to-use API requests with examples and automatic token management.

## 🗄️ Database Configuration

### H2 (Default - Development)
No configuration needed. The application uses H2 in-memory database by default.

### PostgreSQL (Production)
To use PostgreSQL:
1. Update `application-postgres.properties` with your database credentials
2. Run with profile: `mvn spring-boot:run -Dspring-boot.run.profiles=postgres`

## 🏗️ Building the Application

```bash
# Build
mvn clean package

# Run
mvn spring-boot:run
```

## 📚 Additional Resources

- All SQL queries are logged to console (enabled in development)
- Check application logs for detailed error messages
- API responses include appropriate HTTP status codes and error messages

## 🔒 Security Features

- JWT-based authentication
- Role-based access control (RBAC)
- Password encryption (BCrypt)
- Protected endpoints with method-level security
- Custom exception handling with proper HTTP status codes
