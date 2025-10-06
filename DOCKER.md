# Docker Setup for E-commerce Application

This document provides instructions for containerizing and running the e-commerce application using Docker.

## Overview

The application consists of three main services:
- **Frontend**: React application served by Nginx
- **Backend**: Spring Boot REST API
- **Database**: PostgreSQL database

## Prerequisites

- Docker (version 20.10 or higher)
- Docker Compose (version 2.0 or higher)

## Quick Start

1. **Clone and navigate to the project directory**
   ```bash
   cd e-commerce-application
   ```

2. **Configure environment variables (optional)**
   ```bash
   # Copy the template and customize if needed
   cp docker.env.template .env
   
   # Edit .env file to change default credentials
   # Default development credentials are already configured
   ```

3. **Build and start all services**
   ```bash
   docker-compose up --build
   ```

4. **Access the application**
   - Frontend: http://localhost:3000
   - Backend API: http://localhost:8080
   - Swagger UI: http://localhost:8080/swagger-ui.html
   - Database: localhost:5432

## Services

### Frontend (React + Nginx)
- **Port**: 3000 (mapped to container port 80)
- **Container**: `ecommerce-frontend`
- **Features**:
  - Multi-stage build for optimized production image
  - Nginx with custom configuration
  - API proxy to backend service
  - Security headers and gzip compression
  - Health checks

### Backend (Spring Boot)
- **Port**: 8080
- **Container**: `ecommerce-backend`
- **Features**:
  - Multi-stage Maven build with Eclipse Temurin JDK
  - Java 17 runtime with Alpine Linux
  - Non-root user for security
  - Health checks and monitoring endpoints
  - Database migrations with Flyway

### Database (PostgreSQL)
- **Port**: 5432
- **Container**: `ecommerce-postgres`
- **Features**:
  - PostgreSQL 15 with Alpine Linux
  - Persistent data storage
  - Database initialization scripts
  - Health checks

## Docker Commands

### Build and Run
```bash
# Build and start all services
docker-compose up --build

# Start services in background
docker-compose up -d

# View logs
docker-compose logs -f

# View logs for specific service
docker-compose logs -f backend
```

### Development
```bash
# Rebuild specific service
docker-compose build backend

# Restart specific service
docker-compose restart backend

# Execute commands in running container
docker-compose exec backend bash
docker-compose exec postgres psql -U postgres -d ecommerce_db
```

### Maintenance
```bash
# Stop all services
docker-compose down

# Stop and remove volumes (WARNING: This will delete database data)
docker-compose down -v

# Remove all containers and images
docker-compose down --rmi all

# Clean up unused resources
docker system prune -a
```

## Environment Configuration

### Environment Variables
The application uses environment variables for configuration. You can customize these by creating a `.env` file:

1. **Copy the template:**
   ```bash
   cp docker.env.template .env
   ```

2. **Edit the `.env` file** to customize credentials:
   ```bash
   # Database Configuration
   POSTGRES_DB=ecommerce_db
   POSTGRES_USER=postgres
   POSTGRES_PASSWORD=your_custom_password
   
   # Backend Configuration
   SPRING_DATASOURCE_PASSWORD=your_custom_password
   SPRING_SECURITY_JWT_SECRET=your_custom_jwt_secret
   ```

### Default Development Credentials
If no `.env` file is provided, the following defaults are used:

- **Database name**: `ecommerce_db`
- **Username**: `postgres`
- **Password**: `devpassword123`
- **JWT Secret**: Default development secret
- **JWT Expiration**: 24 hours

### Available Environment Variables
- `POSTGRES_DB`: Database name
- `POSTGRES_USER`: Database username
- `POSTGRES_PASSWORD`: Database password
- `SPRING_DATASOURCE_URL`: Database connection URL
- `SPRING_DATASOURCE_USERNAME`: Database username for backend
- `SPRING_DATASOURCE_PASSWORD`: Database password for backend
- `SPRING_SECURITY_JWT_SECRET`: JWT signing secret
- `SPRING_SECURITY_JWT_EXPIRATION`: JWT expiration time in milliseconds
- `SERVER_PORT`: Backend server port

## Production Considerations

### Security
1. **Change default passwords** by creating a `.env` file with custom credentials
2. **Use secrets management** for sensitive data in production
3. **Enable HTTPS** with proper certificates
4. **Configure firewall rules** to restrict access
5. **Use non-root users** (already implemented)
6. **Never commit `.env` files** to version control

### Performance
1. **Resource limits**: Add CPU and memory limits to services
2. **Load balancing**: Consider multiple backend instances
3. **Database optimization**: Tune PostgreSQL configuration
4. **Caching**: Implement Redis for session management

### Monitoring
1. **Health checks**: Already configured for all services
2. **Logging**: Configure centralized logging (ELK stack)
3. **Metrics**: Use Prometheus and Grafana
4. **APM**: Consider Application Performance Monitoring tools

## Troubleshooting

### Common Issues

1. **Port conflicts**
   ```bash
   # Check if ports are in use
   netstat -tulpn | grep :3000
   netstat -tulpn | grep :8080
   netstat -tulpn | grep :5432
   ```

2. **Database connection issues**
   ```bash
   # Check database health
   docker-compose exec postgres pg_isready -U postgres
   
   # View database logs
   docker-compose logs postgres
   ```

3. **Build failures**
   ```bash
   # Clean build cache
   docker system prune -a
   
   # Rebuild without cache
   docker-compose build --no-cache
   
   # If you get "image not found" errors, update image tags:
   # The project uses Eclipse Temurin JDK instead of OpenJDK
   # Maven: maven:3.9.6-eclipse-temurin-17
   # Runtime: eclipse-temurin:17-jre-alpine
   ```

4. **Permission issues**
   ```bash
   # Fix file permissions
   sudo chown -R $USER:$USER .
   ```

### Logs and Debugging
```bash
# View all logs
docker-compose logs

# View specific service logs
docker-compose logs backend
docker-compose logs frontend
docker-compose logs postgres

# Follow logs in real-time
docker-compose logs -f

# Access container shell
docker-compose exec backend bash
docker-compose exec frontend sh
```

## Customization

### Adding New Services
1. Create Dockerfile in service directory
2. Add service definition to `docker-compose.yml`
3. Configure networking and dependencies
4. Update documentation

### Modifying Configuration
1. **Backend**: Edit `application-docker.yml`
2. **Frontend**: Edit `nginx.conf`
3. **Database**: Modify environment variables in `docker-compose.yml`

## Backup and Restore

### Database Backup
```bash
# Create backup
docker-compose exec postgres pg_dump -U postgres ecommerce_db > backup.sql

# Restore backup
docker-compose exec -T postgres psql -U postgres ecommerce_db < backup.sql
```

### Volume Backup
```bash
# Backup volumes
docker run --rm -v ecommerce_postgres_data:/data -v $(pwd):/backup alpine tar czf /backup/postgres_backup.tar.gz -C /data .
```

## Support

For issues or questions:
1. Check the logs using `docker-compose logs`
2. Verify all services are healthy: `docker-compose ps`
3. Review this documentation
4. Check Docker and Docker Compose versions
