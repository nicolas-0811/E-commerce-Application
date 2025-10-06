# E-commerce Backend Application

A comprehensive e-commerce backend application built with Spring Boot, featuring user management, product management, and order processing with JWT authentication.

## Features

### Core Functionality
- **User Management**: Registration, authentication, and profile management
- **Product Management**: Full CRUD operations with search and filtering
- **Order Management**: Order creation, tracking, and status management
- **Security**: JWT-based authentication and authorization
- **Database**: PostgreSQL with JPA/Hibernate

### Technical Features
- RESTful API design
- Comprehensive validation
- Exception handling
- Pagination support
- Search and filtering capabilities
- Unit and integration tests (80%+ coverage)

## Technology Stack

- **Backend**: Java 17, Spring Boot 3.2.0
- **Database**: PostgreSQL
- **ORM**: Spring Data JPA with Hibernate
- **Security**: Spring Security with JWT
- **Testing**: JUnit 5, MockMvc, TestContainers
- **Build Tool**: Maven

## Project Structure

```
src/
├── main/
│   ├── java/com/ecommerce/
│   │   ├── config/          # Configuration classes
│   │   ├── controller/      # REST controllers
│   │   ├── dto/            # Data Transfer Objects
│   │   ├── entity/         # JPA entities
│   │   ├── exception/      # Exception handling
│   │   ├── repository/     # JPA repositories
│   │   ├── security/       # Security configuration
│   │   └── service/        # Business logic services
│   └── resources/
│       └── application.yml # Application configuration
└── test/                   # Test classes
```

## Database Schema

### Entities and Relationships

1. **User** (extends BaseEntity)
   - One-to-Many with Order
   - Fields: username, email, password, firstName, lastName, phone, address, role

2. **Product** (extends BaseEntity)
   - One-to-Many with OrderItem
   - Fields: name, description, price, stockQuantity, category, imageUrl, isActive

3. **Order** (extends BaseEntity)
   - Many-to-One with User
   - One-to-Many with OrderItem
   - Fields: user, orderItems, status, totalAmount, shippingAddress, notes

4. **OrderItem**
   - Many-to-One with Order and Product
   - Fields: order, product, quantity, unitPrice, subtotal

### Inheritance Example
All main entities (User, Product, Order) extend `BaseEntity` which provides:
- `id` (Primary Key)
- `createdAt` (Audit field)
- `updatedAt` (Audit field)

## API Endpoints

### Authentication
- `POST /api/auth/signup` - User registration
- `POST /api/auth/signin` - User login

### Products
- `GET /api/products` - Get all products (paginated)
- `GET /api/products/{id}` - Get product by ID
- `GET /api/products/search` - Search products with filters
- `GET /api/products/category/{category}` - Get products by category
- `GET /api/products/categories` - Get all categories
- `POST /api/products` - Create product (Admin only)
- `PUT /api/products/{id}` - Update product (Admin only)
- `PATCH /api/products/{id}/stock` - Update stock (Admin only)
- `DELETE /api/products/{id}` - Delete product (Admin only)

### Orders
- `POST /api/orders` - Create order (Customer/Admin)
- `GET /api/orders` - Get all orders (Admin only)
- `GET /api/orders/my-orders` - Get user's orders (Customer/Admin)
- `GET /api/orders/{id}` - Get order by ID
- `PUT /api/orders/{id}` - Update order
- `PUT /api/orders/{id}/status` - Update order status (Admin only)
- `PATCH /api/orders/{id}/cancel` - Cancel order
- `DELETE /api/orders/{id}` - Delete order (Admin only)

### Users
- `POST /api/users/register` - Register new user
- `GET /api/users` - Get all users (Admin only)
- `GET /api/users/{id}` - Get user by ID (Admin only)
- `PUT /api/users/{id}` - Update user (Admin only)
- `DELETE /api/users/{id}` - Delete user (Admin only)

## Quick Start with Docker (Recommended)

### Prerequisites
- Docker and Docker Compose installed
- Git (to clone the repository)

### Running with Docker

1. **Clone the repository and navigate to the root directory:**
   ```bash
   cd e-commerce-application
   ```

2. **Start all services (Backend, Frontend, Database):**
   ```bash
   docker-compose up --build
   ```

3. **Access the application:**
   - **API**: http://localhost:8080
   - **Swagger Documentation**: http://localhost:8080/swagger-ui.html
   - **Frontend**: http://localhost:3000
   - **Database**: localhost:5432

The Docker setup automatically:
- Creates and configures PostgreSQL database
- Runs database migrations
- Builds and starts the Spring Boot backend
- Serves the React frontend with Nginx
- Sets up networking between services

### Customizing Database Credentials

To use custom database credentials instead of the defaults:

1. **Create environment file:**
   ```bash
   cp docker.env.template .env
   ```

2. **Edit the `.env` file** to customize credentials:
   ```bash
   # Database Configuration
   POSTGRES_PASSWORD=your_custom_password
   
   # Backend Configuration  
   SPRING_DATASOURCE_PASSWORD=your_custom_password
   ```

3. **Restart the services:**
   ```bash
   docker-compose down
   docker-compose up --build
   ```

**Default credentials** (if no `.env` file is created):
- Database: `ecommerce_db`
- Username: `postgres`
- Password: `devpassword123`

## Manual Setup (Alternative)

### Prerequisites
- Java 17 or higher
- Maven 3.6 or higher
- PostgreSQL 12 or higher

### Database Setup
1. Create PostgreSQL database:
```sql
CREATE DATABASE ecommerce_db;
CREATE DATABASE ecommerce_test_db;
```

2. Update `application.yml` with your database credentials:
```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/ecommerce_db
    username: your_username
    password: your_password
```

### Running the Application

1. Navigate to the backend directory
2. Build the project:
```bash
mvn clean install
```

3. Run the application:
```bash
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

### Running Tests

```bash
# Run all tests
mvn test

# Run tests with coverage report
mvn test jacoco:report

# View coverage report
open target/site/jacoco/index.html
```

## Security Configuration

### JWT Configuration
- Secret key: Configured in `application.yml`
- Expiration: 24 hours (configurable)
- Algorithm: HS256

### Role-based Access Control
- **CUSTOMER**: Can manage their own orders and view products
- **ADMIN**: Full access to all resources

### Security Features
- Password encryption using BCrypt
- JWT token validation
- CORS configuration
- Method-level security annotations

## Testing

### Test Coverage
The project includes comprehensive tests with 80%+ coverage:

- **Unit Tests**: Service layer and controller tests using Mockito
- **Integration Tests**: End-to-end API tests using MockMvc
- **Test Configuration**: Separate test profile with test database

### Test Categories
1. **Service Tests**: Business logic validation
2. **Controller Tests**: API endpoint testing
3. **Integration Tests**: Full application flow testing
4. **Security Tests**: Authentication and authorization testing

## API Documentation

### Swagger UI
The API documentation is available through Swagger UI:

- **Development**: http://localhost:8080/swagger-ui.html
- **Docker**: http://localhost:8080/swagger-ui.html

### API Documentation Features
- **Interactive API Explorer**: Test endpoints directly from the browser
- **Request/Response Examples**: See example payloads for all endpoints
- **Authentication**: Built-in JWT token authentication for testing
- **Schema Validation**: View detailed request/response schemas
- **Download OpenAPI Spec**: Export the complete API specification

### Using Swagger UI
1. Navigate to the Swagger UI URL
2. Click "Authorize" button to authenticate with JWT token
3. Test endpoints directly from the interface
4. View detailed schemas and examples for each endpoint

## Sample API Usage

### User Registration
```bash
curl -X POST http://localhost:8080/api/auth/signup \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "email": "test@example.com",
    "password": "password123",
    "firstName": "Test",
    "lastName": "User"
  }'
```

### User Login
```bash
curl -X POST http://localhost:8080/api/auth/signin \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "password": "password123"
  }'
```

### Create Product (Admin)
```bash
curl -X POST http://localhost:8080/api/products \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -d '{
    "name": "Test Product",
    "description": "Test Description",
    "price": 99.99,
    "stockQuantity": 10,
    "category": "Electronics"
  }'
```

### Create Order
```bash
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -d '{
    "orderItems": [
      {
        "productId": 1,
        "quantity": 2
      }
    ],
    "shippingAddress": "123 Main St"
  }'
```

## Configuration

### Application Properties
Key configuration options in `application.yml`:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/ecommerce_db
    username: postgres
    password: password
  
  security:
    jwt:
      secret: your-secret-key
      expiration: 86400000 # 24 hours in milliseconds

server:
  port: 8080
```

## Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests for new functionality
5. Ensure all tests pass
6. Submit a pull request

## License

This project is licensed under the MIT License.

## Docker Commands

### Development with Docker
```bash
# Start all services
docker-compose up --build

# Start in background
docker-compose up -d

# View logs
docker-compose logs -f

# Stop all services
docker-compose down

# Rebuild specific service
docker-compose build backend

# Execute commands in container
docker-compose exec backend bash
```

### Docker Health Checks
All services include health checks:
- **Backend**: http://localhost:8080/actuator/health
- **Frontend**: http://localhost:3000/health
- **Database**: PostgreSQL connection check

## Support

For support and questions, please open an issue in the repository.

## Additional Resources

- **Docker Setup Guide**: See `DOCKER.md` in the project root for detailed Docker instructions
- **API Documentation**: Access Swagger UI at http://localhost:8080/swagger-ui.html
- **Frontend Documentation**: See `frontend/README.md` for frontend setup instructions
