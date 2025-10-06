# **E-commerce Application**

A full-stack e-commerce platform built with modern web technologies, featuring user authentication, product management, shopping cart functionality, and order processing.

## **Overview**

- This application provides a complete e-commerce solution with the following features:

- User Management: Registration, authentication, and profile management

- Product Catalog: Browse, search, and filter products with pagination

- Shopping Cart: Add products, manage quantities, and persist cart state

- Order Processing: Create orders, track status, and view order history

- Admin Panel: Manage users, products, and orders (admin users only)

## **Technology Stack**

- Backend: Spring Boot 3.2.0 (Java 17), PostgreSQL, JWT Authentication

- Frontend: React 18 (TypeScript), Material UI, Redux Toolkit

- Database: PostgreSQL with JPA/Hibernate

- Security: Spring Security with JWT tokens

- Deployment: Docker & Docker Compose


## **Quick Start**

The easiest way to get started is using Docker.

```
# 1️⃣ Clone the repository
git clone https://github.com/yourusername/e-commerce-application.git
cd e-commerce-application

# 2️⃣ Start all services
docker-compose up --build

# 3️⃣ Access the application
# Frontend
http://localhost:3000
# Backend API
http://localhost:8080
# API Docs (Swagger)
http://localhost:8080/swagger-ui.html
```
Should this process fail, refer to the backend documentation in which the database and environmental variables setup is described in detail.

## **Project Structure**

**e-commerce-application/**

**backend** — Spring Boot REST API with PostgreSQL

**frontend** — React TypeScript application with Material-UI

**docker-compose.yml** — Multi-container setup for development

**DOCKER.md** — Detailed Docker setup instructions

**README.md** — Project overview and setup guide

## **Documentation**

- Backend Documentation: API endpoints, database setup, and backend architecture

- Frontend Documentation: UI components, state management, and routing

- Docker Setup Guide: Complete Docker configuration and deployment steps

## **Features**

### **Customer Features**

- Register and authenticate users
  
- Browse, search, and filter products
  
- Add, update, and remove items from the shopping cart
  
- Create and track orders
  
- View past order history

### **Admin Features**

- Manage users, products, and orders
  
- Update product inventory
  
- Change and process order status
  
- Access admin dashboard for data management

## **Contributing**

- Fork the repository
  
- Create a new feature branch
  
- Implement your changes
  
- Add tests for new functionality
  
- Submit a pull request

## **License**

This project is licensed under the MIT License.
