package com.ecommerce.service;

import com.ecommerce.dto.CreateOrderDto;
import com.ecommerce.dto.OrderItemDto;
import com.ecommerce.entity.*;
import com.ecommerce.repository.OrderRepository;
import com.ecommerce.repository.ProductRepository;
import com.ecommerce.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private OrderService orderService;

    private User user;
    private Product product1, product2;
    private Order order;
    private OrderItem orderItem1, orderItem2;
    private CreateOrderDto createOrderDto;

    @BeforeEach
    void setUp() {
        user = new User("testuser", "test@example.com", "password", "John", "Doe");
        user.setId(1L);

        product1 = new Product("Product 1", "Description 1", new BigDecimal("19.99"), 100, "Electronics");
        product1.setId(1L);
        product1.setIsActive(true);

        product2 = new Product("Product 2", "Description 2", new BigDecimal("29.99"), 50, "Books");
        product2.setId(2L);
        product2.setIsActive(true);

        order = new Order(user);
        order.setId(1L);
        order.setShippingAddress("123 Main St");
        order.setNotes("Please deliver after 5 PM");
        order.setStatus(OrderStatus.PENDING);
        order.setTotalAmount(new BigDecimal("49.98"));

        orderItem1 = new OrderItem(order, product1, 1);
        orderItem1.setId(1L);

        orderItem2 = new OrderItem(order, product2, 1);
        orderItem2.setId(2L);

        order.getOrderItems().add(orderItem1);
        order.getOrderItems().add(orderItem2);

        createOrderDto = new CreateOrderDto();
        createOrderDto.setShippingAddress("123 Main St");
        createOrderDto.setNotes("Please deliver after 5 PM");

        OrderItemDto itemDto1 = new OrderItemDto();
        itemDto1.setProductId(1L);
        itemDto1.setQuantity(1);

        OrderItemDto itemDto2 = new OrderItemDto();
        itemDto2.setProductId(2L);
        itemDto2.setQuantity(1);

        createOrderDto.setOrderItems(Arrays.asList(itemDto1, itemDto2));
    }

    @Test
    void testCreateOrder() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(productRepository.findById(1L)).thenReturn(Optional.of(product1));
        when(productRepository.findById(2L)).thenReturn(Optional.of(product2));
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(productRepository.save(any(Product.class))).thenReturn(product1, product2);

        Order result = orderService.createOrder(1L, createOrderDto);

        assertNotNull(result);
        assertEquals(user, result.getUser());
        assertEquals("123 Main St", result.getShippingAddress());
        assertEquals("Please deliver after 5 PM", result.getNotes());
        assertEquals(OrderStatus.COMPLETED, result.getStatus());

        verify(userRepository).findById(1L);
        verify(productRepository).findById(1L);
        verify(productRepository).findById(2L);
        verify(productRepository, times(2)).save(any(Product.class));
        verify(orderRepository).save(any(Order.class));
    }

    @Test
    void testCreateOrderUserNotFound() {
        when(userRepository.findById(999L)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            orderService.createOrder(999L, createOrderDto);
        });

        assertEquals("User not found with id: 999", exception.getMessage());
        verify(userRepository).findById(999L);
        verify(productRepository, never()).findById(anyLong());
        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    void testCreateOrderProductNotFound() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(productRepository.findById(1L)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            orderService.createOrder(1L, createOrderDto);
        });

        assertEquals("Product not found with id: 1", exception.getMessage());
        verify(userRepository).findById(1L);
        verify(productRepository).findById(1L);
        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    void testCreateOrderProductNotActive() {
        product1.setIsActive(false);
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(productRepository.findById(1L)).thenReturn(Optional.of(product1));

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            orderService.createOrder(1L, createOrderDto);
        });

        assertEquals("Product is not available: Product 1", exception.getMessage());
        verify(userRepository).findById(1L);
        verify(productRepository).findById(1L);
        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    void testCreateOrderInsufficientStock() {
        product1.setStockQuantity(0);
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(productRepository.findById(1L)).thenReturn(Optional.of(product1));

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            orderService.createOrder(1L, createOrderDto);
        });

        assertEquals("Insufficient stock for product: Product 1", exception.getMessage());
        verify(userRepository).findById(1L);
        verify(productRepository).findById(1L);
        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    void testFindById() {
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        Optional<Order> result = orderService.findById(1L);

        assertTrue(result.isPresent());
        assertEquals(order, result.get());
        verify(orderRepository).findById(1L);
    }

    @Test
    void testFindByIdNotFound() {
        when(orderRepository.findById(999L)).thenReturn(Optional.empty());

        Optional<Order> result = orderService.findById(999L);

        assertFalse(result.isPresent());
        verify(orderRepository).findById(999L);
    }

    @Test
    void testFindAll() {
        List<Order> orders = Arrays.asList(order);
        when(orderRepository.findAll()).thenReturn(orders);

        List<Order> result = orderService.findAll();

        assertEquals(1, result.size());
        assertEquals(order, result.get(0));
        verify(orderRepository).findAll();
    }

    @Test
    void testFindByUser() {
        List<Order> userOrders = Arrays.asList(order);
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(orderRepository.findByUser(user)).thenReturn(userOrders);

        List<Order> result = orderService.findByUser(1L);

        assertEquals(1, result.size());
        assertEquals(order, result.get(0));
        verify(userRepository).findById(1L);
        verify(orderRepository).findByUser(user);
    }

    @Test
    void testFindByUserNotFound() {
        when(userRepository.findById(999L)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            orderService.findByUser(999L);
        });

        assertEquals("User not found with id: 999", exception.getMessage());
        verify(userRepository).findById(999L);
        verify(orderRepository, never()).findByUser(any(User.class));
    }

    @Test
    void testFindByUserWithPageable() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Order> orderPage = new PageImpl<>(Arrays.asList(order));
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(orderRepository.findByUser(user, pageable)).thenReturn(orderPage);

        Page<Order> result = orderService.findByUser(1L, pageable);

        assertEquals(1, result.getTotalElements());
        assertEquals(order, result.getContent().get(0));
        verify(userRepository).findById(1L);
        verify(orderRepository).findByUser(user, pageable);
    }

    @Test
    void testGetUserOrderHistory() {
        List<Order> orderHistory = Arrays.asList(order);
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(orderRepository.findUserOrderHistory(user)).thenReturn(orderHistory);

        List<Order> result = orderService.getUserOrderHistory(1L);

        assertEquals(1, result.size());
        assertEquals(order, result.get(0));
        verify(userRepository).findById(1L);
        verify(orderRepository).findUserOrderHistory(user);
    }

    @Test
    void testGetUserOrderHistoryWithPageable() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Order> orderPage = new PageImpl<>(Arrays.asList(order));
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(orderRepository.findUserOrderHistory(user, pageable)).thenReturn(orderPage);

        Page<Order> result = orderService.getUserOrderHistory(1L, pageable);

        assertEquals(1, result.getTotalElements());
        assertEquals(order, result.getContent().get(0));
        verify(userRepository).findById(1L);
        verify(orderRepository).findUserOrderHistory(user, pageable);
    }

    @Test
    void testFindByStatus() {
        List<Order> pendingOrders = Arrays.asList(order);
        when(orderRepository.findByStatus(OrderStatus.PENDING)).thenReturn(pendingOrders);

        List<Order> result = orderService.findByStatus(OrderStatus.PENDING);

        assertEquals(1, result.size());
        assertEquals(order, result.get(0));
        verify(orderRepository).findByStatus(OrderStatus.PENDING);
    }

    @Test
    void testUpdateOrderStatus() {
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(orderRepository.save(any(Order.class))).thenReturn(order);

        Order result = orderService.updateOrderStatus(1L, OrderStatus.CONFIRMED);

        assertNotNull(result);
        assertEquals(OrderStatus.CONFIRMED, result.getStatus());
        verify(orderRepository).findById(1L);
        verify(orderRepository).save(any(Order.class));
    }

    @Test
    void testUpdateOrderStatusNotFound() {
        when(orderRepository.findById(999L)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            orderService.updateOrderStatus(999L, OrderStatus.CONFIRMED);
        });

        assertEquals("Order not found with id: 999", exception.getMessage());
        verify(orderRepository).findById(999L);
        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    void testCancelOrder() {
        order.setStatus(OrderStatus.PENDING);
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(orderRepository.save(any(Order.class))).thenReturn(order);
        when(productRepository.save(any(Product.class))).thenReturn(product1, product2);

        orderService.cancelOrder(1L);

        verify(orderRepository).findById(1L);
        verify(productRepository, times(2)).save(any(Product.class));
        verify(orderRepository).save(any(Order.class));
    }

    @Test
    void testCancelOrderNotFound() {
        when(orderRepository.findById(999L)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            orderService.cancelOrder(999L);
        });

        assertEquals("Order not found with id: 999", exception.getMessage());
        verify(orderRepository).findById(999L);
        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    void testCancelOrderDeliveredStatus() {
        order.setStatus(OrderStatus.DELIVERED);
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            orderService.cancelOrder(1L);
        });

        assertEquals("Cannot cancel order with status: DELIVERED", exception.getMessage());
        verify(orderRepository).findById(1L);
        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    void testCancelOrderCancelledStatus() {
        order.setStatus(OrderStatus.CANCELLED);
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            orderService.cancelOrder(1L);
        });

        assertEquals("Cannot cancel order with status: CANCELLED", exception.getMessage());
        verify(orderRepository).findById(1L);
        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    void testDeleteOrder() {
        order.setStatus(OrderStatus.CANCELLED);
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        orderService.deleteOrder(1L);

        verify(orderRepository).findById(1L);
        verify(orderRepository).delete(order);
    }

    @Test
    void testDeleteOrderNotFound() {
        when(orderRepository.findById(999L)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            orderService.deleteOrder(999L);
        });

        assertEquals("Order not found with id: 999", exception.getMessage());
        verify(orderRepository).findById(999L);
        verify(orderRepository, never()).delete(any(Order.class));
    }

    @Test
    void testDeleteOrderNotCancelled() {
        order.setStatus(OrderStatus.PENDING);
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            orderService.deleteOrder(1L);
        });

        assertEquals("Can only delete cancelled orders", exception.getMessage());
        verify(orderRepository).findById(1L);
        verify(orderRepository, never()).delete(any(Order.class));
    }

    @Test
    void testUpdateOrder() {
        CreateOrderDto updateDto = new CreateOrderDto();
        updateDto.setShippingAddress("456 Oak Ave");
        updateDto.setNotes("New notes");

        OrderItemDto itemDto = new OrderItemDto();
        itemDto.setProductId(1L);
        itemDto.setQuantity(2);
        updateDto.setOrderItems(Arrays.asList(itemDto));

        order.setStatus(OrderStatus.PENDING);
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(productRepository.findById(1L)).thenReturn(Optional.of(product1));
        when(orderRepository.save(any(Order.class))).thenReturn(order);
        when(productRepository.save(any(Product.class))).thenReturn(product1);

        Order result = orderService.updateOrder(1L, updateDto);

        assertNotNull(result);
        assertEquals("456 Oak Ave", result.getShippingAddress());
        assertEquals("New notes", result.getNotes());
        verify(orderRepository).findById(1L);
        verify(productRepository).findById(1L);
        verify(productRepository, atLeast(1)).save(any(Product.class));
        verify(orderRepository).save(any(Order.class));
    }

    @Test
    void testUpdateOrderNotFound() {
        when(orderRepository.findById(999L)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            orderService.updateOrder(999L, createOrderDto);
        });

        assertEquals("Order not found with id: 999", exception.getMessage());
        verify(orderRepository).findById(999L);
        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    void testUpdateOrderNotPending() {
        order.setStatus(OrderStatus.CONFIRMED);
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            orderService.updateOrder(1L, createOrderDto);
        });

        assertEquals("Cannot modify order that is not in pending status", exception.getMessage());
        verify(orderRepository).findById(1L);
        verify(orderRepository, never()).save(any(Order.class));
    }
}
