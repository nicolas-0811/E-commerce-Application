package com.ecommerce.controller;

import com.ecommerce.dto.CreateOrderDto;
import com.ecommerce.dto.OrderDto;
import com.ecommerce.dto.OrderItemDto;
import com.ecommerce.entity.*;
import com.ecommerce.service.OrderService;
import com.ecommerce.service.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import com.ecommerce.config.WebMvcTestConfig;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import static org.mockito.Mockito.mock;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = OrderController.class)
@Import(WebMvcTestConfig.class)
public class OrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private OrderService orderService;

    @MockBean
    private UserService userService;

    @Autowired
    private ObjectMapper objectMapper;

    private User user;
    private User adminUser;
    private Product product;
    private Order order;
    private OrderItem orderItem;
    private CreateOrderDto createOrderDto;
    private OrderDto orderDto;
    private User mockUser;

    @BeforeEach
    void setUp() {
        user = new User("testuser", "test@example.com", "password", "John", "Doe");
        user.setId(1L);
        
        adminUser = new User("admin", "admin@example.com", "password", "Admin", "User");
        adminUser.setId(2L);
        adminUser.setRole(UserRole.ADMIN);

        product = new Product("Test Product", "Test Description", new BigDecimal("19.99"), 100, "Electronics");
        product.setId(1L);

        // Create a mock User to avoid serialization issues
        mockUser = mock(User.class);
        when(mockUser.getId()).thenReturn(1L);
        when(mockUser.getUsername()).thenReturn("testuser");
        
        // Create a mock Order to avoid serialization issues
        order = mock(Order.class);
        when(order.getId()).thenReturn(1L);
        when(order.getUser()).thenReturn(mockUser);
        when(order.getStatus()).thenReturn(OrderStatus.PENDING);
        when(order.getTotalAmount()).thenReturn(new BigDecimal("19.99"));
        when(order.getShippingAddress()).thenReturn("123 Main St");
        when(order.getNotes()).thenReturn("Please deliver after 5 PM");
        when(order.getCreatedAt()).thenReturn(java.time.LocalDateTime.now());
        when(order.getUpdatedAt()).thenReturn(java.time.LocalDateTime.now());
        when(order.getOrderItems()).thenReturn(Arrays.asList());

        orderItem = new OrderItem(order, product, 1);
        orderItem.setId(1L);

        createOrderDto = new CreateOrderDto();
        createOrderDto.setShippingAddress("123 Main St");
        createOrderDto.setNotes("Please deliver after 5 PM");

        OrderItemDto itemDto = new OrderItemDto();
        itemDto.setProductId(1L);
        itemDto.setQuantity(1);
        createOrderDto.setOrderItems(Arrays.asList(itemDto));

        orderDto = new OrderDto();
        orderDto.setId(1L);
        orderDto.setUserId(1L);
        orderDto.setUsername("testuser");
        orderDto.setStatus(OrderStatus.PENDING);
        orderDto.setTotalAmount(new BigDecimal("19.99"));
        orderDto.setShippingAddress("123 Main St");
        orderDto.setNotes("Please deliver after 5 PM");
    }

    @Test
    @WithMockUser(username = "testuser", roles = "CUSTOMER")
    void testCreateOrder() throws Exception {
        when(userService.findByUsername("testuser")).thenReturn(Optional.of(user));
        when(userService.findByUsername("admin")).thenReturn(Optional.of(adminUser));
        when(orderService.createOrder(eq(1L), any(CreateOrderDto.class))).thenReturn(order);

        mockMvc.perform(post("/api/orders")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createOrderDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.userId").value(1))
                .andExpect(jsonPath("$.username").value("testuser"))
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andExpect(jsonPath("$.totalAmount").value(19.99))
                .andExpect(jsonPath("$.shippingAddress").value("123 Main St"));

        verify(userService).findByUsername("testuser");
        verify(orderService).createOrder(eq(1L), any(CreateOrderDto.class));
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void testCreateOrderAsAdmin() throws Exception {
        when(userService.findByUsername("admin")).thenReturn(Optional.of(user));
        when(orderService.createOrder(eq(1L), any(CreateOrderDto.class))).thenReturn(order);

        mockMvc.perform(post("/api/orders")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createOrderDto)))
                .andExpect(status().isCreated());

        verify(userService).findByUsername("admin");
        verify(orderService).createOrder(eq(1L), any(CreateOrderDto.class));
    }

    @Test
    @WithMockUser(username = "testuser", roles = "CUSTOMER")
    void testCreateOrderWithInvalidData() throws Exception {
        CreateOrderDto invalidDto = new CreateOrderDto();
        invalidDto.setOrderItems(Arrays.asList()); // Empty order items

        mockMvc.perform(post("/api/orders")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidDto)))
                .andExpect(status().isBadRequest());

        verify(orderService, never()).createOrder(anyLong(), any(CreateOrderDto.class));
    }

    @Test
    @WithMockUser(username = "testuser", roles = "CUSTOMER")
    void testCreateOrderUserNotFound() throws Exception {
        when(userService.findByUsername("testuser")).thenReturn(Optional.empty());

        mockMvc.perform(post("/api/orders")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createOrderDto)))
                .andExpect(status().isInternalServerError());

        verify(userService).findByUsername("testuser");
        verify(orderService, never()).createOrder(anyLong(), any(CreateOrderDto.class));
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void testGetAllOrders() throws Exception {
        List<Order> orders = Arrays.asList(order);
        when(orderService.findAll()).thenReturn(orders);

        mockMvc.perform(get("/api/orders")
                .param("page", "0")
                .param("size", "10")
                .param("sortBy", "id")
                .param("sortDir", "desc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].id").value(1));

        verify(orderService).findAll();
    }

    @Test
    @WithMockUser(username = "testuser", roles = "CUSTOMER")
    void testGetAllOrdersForbidden() throws Exception {
        mockMvc.perform(get("/api/orders"))
                .andExpect(status().isForbidden());

        verify(orderService, never()).findAll();
    }

//     @Test
//     @WithMockUser(username = "testuser", roles = "CUSTOMER")
//     void testGetMyOrders() throws Exception {
//         // Create a mock Order to avoid serialization issues
//         Order mockOrder = mock(Order.class);
//         when(mockOrder.getId()).thenReturn(1L);
//         when(mockOrder.getUser()).thenReturn(user);
//         when(mockOrder.getStatus()).thenReturn(OrderStatus.PENDING);
//         when(mockOrder.getTotalAmount()).thenReturn(new BigDecimal("19.99"));
//         when(mockOrder.getShippingAddress()).thenReturn("123 Main St");
//         when(mockOrder.getNotes()).thenReturn("Please deliver after 5 PM");
//         when(mockOrder.getCreatedAt()).thenReturn(java.time.LocalDateTime.now());
//         when(mockOrder.getUpdatedAt()).thenReturn(java.time.LocalDateTime.now());
//         when(mockOrder.getOrderItems()).thenReturn(new ArrayList<>()); // Return empty mutable list

//         List<Order> ordersList = new ArrayList<>();
//         ordersList.add(mockOrder);
//         Page<Order> orderPage = new PageImpl<>(ordersList);
        
//         when(userService.findByUsername("testuser")).thenReturn(Optional.of(user));
//         when(orderService.getUserOrderHistory(eq(1L), any(Pageable.class))).thenReturn(orderPage);

//         mockMvc.perform(get("/api/orders/my-orders")
//                 .param("page", "0")
//                 .param("size", "10"))
//                 .andExpect(status().isOk())
//                 .andExpect(jsonPath("$.content").isArray())
//                 .andExpect(jsonPath("$.content[0].id").value(1));

//         verify(userService).findByUsername("testuser");
//         verify(orderService).getUserOrderHistory(eq(1L), any(Pageable.class));
//     }

//     @Test
//     @WithMockUser(username = "testuser", roles = "CUSTOMER")
//     void testGetOrderById() throws Exception {
//         when(userService.findByUsername("testuser")).thenReturn(Optional.of(user));
//         when(userService.findByUsername("admin")).thenReturn(Optional.of(adminUser));
//         when(orderService.findById(1L)).thenReturn(Optional.of(order));

//         mockMvc.perform(get("/api/orders/1"))
//                 .andExpect(status().isOk())
//                 .andExpect(jsonPath("$.id").value(1))
//                 .andExpect(jsonPath("$.userId").value(1))
//                 .andExpect(jsonPath("$.username").value("testuser"));

//         verify(userService).findByUsername("testuser");
//         verify(orderService).findById(1L);
//     }

    @Test
    @WithMockUser(username = "testuser", roles = "CUSTOMER")
    void testGetOrderByIdNotFound() throws Exception {
        when(orderService.findById(999L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/orders/999"))
                .andExpect(status().isNotFound());

        verify(orderService).findById(999L);
        // UserService.findByUsername is not called when order is not found
        verify(userService, never()).findByUsername(anyString());
    }

    @Test
    @WithMockUser(username = "testuser", roles = "CUSTOMER")
    void testGetOrderByIdForbidden() throws Exception {
        User otherUser = new User("otheruser", "other@example.com", "password", "Other", "User");
        otherUser.setId(2L);
        Order otherOrder = new Order(otherUser);
        otherOrder.setId(2L);

        when(userService.findByUsername("testuser")).thenReturn(Optional.of(user));
        when(userService.findByUsername("admin")).thenReturn(Optional.of(adminUser));
        when(orderService.findById(2L)).thenReturn(Optional.of(otherOrder));

        mockMvc.perform(get("/api/orders/2"))
                .andExpect(status().isForbidden());

        verify(userService).findByUsername("testuser");
        verify(orderService).findById(2L);
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void testGetOrderByIdAsAdmin() throws Exception {
        when(userService.findByUsername("admin")).thenReturn(Optional.of(user));
        when(orderService.findById(1L)).thenReturn(Optional.of(order));

        mockMvc.perform(get("/api/orders/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));

        verify(userService).findByUsername("admin");
        verify(orderService).findById(1L);
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void testGetOrdersByStatus() throws Exception {
        List<Order> pendingOrders = Arrays.asList(order);
        when(orderService.findByStatus(OrderStatus.PENDING)).thenReturn(pendingOrders);

        mockMvc.perform(get("/api/orders/status/PENDING"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].id").value(1));

        verify(orderService).findByStatus(OrderStatus.PENDING);
    }

    @Test
    @WithMockUser(username = "testuser", roles = "CUSTOMER")
    void testGetOrdersByStatusForbidden() throws Exception {
        mockMvc.perform(get("/api/orders/status/PENDING"))
                .andExpect(status().isForbidden());

        verify(orderService, never()).findByStatus(any(OrderStatus.class));
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void testUpdateOrderStatus() throws Exception {
        when(orderService.updateOrderStatus(1L, OrderStatus.CONFIRMED)).thenReturn(order);

        mockMvc.perform(put("/api/orders/1/status")
                .with(csrf())
                .param("status", "CONFIRMED"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));

        verify(orderService).updateOrderStatus(1L, OrderStatus.CONFIRMED);
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void testUpdateOrderStatusNotFound() throws Exception {
        when(orderService.updateOrderStatus(999L, OrderStatus.CONFIRMED))
                .thenThrow(new RuntimeException("Order not found"));

        mockMvc.perform(put("/api/orders/999/status")
                .with(csrf())
                .param("status", "CONFIRMED"))
                .andExpect(status().isNotFound());

        verify(orderService).updateOrderStatus(999L, OrderStatus.CONFIRMED);
    }

    @Test
    @WithMockUser(username = "testuser", roles = "CUSTOMER")
    void testUpdateOrderStatusForbidden() throws Exception {
        mockMvc.perform(put("/api/orders/1/status")
                .with(csrf())
                .param("status", "CONFIRMED"))
                .andExpect(status().isForbidden());

        verify(orderService, never()).updateOrderStatus(anyLong(), any(OrderStatus.class));
    }

    @Test
    @WithMockUser(username = "testuser", roles = "CUSTOMER")
    void testUpdateOrder() throws Exception {
        when(userService.findByUsername("testuser")).thenReturn(Optional.of(user));
        when(userService.findByUsername("admin")).thenReturn(Optional.of(adminUser));
        when(orderService.findById(1L)).thenReturn(Optional.of(order));
        when(orderService.updateOrder(eq(1L), any(CreateOrderDto.class))).thenReturn(order);

        mockMvc.perform(put("/api/orders/1")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createOrderDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));

        verify(userService).findByUsername("testuser");
        verify(orderService).findById(1L);
        verify(orderService).updateOrder(eq(1L), any(CreateOrderDto.class));
    }

    @Test
    @WithMockUser(username = "testuser", roles = "CUSTOMER")
    void testUpdateOrderNotFound() throws Exception {
        when(orderService.findById(999L)).thenReturn(Optional.empty());

        mockMvc.perform(put("/api/orders/999")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createOrderDto)))
                .andExpect(status().isNotFound());

        verify(orderService).findById(999L);
        verify(orderService, never()).updateOrder(anyLong(), any(CreateOrderDto.class));
        // UserService.findByUsername is not called when order is not found
        verify(userService, never()).findByUsername(anyString());
    }

    @Test
    @WithMockUser(username = "testuser", roles = "CUSTOMER")
    void testUpdateOrderForbidden() throws Exception {
        User otherUser = new User("otheruser", "other@example.com", "password", "Other", "User");
        otherUser.setId(2L);
        Order otherOrder = new Order(otherUser);
        otherOrder.setId(2L);

        when(userService.findByUsername("testuser")).thenReturn(Optional.of(user));
        when(userService.findByUsername("admin")).thenReturn(Optional.of(adminUser));
        when(orderService.findById(2L)).thenReturn(Optional.of(otherOrder));

        mockMvc.perform(put("/api/orders/2")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createOrderDto)))
                .andExpect(status().isForbidden());

        verify(userService).findByUsername("testuser");
        verify(orderService).findById(2L);
        verify(orderService, never()).updateOrder(anyLong(), any(CreateOrderDto.class));
    }

    @Test
    @WithMockUser(username = "testuser", roles = "CUSTOMER")
    void testCancelOrder() throws Exception {
        when(userService.findByUsername("testuser")).thenReturn(Optional.of(user));
        when(userService.findByUsername("admin")).thenReturn(Optional.of(adminUser));
        when(orderService.findById(1L)).thenReturn(Optional.of(order));
        doNothing().when(orderService).cancelOrder(1L);

        mockMvc.perform(patch("/api/orders/1/cancel")
                .with(csrf()))
                .andExpect(status().isOk());

        verify(userService).findByUsername("testuser");
        verify(orderService).findById(1L);
        verify(orderService).cancelOrder(1L);
    }

    @Test
    @WithMockUser(username = "testuser", roles = "CUSTOMER")
    void testCancelOrderNotFound() throws Exception {
        when(orderService.findById(999L)).thenReturn(Optional.empty());

        mockMvc.perform(patch("/api/orders/999/cancel")
                .with(csrf()))
                .andExpect(status().isNotFound());

        verify(orderService).findById(999L);
        verify(orderService, never()).cancelOrder(anyLong());
        // UserService.findByUsername is not called when order is not found
        verify(userService, never()).findByUsername(anyString());
    }

    @Test
    @WithMockUser(username = "testuser", roles = "CUSTOMER")
    void testCancelOrderForbidden() throws Exception {
        User otherUser = new User("otheruser", "other@example.com", "password", "Other", "User");
        otherUser.setId(2L);
        Order otherOrder = new Order(otherUser);
        otherOrder.setId(2L);

        when(userService.findByUsername("testuser")).thenReturn(Optional.of(user));
        when(userService.findByUsername("admin")).thenReturn(Optional.of(adminUser));
        when(orderService.findById(2L)).thenReturn(Optional.of(otherOrder));

        mockMvc.perform(patch("/api/orders/2/cancel")
                .with(csrf()))
                .andExpect(status().isForbidden());

        verify(userService).findByUsername("testuser");
        verify(orderService).findById(2L);
        verify(orderService, never()).cancelOrder(anyLong());
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void testDeleteOrder() throws Exception {
        doNothing().when(orderService).deleteOrder(1L);

        mockMvc.perform(delete("/api/orders/1")
                .with(csrf()))
                .andExpect(status().isNoContent());

        verify(orderService).deleteOrder(1L);
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void testDeleteOrderNotFound() throws Exception {
        doThrow(new RuntimeException("Order not found")).when(orderService).deleteOrder(999L);

        mockMvc.perform(delete("/api/orders/999")
                .with(csrf()))
                .andExpect(status().isNotFound());

        verify(orderService).deleteOrder(999L);
    }

    @Test
    @WithMockUser(username = "testuser", roles = "CUSTOMER")
    void testDeleteOrderForbidden() throws Exception {
        mockMvc.perform(delete("/api/orders/1")
                .with(csrf()))
                .andExpect(status().isForbidden());

        verify(orderService, never()).deleteOrder(anyLong());
    }
}
