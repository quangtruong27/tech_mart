Tech Mart

![Java](https://img.shields.io/badge/Java-21-E76F25?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5.14-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)
![Gradle](https://img.shields.io/badge/Gradle-Build-02303A?style=for-the-badge&logo=gradle&logoColor=white)
![MySQL](https://img.shields.io/badge/MySQL-8.0-4479A1?style=for-the-badge&logo=mysql&logoColor=white)
![Flyway](https://img.shields.io/badge/Flyway-Migration-CC0200?style=for-the-badge&logo=flyway&logoColor=white)
![Spring Security](https://img.shields.io/badge/Spring%20Security-JWT%20RBAC-6DB33F?style=for-the-badge&logo=springsecurity&logoColor=white)


Overview

Tech Mart is a RESTful backend API for an e-commerce application focused on electronics and technology products.

The project provides APIs for authentication, user management, product management, shopping carts, orders, payments, reviews, and role-based authorization.

Features

Authentication & Authorization

User authentication with JWT

Password hashing with BCrypt

Role-based authorization

User management

Role management

Product Management

Product CRUD

Brand management

Category management

Product image management

Product search

Product filtering

Sorting

Pagination

Product stock management

Shopping Cart

View cart

Add products to cart

Update product quantity

Remove cart items

Clear cart

Order Management

Create orders from shopping cart

Order item management

Product stock validation

Stock deduction during order creation

Order status management

Transaction management with @Transactional

Payment

Payment information associated with orders

Payment method management

Payment status management

The project manages payment records and payment status. It does not integrate with an external payment gateway.

Product Review

Create reviews

Update reviews

Delete reviews

Retrieve product reviews

Product rating

Common

DTO pattern

MapStruct

Bean Validation

Global exception handling

Pagination and sorting

Unit testing

Controller testing

Technology Stack

Technology

Usage

Java 21

Programming language

Spring Boot 3.5.14

Backend framework

Spring Web

REST API

Spring Data JPA

Data access

Hibernate

ORM

Spring Security

Authentication & authorization

JWT

Authentication

BCrypt

Password hashing

MySQL

Database

Flyway

Database migration

MapStruct

DTO mapping

Lombok

Reduce boilerplate

Gradle

Build tool

JUnit 5

Testing

Mockito

Unit testing

MockMvc

Controller testing

Architecture

The project follows a layered architecture:

Client
│
▼
Controller
│
▼
Service
│
├── Mapper
│
▼
Repository
│
▼
Entity
│
▼
MySQL

Project Structure

src/
├── main/
│   ├── java/
│   │   └── com/quangtruong/techmart/
│   │       ├── config/
│   │       ├── controller/
│   │       ├── dto/
│   │       ├── entity/
│   │       ├── exception/
│   │       ├── mapper/
│   │       ├── repository/
│   │       └── service/
│   │           └── impl/
│   │
│   └── resources/
│       ├── application.properties
│       └── db/
│           └── migration/
│               ├── V1.0.1__init_database.sql
│               └── V1.0.2__seed_data.sql
│
└── test/
└── java/

Main Entities

User
├── Role
├── Cart
├── Order
└── Review

Brand
└── Product

Category
└── Product

Product
├── ProductImage
├── CartItem
├── OrderItem
└── Review

Cart
└── CartItem

Order
├── OrderItem
└── Payment

Database

Tech Mart uses MySQL as the relational database.

Database schema changes are managed using Flyway.

Migration files:

src/main/resources/db/migration/
├── V1.0.1__init_database.sql
└── V1.0.2__seed_data.sql

The migrations create the database schema and insert initial application data.

API Modules

Module

Base Endpoint

Authentication

/api/auth

Users

/api/users

Roles

/api/roles

Brands

/api/brands

Categories

/api/categories

Products

/api/products

Cart

/api/cart

Orders

/api/orders

Payments

/api/payments

Reviews

/api/reviews

Security

The application uses Spring Security with JWT-based authentication.

Authentication flow:

Login
│
▼
Validate Credentials
│
▼
Generate JWT
│
▼
Client
│
▼
Protected API Request
│
▼
JWT Validation

Passwords are hashed using BCrypt.

Role-based authorization is used to restrict access to protected endpoints.

Validation & Exception Handling

The application uses Jakarta Bean Validation for validating request data.

Examples include:

@NotBlank
@NotNull
@Email
@Size
@Min
@Max

Custom exceptions and a global exception handler are used to provide consistent error responses.

Transaction Management

The project uses Spring @Transactional for operations that involve multiple related database changes.

For example, order creation handles:

Cart
↓
Validate Products
↓
Check Stock
↓
Deduct Stock
↓
Create Order Items
↓
Calculate Total
↓
Create Order
↓
Clear Cart

This keeps the related database operations within a transactional service operation.

Pagination, Filtering & Sorting

Product APIs support:

Pagination

Sorting

Filtering

Searching

The implementation uses Spring Data JPA pagination mechanisms such as:

Pageable
PageRequest
Sort

Testing

The project includes tests for controller and service layers.

Testing technologies:

JUnit 5

Mockito

Spring MockMvc

Spring Security Test

Tested modules include:

Authentication

User

Role

Brand

Category

Product

Cart

Order

Payment

Review

Run tests:

./gradlew test

Installation

Requirements

JDK 21

MySQL 8.x

Git

Clone Repository

git clone https://github.com/quangtruong27/tech_mart.git
cd tech_mart

Create Database

CREATE DATABASE tech_mart;

Configure Database

Update the database configuration in:

src/main/resources/application.properties

Use your local MySQL username and password.

For security, do not commit real passwords or JWT signing keys to the repository.

Run Application

macOS / Linux:

./gradlew bootRun

Windows:

gradlew.bat bootRun

Flyway will automatically execute the database migrations when the application starts.

Git Workflow

The project follows a Git Flow-style workflow:

feature/*
│
▼
develop
│
▼
main

Feature branches are used for individual modules, for example:

feature/product
feature/cart
feature/order
feature/payment
feature/user
feature/brand
feature/category

Future Improvements

External payment gateway integration

OpenAPI / Swagger documentation

Docker support

CI/CD pipeline

Improved inventory concurrency control

More integration tests

Caching