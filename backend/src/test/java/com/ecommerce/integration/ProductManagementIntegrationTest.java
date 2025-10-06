package com.ecommerce.integration;

import com.ecommerce.dto.ProductDto;
import com.ecommerce.entity.Product;
import com.ecommerce.entity.User;
import com.ecommerce.entity.UserRole;
import com.ecommerce.repository.ProductRepository;
import com.ecommerce.repository.UserRepository;
import com.ecommerce.security.JwtUtils;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import com.ecommerce.config.ControllerTestConfig;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Import(ControllerTestConfig.class)
@ActiveProfiles("test")
@Transactional
public class ProductManagementIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private ObjectMapper objectMapper;

    private User adminUser;
    private User customerUser;
    private String adminToken;
    private String customerToken;

    @BeforeEach
    void setUp() throws Exception {
        // Clean up before each test
        productRepository.deleteAll();
        userRepository.deleteAll();

        // Create admin user
        adminUser = new User("admin", "admin@example.com", passwordEncoder.encode("password"), "Admin", "User");
        adminUser.setRole(UserRole.ADMIN);
        userRepository.save(adminUser);

        // Create customer user
        customerUser = new User("customer", "customer@example.com", passwordEncoder.encode("password"), "Customer", "User");
        customerUser.setRole(UserRole.CUSTOMER);
        userRepository.save(customerUser);

        // Get JWT tokens
        adminToken = getJwtToken("admin", "password");
        customerToken = getJwtToken("customer", "password");
    }

    @Test
    void testCompleteProductLifecycle() throws Exception {
        // Step 1: Admin creates a product
        ProductDto productDto = createValidProductDto();
        
        mockMvc.perform(post("/api/products")
                .header("Authorization", "Bearer " + adminToken)
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(productDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value(productDto.getName()))
                .andExpect(jsonPath("$.price").value(productDto.getPrice().doubleValue()))
                .andExpect(jsonPath("$.category").value(productDto.getCategory()))
                .andReturn();

        // Verify product is saved in database
        assertEquals(1, productRepository.count());
        Product savedProduct = productRepository.findAll().get(0);
        assertEquals(productDto.getName(), savedProduct.getName());
        assertEquals(productDto.getPrice(), savedProduct.getPrice());
        assertEquals(productDto.getCategory(), savedProduct.getCategory());
        assertTrue(savedProduct.getIsActive());

        // Step 2: Customer views all products
        mockMvc.perform(get("/api/products")
                .header("Authorization", "Bearer " + customerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].name").value(productDto.getName()));

        // Step 3: Customer views specific product
        Long productId = savedProduct.getId();
        mockMvc.perform(get("/api/products/" + productId)
                .header("Authorization", "Bearer " + customerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(productId))
                .andExpect(jsonPath("$.name").value(productDto.getName()));

        // Step 4: Customer searches products
        mockMvc.perform(get("/api/products/search")
                .header("Authorization", "Bearer " + customerToken)
                .param("name", "Test")
                .param("category", "Electronics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].name").value(productDto.getName()));

        // Step 5: Admin updates product
        productDto.setName("Updated Product Name");
        productDto.setPrice(new BigDecimal("29.99"));
        
        mockMvc.perform(put("/api/products/" + productId)
                .header("Authorization", "Bearer " + adminToken)
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(productDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Updated Product Name"))
                .andExpect(jsonPath("$.price").value(29.99));

        // Verify product is updated in database
        Product updatedProduct = productRepository.findById(productId).orElse(null);
        assertNotNull(updatedProduct);
        assertEquals("Updated Product Name", updatedProduct.getName());
        assertEquals(new BigDecimal("29.99"), updatedProduct.getPrice());

        // Step 6: Admin updates stock
        mockMvc.perform(patch("/api/products/" + productId + "/stock")
                .header("Authorization", "Bearer " + adminToken)
                .with(csrf())
                .param("quantity", "150"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stockQuantity").value(150));

        // Verify stock is updated
        Product stockUpdatedProduct = productRepository.findById(productId).orElse(null);
        assertNotNull(stockUpdatedProduct);
        assertEquals(150, stockUpdatedProduct.getStockQuantity());

        // Step 7: Admin deletes product
        mockMvc.perform(delete("/api/products/" + productId)
                .header("Authorization", "Bearer " + adminToken)
                .with(csrf()))
                .andExpect(status().isNoContent());

        // Verify product is deleted
        assertEquals(0, productRepository.count());
        assertFalse(productRepository.existsById(productId));
    }

    @Test
    void testProductAccessControl() throws Exception {
        // Create a product as admin
        ProductDto productDto = createValidProductDto();
        MvcResult createResult = mockMvc.perform(post("/api/products")
                .header("Authorization", "Bearer " + adminToken)
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(productDto)))
                .andExpect(status().isCreated())
                .andReturn();

        String responseContent = createResult.getResponse().getContentAsString();
        Product createdProduct = objectMapper.readValue(responseContent, Product.class);
        Long productId = createdProduct.getId();

        // Customer cannot create products
        mockMvc.perform(post("/api/products")
                .header("Authorization", "Bearer " + customerToken)
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(productDto)))
                .andExpect(status().isForbidden());

        // Customer cannot update products
        mockMvc.perform(put("/api/products/" + productId)
                .header("Authorization", "Bearer " + customerToken)
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(productDto)))
                .andExpect(status().isForbidden());

        // Customer cannot update stock
        mockMvc.perform(patch("/api/products/" + productId + "/stock")
                .header("Authorization", "Bearer " + customerToken)
                .with(csrf())
                .param("quantity", "100"))
                .andExpect(status().isForbidden());

        // Customer cannot delete products
        mockMvc.perform(delete("/api/products/" + productId)
                .header("Authorization", "Bearer " + customerToken)
                .with(csrf()))
                .andExpect(status().isForbidden());

        // Customer cannot access low stock products
        mockMvc.perform(get("/api/products/low-stock")
                .header("Authorization", "Bearer " + customerToken))
                .andExpect(status().isForbidden());

        // Customer can view products (read access)
        mockMvc.perform(get("/api/products")
                .header("Authorization", "Bearer " + customerToken))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/products/" + productId)
                .header("Authorization", "Bearer " + customerToken))
                .andExpect(status().isOk());
    }

    @Test
    void testProductSearchAndFiltering() throws Exception {
        // Create multiple products
        ProductDto electronics1 = createValidProductDto();
        electronics1.setName("Laptop");
        electronics1.setCategory("Electronics");
        electronics1.setPrice(new BigDecimal("999.99"));

        ProductDto electronics2 = createValidProductDto();
        electronics2.setName("Smartphone");
        electronics2.setCategory("Electronics");
        electronics2.setPrice(new BigDecimal("699.99"));

        ProductDto books = createValidProductDto();
        books.setName("Java Programming Book");
        books.setCategory("Books");
        books.setPrice(new BigDecimal("49.99"));

        mockMvc.perform(post("/api/products")
                .header("Authorization", "Bearer " + adminToken)
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(electronics1)))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/products")
                .header("Authorization", "Bearer " + adminToken)
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(electronics2)))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/products")
                .header("Authorization", "Bearer " + adminToken)
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(books)))
                .andExpect(status().isCreated());

        // Search by name
        mockMvc.perform(get("/api/products/search")
                .header("Authorization", "Bearer " + customerToken)
                .param("name", "Laptop"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].name").value("Laptop"));

        // Search by category
        mockMvc.perform(get("/api/products/category/Electronics")
                .header("Authorization", "Bearer " + customerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content").value(org.hamcrest.Matchers.hasSize(2)));

        // Search by price range
        mockMvc.perform(get("/api/products/search")
                .header("Authorization", "Bearer " + customerToken)
                .param("minPrice", "500")
                .param("maxPrice", "1000"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content").value(org.hamcrest.Matchers.hasSize(2)));

        // Get categories
        mockMvc.perform(get("/api/products/categories")
                .header("Authorization", "Bearer " + customerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").value(org.hamcrest.Matchers.hasSize(2)));
    }

    @Test
    void testLowStockProducts() throws Exception {
        // Create products with different stock levels
        ProductDto lowStockProduct = createValidProductDto();
        lowStockProduct.setName("Low Stock Product");
        lowStockProduct.setStockQuantity(5);

        ProductDto normalStockProduct = createValidProductDto();
        normalStockProduct.setName("Normal Stock Product");
        normalStockProduct.setStockQuantity(50);

        mockMvc.perform(post("/api/products")
                .header("Authorization", "Bearer " + adminToken)
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(lowStockProduct)))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/products")
                .header("Authorization", "Bearer " + adminToken)
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(normalStockProduct)))
                .andExpect(status().isCreated());

        // Admin can view low stock products
        mockMvc.perform(get("/api/products/low-stock")
                .header("Authorization", "Bearer " + adminToken)
                .param("threshold", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").value(org.hamcrest.Matchers.hasSize(1)))
                .andExpect(jsonPath("$[0].name").value("Low Stock Product"));
    }

    private ProductDto createValidProductDto() {
        ProductDto dto = new ProductDto();
        dto.setName("Test Product");
        dto.setDescription("Test Description");
        dto.setPrice(new BigDecimal("19.99"));
        dto.setStockQuantity(100);
        dto.setCategory("Electronics");
        dto.setImageUrl("http://example.com/image.jpg");
        dto.setIsActive(true);
        return dto;
    }

    private String getJwtToken(String username, String password) throws Exception {
        // This would typically involve calling the auth endpoint
        // For simplicity, we'll create a token directly using JwtUtils
        // In a real test, you might want to call the actual login endpoint
        
        // Create a proper UserDetails object for JWT token generation
        com.ecommerce.security.UserDetailsImpl userDetails = new com.ecommerce.security.UserDetailsImpl(
            username.equals("admin") ? 1L : 2L, 
            username, 
            username + "@example.com", 
            password, 
            java.util.Arrays.asList(new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_" + 
                (username.equals("admin") ? "ADMIN" : "CUSTOMER")))
        );
        
        org.springframework.security.core.Authentication auth = 
            new org.springframework.security.authentication.UsernamePasswordAuthenticationToken(
                userDetails, null, userDetails.getAuthorities());
        
        return jwtUtils.generateJwtToken(auth);
    }
}
