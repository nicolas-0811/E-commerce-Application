package com.ecommerce.entity;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

public class OrderTest {

    private Order order;
    private User user;

    @BeforeEach
    void setUp() {
        order = new Order();
        user = new User("testuser", "test@example.com", "password", "John", "Doe");
    }

    @Test
    void testDefaultConstructor() {
        assertNotNull(order);
        assertNull(order.getUser());
        assertNotNull(order.getOrderItems());
        assertTrue(order.getOrderItems().isEmpty());
        assertEquals(OrderStatus.PENDING, order.getStatus());
        assertEquals(BigDecimal.ZERO, order.getTotalAmount());
        assertNull(order.getShippingAddress());
        assertNull(order.getNotes());
    }

    @Test
    void testParameterizedConstructor() {
        Order testOrder = new Order(user);
        assertEquals(user, testOrder.getUser());
        assertNotNull(testOrder.getOrderItems());
        assertTrue(testOrder.getOrderItems().isEmpty());
        assertEquals(OrderStatus.PENDING, testOrder.getStatus());
        assertEquals(BigDecimal.ZERO, testOrder.getTotalAmount());
    }

    @Test
    void testUserGetterAndSetter() {
        order.setUser(user);
        assertEquals(user, order.getUser());
    }

    @Test
    void testOrderItemsGetterAndSetter() {
        List<OrderItem> orderItems = new ArrayList<>();
        OrderItem item1 = new OrderItem();
        OrderItem item2 = new OrderItem();
        orderItems.add(item1);
        orderItems.add(item2);

        order.setOrderItems(orderItems);
        assertEquals(orderItems, order.getOrderItems());
        assertEquals(2, order.getOrderItems().size());
    }

    @Test
    void testOrderItemsIsInitializedAsEmptyList() {
        assertNotNull(order.getOrderItems());
        assertTrue(order.getOrderItems().isEmpty());
    }

    @Test
    void testStatusGetterAndSetter() {
        order.setStatus(OrderStatus.CONFIRMED);
        assertEquals(OrderStatus.CONFIRMED, order.getStatus());
        
        order.setStatus(OrderStatus.SHIPPED);
        assertEquals(OrderStatus.SHIPPED, order.getStatus());
        
        order.setStatus(OrderStatus.DELIVERED);
        assertEquals(OrderStatus.DELIVERED, order.getStatus());
        
        order.setStatus(OrderStatus.COMPLETED);
        assertEquals(OrderStatus.COMPLETED, order.getStatus());
        
        order.setStatus(OrderStatus.CANCELLED);
        assertEquals(OrderStatus.CANCELLED, order.getStatus());
    }

    @Test
    void testDefaultStatusIsPending() {
        assertEquals(OrderStatus.PENDING, order.getStatus());
    }

    @Test
    void testTotalAmountGetterAndSetter() {
        BigDecimal totalAmount = new BigDecimal("99.99");
        order.setTotalAmount(totalAmount);
        assertEquals(totalAmount, order.getTotalAmount());
    }

    @Test
    void testDefaultTotalAmountIsZero() {
        assertEquals(BigDecimal.ZERO, order.getTotalAmount());
    }

    @Test
    void testShippingAddressGetterAndSetter() {
        String shippingAddress = "123 Main St, City, State 12345";
        order.setShippingAddress(shippingAddress);
        assertEquals(shippingAddress, order.getShippingAddress());
    }

    @Test
    void testNotesGetterAndSetter() {
        String notes = "Please deliver after 5 PM";
        order.setNotes(notes);
        assertEquals(notes, order.getNotes());
    }

    @Test
    void testAddOrderItemToOrder() {
        OrderItem orderItem = new OrderItem();
        order.getOrderItems().add(orderItem);
        assertEquals(1, order.getOrderItems().size());
        assertTrue(order.getOrderItems().contains(orderItem));
    }

    @Test
    void testSetNullUser() {
        order.setUser(null);
        assertNull(order.getUser());
    }

    @Test
    void testSetNullOrderItems() {
        order.setOrderItems(null);
        assertNull(order.getOrderItems());
    }

    @Test
    void testSetNullStatus() {
        order.setStatus(null);
        assertNull(order.getStatus());
    }

    @Test
    void testSetNullTotalAmount() {
        order.setTotalAmount(null);
        assertNull(order.getTotalAmount());
    }

    @Test
    void testSetNullShippingAddress() {
        order.setShippingAddress(null);
        assertNull(order.getShippingAddress());
    }

    @Test
    void testSetNullNotes() {
        order.setNotes(null);
        assertNull(order.getNotes());
    }

    @Test
    void testInheritedBaseEntityFields() {
        Long id = 1L;
        order.setId(id);
        assertEquals(id, order.getId());
    }

    @Test
    void testBigDecimalTotalAmountPrecision() {
        BigDecimal totalAmount = new BigDecimal("99.999");
        order.setTotalAmount(totalAmount);
        assertEquals(totalAmount, order.getTotalAmount());
    }

    @Test
    void testNegativeTotalAmount() {
        BigDecimal totalAmount = new BigDecimal("-10.00");
        order.setTotalAmount(totalAmount);
        assertEquals(totalAmount, order.getTotalAmount());
    }

    @Test
    void testEmptyShippingAddress() {
        String shippingAddress = "";
        order.setShippingAddress(shippingAddress);
        assertEquals(shippingAddress, order.getShippingAddress());
    }

    @Test
    void testEmptyNotes() {
        String notes = "";
        order.setNotes(notes);
        assertEquals(notes, order.getNotes());
    }

    @Test
    void testOrderStatusTransitions() {
        // Test typical order lifecycle
        assertEquals(OrderStatus.PENDING, order.getStatus());
        
        order.setStatus(OrderStatus.CONFIRMED);
        assertEquals(OrderStatus.CONFIRMED, order.getStatus());
        
        order.setStatus(OrderStatus.SHIPPED);
        assertEquals(OrderStatus.SHIPPED, order.getStatus());
        
        order.setStatus(OrderStatus.DELIVERED);
        assertEquals(OrderStatus.DELIVERED, order.getStatus());
        
        order.setStatus(OrderStatus.COMPLETED);
        assertEquals(OrderStatus.COMPLETED, order.getStatus());
    }

    @Test
    void testOrderCancellation() {
        order.setStatus(OrderStatus.CANCELLED);
        assertEquals(OrderStatus.CANCELLED, order.getStatus());
    }
}
