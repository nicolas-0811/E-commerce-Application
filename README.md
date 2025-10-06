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

### Environment Configuration

### Quick Setup with Custom Credentials

1. **Create your environment file:**
   ```bash
   cp docker.env.template .env
   ```

2. **Edit the `.env` file** to customize your settings:
   ```bash
   # Database Configuration
   POSTGRES_DB=ecommerce_db
   POSTGRES_USER=postgres
   POSTGRES_PASSWORD=your_secure_password_here
   
   # Backend Configuration
   SPRING_PROFILES_ACTIVE=docker
   SPRING_DATASOURCE_URL=jdbc:postgresql://postgres:5432/ecommerce_db
   SPRING_DATASOURCE_USERNAME=postgres
   SPRING_DATASOURCE_PASSWORD=your_secure_password_here
   SPRING_SECURITY_JWT_SECRET=your_jwt_secret_key_here
   SPRING_SECURITY_JWT_EXPIRATION=86400000
   
   # Server Configuration
   SERVER_PORT=8080
   ```

3. **Start the application:**
   ```bash
   docker-compose up --build
   ```
   

4. **Access the application**
   
   **Frontend**
   
   http://localhost:3000
   
   **Backend API**
   
   http://localhost:8080
   
   **API Docs (Swagger)**
   
   http://localhost:8080/swagger-ui.html

### Security Notes
- **Change the default passwords** for production use
- **Generate a strong JWT secret** (at least 64 characters)
- **Keep your `.env` file secure** and never commit it to version control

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
