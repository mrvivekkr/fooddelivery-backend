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

## 📦 API Documentation

### Swagger UI

The application includes Swagger UI for interactive API documentation and testing.

**Access Swagger UI:**
- URL: `http://localhost:8080/swagger-ui.html`
- Or: `http://localhost:8080/swagger-ui/index.html`

**Features:**
- Browse all available APIs
- Test APIs directly from the browser
- View request/response schemas
- Authenticate using JWT tokens (click "Authorize" button)
- Export OpenAPI specification

**Note:** Public endpoints (like `/api/restaurants`) can be tested without authentication. Protected endpoints require a JWT token - register/login first, then click "Authorize" in Swagger UI and enter: `Bearer <your-token>`

### Postman Collection

Import `FoodDeliveryAPI.postman_collection.json` into Postman for ready-to-use API requests with examples and automatic token management.

## 🗄️ Database Configuration

### H2 (Default - Development)
No configuration needed. The application uses H2 in-memory database by default.

### PostgreSQL (Local Development)

The application uses `spring.jpa.hibernate.ddl-auto=update` which automatically creates and updates tables based on your entity classes.

#### Step 1: Start PostgreSQL using Docker (Recommended)

Run PostgreSQL in a Docker container:

```bash
docker run -d \
  --name postgres-food \
  -e POSTGRES_USER=postgres \
  -e POSTGRES_PASSWORD=postgres \
  -e POSTGRES_DB=fooddelivery \
  -p 5432:5432 \
  -v postgres_data:/var/lib/postgresql/data \
  postgres:16
```

**What this does:**
- Creates a Docker container named `postgres-food`
- Sets username: `postgres`, password: `postgres`
- Creates database: `fooddelivery` automatically
- Maps port 5432 to host
- Persists data in a Docker volume `postgres_data`

#### Alternative: Install PostgreSQL Locally

**Using pgAdmin (GUI)**
1. Open pgAdmin
2. If you see your PostgreSQL server, right-click it → "Connect Server"
3. Enter your password if prompted
4. If server is not listed, right-click "Servers" → "Create" → "Server"
   - **Name**: Local PostgreSQL (or any name)
   - **Host**: localhost
   - **Port**: 5432
   - **Username**: postgres
   - **Password**: (your PostgreSQL password)

**Create Database (if not using Docker):**
```bash
# Connect to PostgreSQL
psql -U postgres

# Create database
CREATE DATABASE fooddelivery;

# Exit psql
\q
```

#### Step 2: Update Database Credentials (if needed)

The default configuration in `application-postgres.properties` matches the Docker setup:
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/fooddelivery
spring.datasource.username=postgres
spring.datasource.password=postgres
```

If you're using different credentials, update `src/main/resources/application-postgres.properties` accordingly.

#### Step 3: Run Application with PostgreSQL Profile

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=postgres
```

**What happens:**
- Hibernate automatically creates all tables based on your `@Entity` classes
- Tables are created/updated on application startup
- All 7 tables are created: `users`, `restaurants`, `meals`, `orders`, `order_items`, `coupons`, `blocked_users`
- Application connects to PostgreSQL and is ready to use

#### Step 4: Verify Tables

**Using Docker:**
```bash
# Connect to PostgreSQL in Docker container
docker exec -it postgres-food psql -U postgres -d fooddelivery

# List all tables
\dt

# View data
SELECT * FROM users;
SELECT * FROM restaurants;
SELECT * FROM orders;

# Exit
\q
```

**Using pgAdmin:**
1. In pgAdmin, expand `fooddelivery` database → "Schemas" → "public" → "Tables"
2. You should see all tables:
   - `users`
   - `restaurants`
   - `meals`
   - `orders`
   - `order_items`
   - `coupons`
   - `blocked_users`

**Using psql (if installed locally):**
```sql
-- Connect
psql -U postgres -d fooddelivery

-- View all users
SELECT * FROM users;

-- View all restaurants
SELECT * FROM restaurants;

-- View all orders
SELECT * FROM orders;
```

#### Important Notes

- **Automatic Schema Updates**: With `ddl-auto=update`, Hibernate will automatically:
  - Create new tables if they don't exist
  - Add new columns if you add fields to entities
  - **Won't delete** columns or tables (safe for existing data)

- **SQL Logging**: SQL queries are logged to console (enabled in `application-postgres.properties`)

- **Development Only**: `ddl-auto=update` is convenient for development but should be changed to `validate` or `none` in production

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
