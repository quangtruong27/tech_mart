# Tech Mart — Production-Grade E-Commerce RESTful Backend API

[![Java Version](https://img.shields.io/badge/Java-21-orange?style=for-the-badge&logo=openjdk)](https://openjdk.org/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5.14-green?style=for-the-badge&logo=springboot)](https://spring.io/projects/spring-boot)
[![Spring Security](https://img.shields.io/badge/Spring%20Security-6.x-blue?style=for-the-badge&logo=springsecurity)](https://spring.io/projects/spring-security)
[![Database](https://img.shields.io/badge/MySQL-8.0-blue?style=for-the-badge&logo=mysql)](https://www.mysql.com/)
[![Migrations](https://img.shields.io/badge/Flyway-10.x-red?style=for-the-badge&logo=flyway)](https://flywaydb.org/)
[![Build Tool](https://img.shields.io/badge/Gradle-8.x-lightgrey?style=for-the-badge&logo=gradle)](https://gradle.org/)
[![Testing](https://img.shields.io/badge/JUnit%205-Mockito-critical?style=for-the-badge&logo=junit5)](https://junit.org/junit5/)
[![Documentation](https://img.shields.io/badge/Swagger-OpenAPI%203-brightgreen?style=for-the-badge&logo=swagger)](https://swagger.io/)

**Tech Mart** is a high-performance, production-ready e-commerce RESTful API backend designed specifically for electronics and technology stores. Built on top of **Spring Boot 3.5.14** and **Java 21**, it utilizes enterprise-grade architecture patterns, stateless **JWT Authentication**, strict **Role-Based Access Control (RBAC)**, database migration version control, and comprehensive testing suites to deliver a highly secure, scalable, and maintainable backend service.

---

##  Table of Contents
1. [Project Overview](#-project-overview)
2. [Key Features](#-key-features)
3. [System Architecture](#-system-architecture)
4. [Database Design Overview](#-database-design-overview)
5. [Project Folder Structure](#-project-folder-structure)
6. [Technology Stack](#-technology-stack)
7. [Security Design](#-security-design)
8. [API Modules & Documentation](#-api-modules--documentation)
9. [Installation & Setup](#-installation--setup)
10. [Environment Variables](#-environment-variables)
11. [Running the Project](#-running-the-project)
12. [Running Tests](#-running-tests)
13. [Git Flow Strategy](#-git-flow-strategy)
14. [Project Statistics & Coverage](#-project-statistics--coverage)
15. [Future Roadmaps & Improvements](#-future-roadmaps--improvements)
16. [Author & Contact](#-author--contact)

---

##  Project Overview

The objective of **Tech Mart** is to simulate real-world e-commerce transactional workloads while maintaining absolute consistency, security, and quick response times.

* **Target Domain:** B2C e-commerce platform specializing in tech products (high-value catalog items, varying stock quantities, nested categories, and review aggregation).
* **Business Problems Solved:**
  * **Transactional Consistency:** Ensures that orders are only placed if inventory is available and successfully reserved, avoiding race conditions during checkout.
  * **Data Integrity:** Employs Flyway to manage schema version upgrades, preventing manual schema synchronization bugs in staging and production.
  * **Granular Security:** Restricts administrative configurations (product creation, category updates, role modifications) exclusively to certified administrators using method-level Spring Security.

---

##  Key Features

* **Authentication & Authorization:** Secure user login using stateless JSON Web Tokens (JWT) signed with HMAC-SHA256, supported by Token Introspection endpoints.
* **Granular RBAC:** Users are mapped to roles (`ADMIN`, `CUSTOMER`) which dictate access permissions to protected API endpoints.
* **Product Catalog:** Supports parent-child product relationships, categorizations, brand associations, status flags, and product image galleries.
* **Shopping Cart & Checkout:** Complete transactional cart flows, allowing customers to add, modify, and delete cart items before triggering order generation.
* **Order & Transaction Management:** Atomic creation of order and order items, with automated stock updates and state transition audits (e.g., `PENDING` $\rightarrow$ `PROCESSING` $\rightarrow$ `SHIPPED` $\rightarrow$ `DELIVERED`).
* **Payment Integration Mocking:** Dedicated payment records that tie directly to orders, logging payment methods, transaction references, and statuses.
* **Review System:** Allows verified buyers to write ratings and text reviews on products, promoting social proof and catalog feedback.
* **Global Exception Handling:** Clean REST structure with localized, readable response formats wrapping errors, fields validation, and internal exceptions.

---

##  System Architecture

Tech Mart adheres to a **Clean Layered Architecture** separation-of-concerns model.

```mermaid
graph TD
    Client[HTTP Client / Mobile App / Web Frontend]
    
    subgraph Spring Boot Container [Application Layer]
        subgraph Security [Security Filter Chain]
            JwtFilter[OAuth2 Resource Server JWT Decoder]
            AuthManager[Spring Security Authentication & RBAC]
        end
        
        subgraph ControllerLayer [Controller Layer]
            RestController[REST Controllers e.g. ProductController]
            GlobalHandler[Global Exception Handler @ControllerAdvice]
        end
        
        subgraph ServiceLayer [Service Layer]
            ServiceI[Service Interfaces]
            ServiceImpl[Service Implementations]
            DTOs[DTO Classes e.g. Request/Response]
            Mappers[MapStruct Mappers e.g. IProductMapper]
        end
        
        subgraph RepositoryLayer [Data Access Layer]
            Repo[Spring Data JPA Repositories]
            Hibernate[Hibernate ORM]
        end
    end
    
    subgraph DatabaseLayer [Persistence Layer]
        MySQL[(MySQL Database)]
        Flyway[Flyway Migrations]
    end
    
    Client -->|HTTP Requests with JWT| Security
    JwtFilter --> AuthManager
    AuthManager -->|Validated SecurityContext| RestController
    RestController -->|DTO Requests| ServiceI
    ServiceI --> ServiceImpl
    ServiceImpl -->|DTO Mapping| Mappers
    ServiceImpl -->|Queries & Updates| Repo
    Repo --> Hibernate
    Hibernate -->|SQL Queries / Hibernate Cache| MySQL
    Flyway -->|Applies Schema Migrations| MySQL
    GlobalHandler -.->|Catches Exceptions & returns ApiResponse| Client
    ServiceImpl -.->|Throws Custom AppException| GlobalHandler
```

### Architectural Highlights
1. **Decoupled Entities & DTOs:** MapStruct compiles extremely fast mappings between JPA Entities and REST Request/Response transfer objects, ensuring domain logic isn't leaked to the client.
2. **Transaction Isolation:** High-risk write services (e.g., Checkout, Cart checkout) use `@Transactional` annotations with appropriate rollback configurations to prevent partial database updates.
3. **Validation at Borders:** Incoming request schemas are validated immediately at the controller layer via `@Valid` and `jakarta.validation` constraints (e.g., `@NotBlank`, `@Min`, `@Email`).

---

##  Database Design Overview

The persistence schema is built in MySQL, with Flyway managing progressive migrations. The database features 13 tables designed with strict indexing and cascading constraint definitions.

### Entity Relationship Diagram (ERD)

```mermaid
erDiagram
    ROLE ||--o{ USER_ROLES : "assigned to"
    USER ||--o{ USER_ROLES : "has"
    USER ||--|| CART : "owns"
    USER ||--o{ ORDER : "places"
    USER ||--o{ REVIEW : "writes"
    
    BRAND ||--o{ PRODUCT : "manufactures"
    CATEGORY ||--o{ PRODUCT : "classifies"
    PRODUCT ||--o{ PRODUCT_IMAGE : "has"
    PRODUCT ||--o{ CART_ITEM : "added_to"
    PRODUCT ||--o{ ORDER_ITEM : "included_in"
    PRODUCT ||--o{ REVIEW : "receives"
    
    CART ||--o{ CART_ITEM : "contains"
    ORDER ||--o{ ORDER_ITEM : "contains"
    ORDER ||--|| PAYMENT : "has"

    ROLE {
        BIGINT id PK
        VARCHAR name UK "e.g., ADMIN, CUSTOMER"
        VARCHAR description
    }
    USER {
        BIGINT id PK
        VARCHAR email UK "Used as login identifier"
        VARCHAR password "BCrypt encoded hash"
        VARCHAR full_name
        VARCHAR phone
        VARCHAR address
        VARCHAR status "ACTIVE, INACTIVE, SUSPENDED"
        TIMESTAMP created_at
        TIMESTAMP updated_at
    }
    USER_ROLES {
        BIGINT user_id PK, FK
        BIGINT role_id PK, FK
    }
    BRAND {
        BIGINT id PK
        VARCHAR name UK
        TEXT description
        VARCHAR country
        TIMESTAMP created_at
        TIMESTAMP updated_at
    }
    CATEGORY {
        BIGINT id PK
        VARCHAR name UK
        TEXT description
        VARCHAR status "ACTIVE, INACTIVE"
        TIMESTAMP created_at
        TIMESTAMP updated_at
    }
    PRODUCT {
        BIGINT id PK
        VARCHAR name
        TEXT description
        DECIMAL price
        INT stock_quantity "Monitored during checkout"
        VARCHAR thumbnail_url
        BIGINT category_id FK
        BIGINT brand_id FK
        VARCHAR status "ACTIVE, INACTIVE"
        TIMESTAMP created_at
        TIMESTAMP updated_at
    }
    PRODUCT_IMAGE {
        BIGINT id PK
        VARCHAR image_url
        BIGINT product_id FK "Cascades on delete"
    }
    CART {
        BIGINT id PK
        BIGINT user_id FK, UK "1-to-1 relationship with User"
        TIMESTAMP created_at
        TIMESTAMP updated_at
    }
    CART_ITEM {
        BIGINT id PK
        BIGINT cart_id FK
        BIGINT product_id FK
        INT quantity
        DECIMAL price_at_time "Locks price when added"
    }
    ORDER {
        BIGINT id PK
        BIGINT user_id FK
        DECIMAL total_amount
        VARCHAR status "PENDING, PROCESSING, SHIPPED, DELIVERED, CANCELLED"
        VARCHAR shipping_address
        VARCHAR phone
        TIMESTAMP created_at
        TIMESTAMP updated_at
    }
    ORDER_ITEM {
        BIGINT id PK
        BIGINT order_id FK
        BIGINT product_id FK "Set to NULL if product deleted"
        INT quantity
        DECIMAL price_at_time "Unit price during checkout"
        DECIMAL subtotal
    }
    PAYMENT {
        BIGINT id PK
        BIGINT order_id FK, UK "1-to-1 relationship with Order"
        VARCHAR payment_method "COD, CREDIT_CARD, BANK_TRANSFER"
        VARCHAR payment_status "UNPAID, PAID, REFUNDED"
        DECIMAL amount
        VARCHAR transaction_id
        TIMESTAMP created_at
        TIMESTAMP updated_at
    }
    REVIEW {
        BIGINT id PK
        INT rating "1-5 integer scale"
        TEXT comment
        BIGINT user_id FK
        BIGINT product_id FK
        TIMESTAMP created_at
        TIMESTAMP updated_at
    }
```

>  **Entity Relationship Diagram Asset Placeholder:**
> *An high-definition ERD file exports to `/assets/database_erd.png`. Include this image directly inside production portfolios.*

---

## 📂 Project Folder Structure

The project code is organized strictly following standard Maven/Gradle project specifications:

```text
techmart/
├── .github/
│   └── pull_request_template.md
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/
│   │   │       └── quangtruong/
│   │   │           └── techmart/
│   │   │               ├── config/
│   │   │               │   └── SecurityConfig.java            # Spring Security configuration (JWT, RBAC)
│   │   │               ├── controller/
│   │   │               │   ├── AuthenticationController.java  # JWT Login and Introspect API
│   │   │               │   ├── BrandController.java           # Brand Management API
│   │   │               │   ├── CartController.java            # Shopping Cart API
│   │   │               │   ├── CategoryController.java        # Category Management API
│   │   │               │   ├── OrderController.java           # Order Processing API
│   │   │               │   ├── PaymentController.java         # Payment Transaction API
│   │   │               │   ├── ProductController.java         # Product Catalog API
│   │   │               │   ├── ReviewController.java          # Product Review API
│   │   │               │   ├── RoleController.java            # Role Management API
│   │   │               │   └── UserController.java            # User Profile and Signup API
│   │   │               ├── dto/
│   │   │               │   ├── ApiResponse.java               # Standard API response wrapper
│   │   │               │   ├── PageCustom.java                # Pagination helper
│   │   │               │   ├── PageResponse.java              # Standard paginated response wrapping
│   │   │               │   ├── authenticate/                  # Auth Request/Response DTOs
│   │   │               │   ├── brand/                         # Brand management DTOs
│   │   │               │   ├── cart/                          # Cart request schemas
│   │   │               │   ├── category/                      # Category request schemas
│   │   │               │   ├── introspect/                    # Token Introspection structures
│   │   │               │   ├── order/                         # Checkout DTO mappings
│   │   │               │   ├── payment/                       # Payments tracking DTOs
│   │   │               │   ├── product/                       # Catalog query DTOs
│   │   │               │   ├── review/                        # User rating DTO schemas
│   │   │               │   ├── role/                          # Role configuration payloads
│   │   │               │   └── user/                          # User creation & profile update payloads
│   │   │               ├── entity/                            # JPA Model representations
│   │   │               │   ├── Brand.java
│   │   │               │   ├── Cart.java
│   │   │               │   ├── CartItem.java
│   │   │               │   ├── Category.java
│   │   │               │   ├── Order.java
│   │   │               │   ├── OrderItem.java
│   │   │               │   ├── Payment.java
│   │   │               │   ├── Product.java
│   │   │               │   ├── ProductImage.java
│   │   │               │   ├── Review.java
│   │   │               │   ├── Role.java
│   │   │               │   └── User.java
│   │   │               ├── exception/                         # Global Exception handling infrastructure
│   │   │               │   ├── AppException.java              # Generic custom exception wrapper
│   │   │               │   ├── ErrorCode.java                 # Centralized mapping for Error codes
│   │   │               │   └── GlobalHandleException.java     # @ControllerAdvice interceptor
│   │   │               ├── mapper/                            # MapStruct entity DTO interfaces
│   │   │               │   ├── IBrandMapper.java
│   │   │               │   ├── ICartMapper.java
│   │   │               │   ├── ICategoryMapper.java
│   │   │               │   ├── IOrderMapper.java
│   │   │               │   ├── IPaymentMapper.java
│   │   │               │   ├── IProductMapper.java
│   │   │               │   ├── IReviewMapper.java
│   │   │               │   └── IUserMapper.java
│   │   │               ├── repository/                        # Spring Data JPA interfaces
│   │   │               │   ├── IBrandRepository.java
│   │   │               │   ├── ICartItemRepository.java
│   │   │               │   ├── ICartRepository.java
│   │   │               │   ├── ICategoryRepository.java
│   │   │               │   ├── IOrderRepository.java
│   │   │               │   ├── IPaymentRepository.java
│   │   │               │   ├── IProductRepository.java
│   │   │               │   ├── IReviewRepository.java
│   │   │               │   ├── IRoleMapper.java               # Custom repo mapper helper
│   │   │               │   ├── IRoleRepository.java
│   │   │               │   └── UserRepository.java
│   │   │               └── service/                           # Business logic layer
│   │   │                   ├── IAuthenticationService.java
│   │   │                   ├── IBrandService.java
│   │   │                   ├── ICartService.java
│   │   │                   ├── ICategoryService.java
│   │   │                   ├── IOrderService.java
│   │   │                   ├── IPaymentService.java
│   │   │                   ├── IProductService.java
│   │   │                   ├── IReviewService.java
│   │   │                   ├── IRoleService.java
│   │   │                   ├── IUserService.java
│   │   │                   └── impl/                          # Logic implementations
│   │   │                       ├── AuthenticationService.java
│   │   │                       ├── BrandService.java
│   │   │                       ├── CartService.java
│   │   │                       ├── CategoryService.java
│   │   │                       ├── OrderService.java
│   │   │                       ├── PaymentService.java
│   │   │                       ├── ProductService.java
│   │   │                       ├── ReviewService.java
│   │   │                       ├── RoleService.java
│   │   │                       └── UserService.java
│   │   └── resources/
│   │       ├── application.properties                         # Core app configurations
│   │       └── db/
│   │           └── migration/                                 # Flyway schema version migrations
│   │               ├── V1.0.1__init_database.sql              # Table creation scripts
│   │               └── V1.0.2__seed_data.sql                  # Initial default data (Roles, Admin)
│   └── test/                                                  # Automated Test Suite (20 Test Files)
│       └── java/
│           └── com/
│               └── quangtruong/
│                   └── techmart/
│                       ├── TechmartApplicationTests.java
│                       ├── controller/                        # Controller testing (MockMvc)
│                       │   ├── AuthenticationControllerTest.java
│                       │   ├── BrandControllerTest.java
│                       │   ├── CartControllerTest.java
│                       │   ├── CategoryControllerTest.java
│                       │   ├── OrderControllerTest.java
│                       │   ├── PaymentControllerTest.java
│                       │   ├── ProductControllerTest.java
│                       │   ├── ReviewControllerTest.java
│                       │   ├── RoleControllerTest.java
│                       │   └── UserControllerTest.java
│                       └── service/                           # Service testing (Mockito unit tests)
│                           ├── AuthenticationServiceTest.java
│                           ├── BrandServiceTest.java
│                           ├── CartServiceTest.java
│                           ├── CategoryServiceTest.java
│                           ├── OrderServiceTest.java
│                           ├── PaymentServiceTest.java
│                           ├── ProductServiceTest.java
│                           ├── ReviewServiceTest.java
│                           ├── RoleServiceTest.java
│                           └── UserServiceTest.java
```

---

## 🛠️ Technology Stack

| Technology | Version | Purpose & Justification |
| :--- | :--- | :--- |
| **Java** | `21` | Utilizes modern language features (Pattern Matching, Records, Sequenced Collections) and virtual thread capabilities. |
| **Spring Boot** | `3.5.14` | The foundational framework offering automated configuration, embedded Tomcat servers, and simple bean management. |
| **Spring Security** | `6.x` | Coordinates the filter chains enforcing access controls, token decoding, and method-level security mappings. |
| **JSON Web Token (JWT)**| `Nimbus JOSE` | Stateless, cryptographic identity propagation tool avoiding overhead associated with HTTP Session state storage. |
| **Spring Data JPA** | `Spring Boot Starter` | Cuts down boilerplate DAO logic by implementing custom CRUD operations dynamically out of method signatures. |
| **Hibernate** | `6.x` | The JPA Provider that orchestrates caching, dirty checking, lazy loading, and translation to MySQL dialect. |
| **MySQL** | `8.0` | Production-grade relational database guaranteeing ACID transaction properties and fast indexes. |
| **Flyway** | `10.x` | Schema version manager enabling continuous deployment integration and repeatable DB setups. |
| **MapStruct** | `1.5.5.Final` | Fast, compile-time bean mapper avoiding expensive reflection lookups during DTO conversion. |
| **Lombok** | `1.18.x` | Compilation-time AST modifier that injects boilerplate getters, setters, and builder configurations. |
| **Gradle** | `8.x` | High-speed, cached build automation tool with clean dependency resolution scripts. |
| **JUnit 5 / Mockito** | `JUnit 5.x` | Unit testing frameworks ensuring service logic functions correctly in isolation from database engines. |
| **Spring Security Test**| `6.x` | Provides mock security contexts during controller request mapping test suites. |

---

##  Project Statistics

| Metric | Value |
|----------|----------|
| Business Modules | 10+ |
| REST APIs | 30+ |
| Database Tables | 13+ |
| Service Test Classes | 10+ |
| Authentication | JWT |
| Authorization | RBAC |
| Database Migration | Flyway |
| Architecture | Layered Architecture |

---

##  Test Coverage

Covered Services:

- Authentication Service
- User Service
- Role Service
- Brand Service
- Category Service
- Product Service
- Cart Service
- Order Service
- Payment Service
- Review Service

Testing Stack:

- JUnit 5
- Mockito
- Spring Boot Test

---

##  Development Workflow

This project follows Git Flow principles.

### Branch Strategy

- main
- develop
- feature/auth
- feature/user
- feature/role
- feature/brand
- feature/category
- feature/product
- feature/cart
- feature/order
- feature/payment
- feature/review
- feature/test-service

### Development Process

1. Create feature branch
2. Implement functionality
3. Write unit tests
4. Create Pull Request
5. Merge into develop
6. Release to main

---
##  Security Design

Security is implemented natively using **Spring Security** and JWTs to preserve statelessness.

```
Incoming Request  ──>  [SecurityFilterChain]
                             │
                      [JWT Authentication Filter]
                             │  (Validate Token Signature & Expiry)
                             ▼
                      [SecurityContextHolder]  ──>  @PreAuthorize("hasRole('ADMIN')")
```

### Authentication Protocol
1. **Login Payload:** The client triggers `POST /api/auth/login` supplying email and password.
2. **Hash Authentication:** The system extracts the user record, uses `BCryptPasswordEncoder` to match hashes, and generates a signed JWT payload.
3. **Payload Structure:** The JWT contains standard claims (`sub` = email, `iss` = techmart) and custom authority lists compiled from the user's roles.
4. **Introspection:** The client can query `POST /api/auth/introspect` to check token validity dynamically.

### Authorization Protocol (RBAC)
* **API Protection:** Endpoints are locked down by default via:
  ```java
  @EnableMethodSecurity
  ```
* **Method Annotations:** Controller handlers use `@PreAuthorize` tags to assert role requirements:
  ```java
  @PreAuthorize("hasAuthority('ADMIN')")
  @PostMapping
  public ResponseEntity<ApiResponse<ProductResponse>> createProduct(...) { ... }
  ```
* **Password Hashing:** Passwords are never stored in plain-text. The system applies standard BCrypt hashing (strength = 10) during user registration.

---

## api-modules--documentation

###  Authentication Module (`/api/auth`)
| HTTP Method | API Endpoint | Access Level | Description |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/auth/login` | Public | Validates credentials, issues JWT token |
| `POST` | `/api/auth/introspect` | Public | Validates JWT token signature and expiry |

### 👤 User Module (`/api/users`)
| HTTP Method | API Endpoint | Access Level | Description |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/users` | Public | Sign up a new customer account |
| `GET` | `/api/users` | `ADMIN` | Get paginated list of all users |
| `GET` | `/api/users/{id}` | `ADMIN`, `Owner` | Retrieve specific user profile details |
| `PUT` | `/api/users/{id}` | `ADMIN`, `Owner` | Update profile information |
| `DELETE` | `/api/users/{id}` | `ADMIN` | Deactivate/Soft-delete user account |

###  Product & Category Modules (`/api/products`, `/api/categories`, `/api/brands`)
| HTTP Method | API Endpoint | Access Level | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/products` | Public | Retrieve paginated products with filter and search |
| `GET` | `/api/products/{id}`| Public | Get details of a single product |
| `POST` | `/api/products` | `ADMIN` | Create a new tech product listing |
| `PUT` | `/api/products/{id}`| `ADMIN` | Modify product info and quantity |
| `DELETE` | `/api/products/{id}`| `ADMIN` | Remove product (sets status to INACTIVE) |
| `POST` | `/api/categories` | `ADMIN` | Create a new product category |
| `POST` | `/api/brands` | `ADMIN` | Register a manufacturing brand |

### 🛒 Cart & Order Modules (`/api/carts`, `/api/orders`)
| HTTP Method | API Endpoint | Access Level | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/carts` | `CUSTOMER` | View current logged-in customer's cart |
| `POST` | `/api/carts/items` | `CUSTOMER` | Add items to cart or increment quantity |
| `DELETE` | `/api/carts/items/{id}`| `CUSTOMER` | Delete item from shopping cart |
| `POST` | `/api/orders` | `CUSTOMER` | Checkout cart items and place order |
| `GET` | `/api/orders/{id}` | `CUSTOMER`, `ADMIN`| View details of order |
| `PUT` | `/api/orders/{id}/status`| `ADMIN` | Update order state (e.g. PROCESSING, DELIVERED) |

###  Payments & Reviews (`/api/payments`, `/api/reviews`)
| HTTP Method | API Endpoint | Access Level | Description |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/payments` | `CUSTOMER` | Process order payments (Simulated) |
| `POST` | `/api/reviews` | `CUSTOMER` | Add verified review / rating score to product |
| `GET` | `/api/reviews/product/{id}`| Public | View reviews for specific product |

>  **Swagger Documentation Interface Placeholder:**
> *An OpenAPI interface is exposed at: `http://localhost:8080/swagger-ui/index.html`. Insert screenshot here in deployment `/assets/swagger_ui.png`*

---

##  Installation & Setup

### Prerequisites
* **JDK:** Version 21 installed. Check with: `java -version`.
* **Database:** MySQL Server running (local or dockerized instance).
* **Build Tool:** Gradle (wrapper script included in root).

### Step-by-Step Setup
1. **Clone the Repository:**
   ```bash
   git clone https://github.com/yourusername/techmart.git
   cd techmart
   ```

2. **Database Setup:**
   * Log into your local MySQL server and create a database schema named `tech_mart`:
     ```sql
     CREATE DATABASE tech_mart CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
     ```

3. **Configure Settings:**
   * Edit `/src/main/resources/application.properties` with your MySQL root username and password, or pass them as environment variables (Recommended).

---

##  Environment Variables

The project parameters can be overridden using environment variables:

| Variable Name | Default Value | Description |
| :--- | :--- | :--- |
| `SPRING_DATASOURCE_URL` | `jdbc:mysql://localhost:3306/tech_mart` | Connection URL for MySQL |
| `SPRING_DATASOURCE_USERNAME`| `root` | Database user account name |
| `SPRING_DATASOURCE_PASSWORD`| `your_database_password` | Password matching DB user |
| `JWT_SIGNERKEY` | `your_jwt_secret_key` | HMAC-SHA256 signature private key |
| `SERVER_PORT` | `8080` | Application container port |

---

##  Running the Project

### Running Locally with Gradle Wrapper
Run the boot app task in your terminal:
```bash
./gradlew bootRun
```
Upon startup:
* **Flyway** automatically runs migrations located in `src/main/resources/db/migration` to configure database tables.
* Default seed data is loaded (refer to `V1.0.2__seed_data.sql`), creating:
  * **Admin Account:** `admin@coretech.com` / `adminpassword`
  * **Roles:** `ADMIN`, `CUSTOMER`

---

##  Running Tests

Tech Mart has **Comprehensive unit tests using JUnit 5 and Mockito** focusing heavily on mocking repository transactions and asserting HTTP behaviors.

### Run Full Test Suite
Invoke the test task using gradle:
```bash
./gradlew test
```

### Viewing Test Results
After running the tests, a visual HTML report is generated. You can inspect it by opening:
```text
techmart/build/reports/tests/test/index.html
```

---

##  Git Flow Strategy

Development in Tech Mart follows a structured **Git Flow** branching model, ensuring team alignment and clean code reviews:

```mermaid
gitGraph
    commit id: "Initial Commit"
    branch develop
    checkout develop
    commit id: "Skeleton Configuration"
    branch feature/auth
    checkout feature/auth
    commit id: "JWT & Security Filters"
    commit id: "Auth Integration Tests"
    checkout develop
    merge feature/auth
    branch feature/products
    checkout feature/products
    commit id: "Product & Categories JPA"
    commit id: "Product Controller Tests"
    checkout develop
    merge feature/products
    checkout main
    merge develop tag: "v1.0.0"
```

* **`main`:** Stores production-ready releases. Direct pushes are protected.
* **`develop`:** Integration branch where features are compiled before staging.
* **`feature/*`:** Developer sandboxes created for specific functionalities. Merged back to `develop` exclusively through Reviewed Pull Requests (PRs).

---

##  Project Statistics & Coverage

* **Service Unit Tests:** 10 test classes mapping 1-to-1 with system services, mocking dependencies using `Mockito` to isolate domain computations.
* **Controller Integration Tests:** 10 integration test classes using Spring MockMvc to simulate HTTP actions, authenticate mock JWT sessions, and assert response JSON payload properties.
* **Database migrations:** 2 Flyway versioned SQL scripts.
* **Mapping Accuracy:** MapStruct compiles mappings cleanly, resulting in **zero** runtime reflection warnings.

---

##  Future Roadmaps & Improvements

To scale Tech Mart into a distributed cloud backend system, the following updates are planned:
1. **Redis Caching Layer:** Integrate Redis cache for product search query paging and static brand/category lookups to drop MySQL read constraints.
2. **Message Broker Integration:** Implement Kafka/RabbitMQ channels to execute async task workflows (e.g. triggering shipping notifications, transaction receipt emailing, and inventory decrementing).
3. **Containerization:** Write a multi-stage `Dockerfile` and `docker-compose.yml` defining MySQL and Spring Boot services for one-click staging setup.
4. **Elasticsearch Product Engine:** Offload full-text catalog queries from MySQL to Elasticsearch.

---

##  Author & Contact

**Quang Truong**  
*Java Backend Developer*
* **GitHub:** [@quangtruong27](https://github.com/quangtruong27)
* **Email:** [quangtruong.contact@example.com](mailto:quangtruong.contact@example.com)
* **LinkedIn:** [linkedin.com/in/quangtruong-developer](https://linkedin.com)
* *Feel free to connect or drop inquiries regarding backend development internships/freshman positions!*
