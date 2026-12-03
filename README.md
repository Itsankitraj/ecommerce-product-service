# E-Commerce Product Service

A production-ready RESTful API for managing an e-commerce product catalog with JWT-based authentication, role-based access control, and advanced querying capabilities.

## Tech Stack

| Technology | Purpose |
|---|---|
| Java 17 | Programming Language |
| Spring Boot 3.2.x | Application Framework |
| Spring Security | Authentication & Authorization |
| JWT (JSON Web Tokens) | Stateless Authentication |
| Spring Data JPA | Data Access Layer |
| PostgreSQL | Production Database |
| H2 Database | Development/Testing Database |
| Flyway | Database Migrations |
| MapStruct | Object Mapping (DTO ↔ Entity) |
| Spring Cache | Caching Layer |
| SpringDoc OpenAPI | API Documentation (Swagger UI) |
| Lombok | Boilerplate Reduction |
| Docker | Containerization |
| JUnit 5 + Mockito | Testing |

## Architecture

```
┌──────────────┐     ┌──────────────┐     ┌──────────────┐     ┌──────────────┐
│   Client     │────▶│  Controller  │────▶│   Service    │────▶│  Repository  │
│  (REST API)  │◀────│    Layer     │◀────│    Layer     │◀────│    Layer     │
└──────────────┘     └──────────────┘     └──────────────┘     └──────────────┘
                            │                    │                      │
                     ┌──────┴──────┐      ┌──────┴──────┐       ┌──────┴──────┐
                     │  JWT Filter │      │   MapStruct │       │  JPA/Flyway │
                     │  Security   │      │   Caching   │       │  PostgreSQL │
                     └─────────────┘      └─────────────┘       └─────────────┘
```

## Project Structure

```
src/main/java/com/example/ecommerceproductservice/
├── EcommerceProductServiceApplication.java
├── config/
│   ├── AuditConfig.java          # JPA Auditing configuration
│   ├── CacheConfig.java          # Spring Cache configuration
│   └── SwaggerConfig.java        # OpenAPI/Swagger configuration
├── controller/
│   ├── AuthController.java       # Authentication endpoints
│   ├── ProductController.java    # Product CRUD endpoints
│   └── CategoryController.java   # Category CRUD endpoints
├── dto/
│   ├── request/                  # Incoming request DTOs
│   └── response/                 # Outgoing response DTOs
├── entity/
│   ├── Product.java              # Product JPA entity
│   ├── Category.java             # Category JPA entity
│   ├── User.java                 # User JPA entity
│   └── Role.java                 # User role enum
├── exception/                    # Custom exceptions + global handler
├── mapper/                       # MapStruct mappers
├── repository/                   # Spring Data JPA repositories
├── security/                     # JWT + Spring Security config
└── service/                      # Business logic layer
```

## API Endpoints

### Authentication
| Method | Endpoint | Description | Auth |
|--------|----------|-------------|------|
| POST | `/api/auth/register` | Register new user | Public |
| POST | `/api/auth/login` | Login & get JWT | Public |

### Products
| Method | Endpoint | Description | Auth |
|--------|----------|-------------|------|
| GET | `/api/products` | List products (paginated, filterable) | Public |
| GET | `/api/products/{id}` | Get product by ID | Public |
| POST | `/api/products` | Create product | ADMIN |
| PUT | `/api/products/{id}` | Update product | ADMIN |
| DELETE | `/api/products/{id}` | Delete product | ADMIN |
| PATCH | `/api/products/{id}/stock` | Update stock quantity | ADMIN |

### Categories
| Method | Endpoint | Description | Auth |
|--------|----------|-------------|------|
| GET | `/api/categories` | List all categories | Public |
| GET | `/api/categories/{id}` | Get category by ID | Public |
| GET | `/api/categories/slug/{slug}` | Get category by slug | Public |
| POST | `/api/categories` | Create category | ADMIN |
| PUT | `/api/categories/{id}` | Update category | ADMIN |
| DELETE | `/api/categories/{id}` | Delete category | ADMIN |

## Getting Started

### Prerequisites
- Java 17+
- Maven 3.8+
- Docker & Docker Compose (optional, for PostgreSQL)

### Run with H2 (Development)
```bash
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

### Run with Docker Compose (PostgreSQL)
```bash
docker-compose up -d
mvn spring-boot:run -Dspring-boot.run.profiles=prod
```

### Access
- **Application**: http://localhost:8080
- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **H2 Console** (dev): http://localhost:8080/h2-console

## Sample API Requests

### Register a User
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "admin",
    "email": "admin@shop.com",
    "password": "Admin@123"
  }'
```

### Login
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "admin",
    "password": "Admin@123"
  }'
```

### Create Product (with JWT)
```bash
curl -X POST http://localhost:8080/api/products \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <your-jwt-token>" \
  -d '{
    "name": "Mechanical Keyboard",
    "description": "RGB mechanical gaming keyboard",
    "price": 89.99,
    "sku": "KB-RGB-001",
    "stockQuantity": 200,
    "categoryId": 1
  }'
```

### Search Products with Filters
```bash
curl "http://localhost:8080/api/products?search=keyboard&minPrice=50&maxPrice=150&page=0&size=10&sortBy=price&sortDir=asc"
```

## Security

- Passwords are hashed with BCrypt
- JWT tokens expire after 24 hours
- Role-based access: `USER` (read-only) and `ADMIN` (full access)
- CSRF disabled for stateless API
- CORS configured for cross-origin requests

## Testing

```bash
# Run all tests
mvn test

# Run only unit tests
mvn test -Dtest="*Test"

# Run only integration tests
mvn test -Dtest="*IntegrationTest"
```

## License

This project is open source and available under the [MIT License](LICENSE).
