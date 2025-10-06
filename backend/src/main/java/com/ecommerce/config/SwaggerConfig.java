package com.ecommerce.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.Components;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("E-Commerce API")
                        .version("1.0.0")
                        .description("""
                                A comprehensive e-commerce API built with Spring Boot that provides functionality for:
                                - User authentication and authorization (JWT-based)
                                - Product management and catalog browsing
                                - Shopping cart and order management
                                - User management (admin functionality)
                                
                                ## Authentication
                                This API uses JWT (JSON Web Token) for authentication. Include the JWT token in the Authorization header:
                                ```
                                Authorization: Bearer <your-jwt-token>
                                ```
                                
                                ## User Roles
                                - **CUSTOMER**: Can browse products, create orders, and manage their own orders
                                - **ADMIN**: Full access to all endpoints including user management and product administration
                                """)
                        .contact(new Contact()
                                .name("E-Commerce API Support")
                                .email("support@ecommerce.com"))
                        .license(new License()
                                .name("MIT")
                                .url("https://opensource.org/licenses/MIT")))
                .addSecurityItem(new SecurityRequirement().addList("bearerAuth"))
                .components(new Components()
                        .addSecuritySchemes("bearerAuth", new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("JWT token obtained from the /api/auth/signin endpoint. Include the token in the Authorization header as: Bearer <token>")));
    }
}
