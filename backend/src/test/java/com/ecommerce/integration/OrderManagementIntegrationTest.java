package com.ecommerce.integration;

import com.ecommerce.dto.CreateOrderDto;
import com.ecommerce.dto.OrderDto;
import com.ecommerce.dto.OrderItemDto;
import com.ecommerce.entity.*;
import com.ecommerce.repository.*;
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
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Import(ControllerTestConfig.class)
@ActiveProfiles("test")
@Transactional
public class OrderManagementIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private OrderItemRepository orderItemRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private ObjectMapper objectMapper;

    private User adminUser;
    private User customerUser;
    private Product product1;
    private Product product2;
    private String adminToken;
    private String customerToken;

    @BeforeEach
    void setUp() throws Exception {
        // Clean up before each test
        orderItemRepository.deleteAll();
        orderRepository.deleteAll();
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

        // Create products
        product1 = new Product("Product 1", "Description 1", new BigDecimal("19.99"), 100, "Electronics");
        product1.setIsActive(true);
        productRepository.save(product1);

        product2 = new Product("Product 2", "Description 2", new BigDecimal("29.99"), 50, "Books");
        product2.setIsActive(true);
        productRepository.save(product2);

        // Get JWT tokens
        adminToken = getJwtToken("admin", "password");
        customerToken = getJwtToken("customer", "password");
    }

    @Test
    void testCompleteOrderLifecycle() throws Exception {
        // Step 1: Customer creates an order
        CreateOrderDto createOrderDto = createValidOrderDto();
        
        MvcResult createResult = mockMvc.perform(post("/api/orders")
                .header("Authorization", "Bearer " + customerToken)
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createOrderDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.userId").value(customerUser.getId()))
                .andExpect(jsonPath("$.username").value(customerUser.getUsername()))
                .andExpect(jsonPath("$.status").value("COMPLETED"))
                .andExpect(jsonPath("$.shippingAddress").value(createOrderDto.getShippingAddress()))
                .andExpect(jsonPath("$.orderItems").isArray())
                .andExpect(jsonPath("$.orderItems").value(org.hamcrest.Matchers.hasSize(2)))
                .andReturn();

        // Verify order is saved in database
        assertEquals(1, orderRepository.count());
        Order savedOrder = orderRepository.findAll().get(0);
        assertEquals(customerUser.getId(), savedOrder.getUser().getId());
        assertEquals(OrderStatus.COMPLETED, savedOrder.getStatus());
        assertEquals(2, savedOrder.getOrderItems().size());

        // Verify stock is decreased
        Product updatedProduct1 = productRepository.findById(product1.getId()).orElse(null);
        Product updatedProduct2 = productRepository.findById(product2.getId()).orElse(null);
        assertNotNull(updatedProduct1);
        assertNotNull(updatedProduct2);
        assertEquals(99, updatedProduct1.getStockQuantity()); // 100 - 1
        assertEquals(49, updatedProduct2.getStockQuantity()); // 50 - 1

        // Step 2: Customer views their orders
        mockMvc.perform(get("/api/orders/my-orders")
                .header("Authorization", "Bearer " + customerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content").value(org.hamcrest.Matchers.hasSize(1)))
                .andExpect(jsonPath("$.content[0].userId").value(customerUser.getId()))
                .andExpect(jsonPath("$.content[0].status").value("COMPLETED"));

        // Step 3: Customer views specific order
        String responseContent = createResult.getResponse().getContentAsString();
        OrderDto createdOrderDto = objectMapper.readValue(responseContent, OrderDto.class);
        Long orderId = createdOrderDto.getId();

        mockMvc.perform(get("/api/orders/" + orderId)
                .header("Authorization", "Bearer " + customerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(orderId))
                .andExpect(jsonPath("$.userId").value(customerUser.getId()))
                .andExpect(jsonPath("$.status").value("COMPLETED"))
                .andExpect(jsonPath("$.orderItems").value(org.hamcrest.Matchers.hasSize(2)));

        // Step 4: Admin views all orders
        mockMvc.perform(get("/api/orders")
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content").value(org.hamcrest.Matchers.hasSize(1)));

        // Step 5: Admin views orders by status
        mockMvc.perform(get("/api/orders/status/COMPLETED")
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").value(org.hamcrest.Matchers.hasSize(1)));

        // Step 6: Admin updates order status
        mockMvc.perform(put("/api/orders/" + orderId + "/status")
                .header("Authorization", "Bearer " + adminToken)
                .with(csrf())
                .param("status", "SHIPPED"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SHIPPED"));

        // Verify status is updated in database
        Order updatedOrder = orderRepository.findById(orderId).orElse(null);
        assertNotNull(updatedOrder);
        assertEquals(OrderStatus.SHIPPED, updatedOrder.getStatus());

        // Step 7: Admin deletes order (only cancelled orders can be deleted)
        // First cancel the order
        mockMvc.perform(patch("/api/orders/" + orderId + "/cancel")
                .header("Authorization", "Bearer " + adminToken)
                .with(csrf()))
                .andExpect(status().isOk());

        // Verify stock is restored
        Product restoredProduct1 = productRepository.findById(product1.getId()).orElse(null);
        Product restoredProduct2 = productRepository.findById(product2.getId()).orElse(null);
        assertNotNull(restoredProduct1);
        assertNotNull(restoredProduct2);
        assertEquals(100, restoredProduct1.getStockQuantity()); // Restored to original
        assertEquals(50, restoredProduct2.getStockQuantity()); // Restored to original

        // Verify order is cancelled
        Order cancelledOrder = orderRepository.findById(orderId).orElse(null);
        assertNotNull(cancelledOrder);
        assertEquals(OrderStatus.CANCELLED, cancelledOrder.getStatus());

        // Now admin can delete the cancelled order
        mockMvc.perform(delete("/api/orders/" + orderId)
                .header("Authorization", "Bearer " + adminToken)
                .with(csrf()))
                .andExpect(status().isNoContent());

        // Verify order is deleted
        assertEquals(0, orderRepository.count());
        assertFalse(orderRepository.existsById(orderId));
    }

    @Test
    void testOrderAccessControl() throws Exception {
        // Create an order as customer
        CreateOrderDto createOrderDto = createValidOrderDto();
        MvcResult createResult = mockMvc.perform(post("/api/orders")
                .header("Authorization", "Bearer " + customerToken)
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createOrderDto)))
                .andExpect(status().isCreated())
                .andReturn();

        String responseContent = createResult.getResponse().getContentAsString();
        OrderDto createdOrderDto = objectMapper.readValue(responseContent, OrderDto.class);
        Long orderId = createdOrderDto.getId();

        // Customer cannot view all orders (admin only)
        mockMvc.perform(get("/api/orders")
                .header("Authorization", "Bearer " + customerToken))
                .andExpect(status().isForbidden());

        // Customer cannot view orders by status (admin only)
        mockMvc.perform(get("/api/orders/status/COMPLETED")
                .header("Authorization", "Bearer " + customerToken))
                .andExpect(status().isForbidden());

        // Customer cannot update order status (admin only)
        mockMvc.perform(put("/api/orders/" + orderId + "/status")
                .header("Authorization", "Bearer " + customerToken)
                .with(csrf())
                .param("status", "SHIPPED"))
                .andExpect(status().isForbidden());

        // Customer cannot delete orders (admin only)
        mockMvc.perform(delete("/api/orders/" + orderId)
                .header("Authorization", "Bearer " + customerToken)
                .with(csrf()))
                .andExpect(status().isForbidden());

        // Customer can view their own orders
        mockMvc.perform(get("/api/orders/my-orders")
                .header("Authorization", "Bearer " + customerToken))
                .andExpect(status().isOk());

        // Customer can view their own specific order
        mockMvc.perform(get("/api/orders/" + orderId)
                .header("Authorization", "Bearer " + customerToken))
                .andExpect(status().isOk());

        // Customer can cancel their own order
        mockMvc.perform(patch("/api/orders/" + orderId + "/cancel")
                .header("Authorization", "Bearer " + customerToken)
                .with(csrf()))
                .andExpect(status().isOk());
    }

    @Test
    void testOrderWithInsufficientStock() throws Exception {
        // Create order with quantity exceeding available stock
        CreateOrderDto createOrderDto = new CreateOrderDto();
        createOrderDto.setShippingAddress("123 Main St");
        createOrderDto.setNotes("Please deliver after 5 PM");

        OrderItemDto itemDto = new OrderItemDto();
        itemDto.setProductId(product1.getId());
        itemDto.setQuantity(150); // More than available stock (100)
        createOrderDto.setOrderItems(Arrays.asList(itemDto));

        mockMvc.perform(post("/api/orders")
                .header("Authorization", "Bearer " + customerToken)
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createOrderDto)))
                .andExpect(status().isBadRequest());

        // Verify no order is created
        assertEquals(0, orderRepository.count());
        
        // Verify stock is not decreased
        Product unchangedProduct = productRepository.findById(product1.getId()).orElse(null);
        assertNotNull(unchangedProduct);
        assertEquals(100, unchangedProduct.getStockQuantity());
    }

    @Test
    void testOrderWithInactiveProduct() throws Exception {
        // Deactivate product
        product1.setIsActive(false);
        productRepository.save(product1);

        // Try to create order with inactive product
        CreateOrderDto createOrderDto = createValidOrderDto();

        mockMvc.perform(post("/api/orders")
                .header("Authorization", "Bearer " + customerToken)
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createOrderDto)))
                .andExpect(status().isBadRequest());

        // Verify no order is created
        assertEquals(0, orderRepository.count());
    }

    @Test
    void testMultipleCustomersOrderIsolation() throws Exception {
        // Create second customer
        User customer2 = new User("customer2", "customer2@example.com", passwordEncoder.encode("password"), "Customer2", "User");
        customer2.setRole(UserRole.CUSTOMER);
        userRepository.save(customer2);
        String customer2Token = getJwtToken("customer2", "password");

        // Customer 1 creates an order
        CreateOrderDto createOrderDto = createValidOrderDto();
        MvcResult createResult1 = mockMvc.perform(post("/api/orders")
                .header("Authorization", "Bearer " + customerToken)
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createOrderDto)))
                .andExpect(status().isCreated())
                .andReturn();

        String responseContent1 = createResult1.getResponse().getContentAsString();
        OrderDto orderDto1 = objectMapper.readValue(responseContent1, OrderDto.class);

        // Customer 2 creates an order
        MvcResult createResult2 = mockMvc.perform(post("/api/orders")
                .header("Authorization", "Bearer " + customer2Token)
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createOrderDto)))
                .andExpect(status().isCreated())
                .andReturn();

        String responseContent2 = createResult2.getResponse().getContentAsString();
        OrderDto orderDto2 = objectMapper.readValue(responseContent2, OrderDto.class);

        // Verify both orders are created
        assertEquals(2, orderRepository.count());

        // Customer 1 can only see their own orders
        mockMvc.perform(get("/api/orders/my-orders")
                .header("Authorization", "Bearer " + customerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").value(org.hamcrest.Matchers.hasSize(1)))
                .andExpect(jsonPath("$.content[0].id").value(orderDto1.getId()));

        // Customer 2 can only see their own orders
        mockMvc.perform(get("/api/orders/my-orders")
                .header("Authorization", "Bearer " + customer2Token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").value(org.hamcrest.Matchers.hasSize(1)))
                .andExpect(jsonPath("$.content[0].id").value(orderDto2.getId()));

        // Customer 1 cannot access Customer 2's order
        mockMvc.perform(get("/api/orders/" + orderDto2.getId())
                .header("Authorization", "Bearer " + customerToken))
                .andExpect(status().isForbidden());

        // Customer 2 cannot access Customer 1's order
        mockMvc.perform(get("/api/orders/" + orderDto1.getId())
                .header("Authorization", "Bearer " + customer2Token))
                .andExpect(status().isForbidden());

        // Admin can see all orders
        mockMvc.perform(get("/api/orders")
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").value(org.hamcrest.Matchers.hasSize(2)));
    }

    private CreateOrderDto createValidOrderDto() {
        CreateOrderDto dto = new CreateOrderDto();
        dto.setShippingAddress("123 Main St");
        dto.setNotes("Please deliver after 5 PM");

        OrderItemDto item1 = new OrderItemDto();
        item1.setProductId(product1.getId());
        item1.setQuantity(1);

        OrderItemDto item2 = new OrderItemDto();
        item2.setProductId(product2.getId());
        item2.setQuantity(1);

        dto.setOrderItems(Arrays.asList(item1, item2));
        return dto;
    }

    private String getJwtToken(String username, String password) throws Exception {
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
