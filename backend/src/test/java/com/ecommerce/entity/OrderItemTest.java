package com.ecommerce.entity;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;

public class OrderItemTest {

    private OrderItem orderItem;
    private Order order;
    private Product product;

    @BeforeEach
    void setUp() {
        orderItem = new OrderItem();
        order = new Order();
        product = new Product("Test Product", "Test Description", new BigDecimal("19.99"), 100, "Electronics");
    }

    @Test
    void testDefaultConstructor() {
        assertNotNull(orderItem);
        assertNull(orderItem.getId());
        assertNull(orderItem.getOrder());
        assertNull(orderItem.getProduct());
        assertNull(orderItem.getQuantity());
        assertNull(orderItem.getUnitPrice());
        assertNull(orderItem.getSubtotal());
    }

    @Test
    void testParameterizedConstructor() {
        Integer quantity = 2;
        OrderItem testOrderItem = new OrderItem(order, product, quantity);
        
        assertEquals(order, testOrderItem.getOrder());
        assertEquals(product, testOrderItem.getProduct());
        assertEquals(quantity, testOrderItem.getQuantity());
        assertEquals(product.getPrice(), testOrderItem.getUnitPrice());
        assertEquals(product.getPrice().multiply(BigDecimal.valueOf(quantity)), testOrderItem.getSubtotal());
    }

    @Test
    void testParameterizedConstructorCalculatesSubtotal() {
        Integer quantity = 3;
        BigDecimal expectedSubtotal = product.getPrice().multiply(BigDecimal.valueOf(quantity));
        
        OrderItem testOrderItem = new OrderItem(order, product, quantity);
        assertEquals(expectedSubtotal, testOrderItem.getSubtotal());
    }

    @Test
    void testIdGetterAndSetter() {
        Long id = 1L;
        orderItem.setId(id);
        assertEquals(id, orderItem.getId());
    }

    @Test
    void testOrderGetterAndSetter() {
        orderItem.setOrder(order);
        assertEquals(order, orderItem.getOrder());
    }

    @Test
    void testProductGetterAndSetter() {
        orderItem.setProduct(product);
        assertEquals(product, orderItem.getProduct());
    }

    @Test
    void testQuantityGetterAndSetter() {
        Integer quantity = 5;
        orderItem.setQuantity(quantity);
        assertEquals(quantity, orderItem.getQuantity());
    }

    @Test
    void testUnitPriceGetterAndSetter() {
        BigDecimal unitPrice = new BigDecimal("29.99");
        orderItem.setUnitPrice(unitPrice);
        assertEquals(unitPrice, orderItem.getUnitPrice());
    }

    @Test
    void testSubtotalGetterAndSetter() {
        BigDecimal subtotal = new BigDecimal("59.98");
        orderItem.setSubtotal(subtotal);
        assertEquals(subtotal, orderItem.getSubtotal());
    }

    @Test
    void testSetQuantityUpdatesSubtotal() {
        BigDecimal unitPrice = new BigDecimal("19.99");
        orderItem.setUnitPrice(unitPrice);
        
        Integer quantity = 3;
        orderItem.setQuantity(quantity);
        
        BigDecimal expectedSubtotal = unitPrice.multiply(BigDecimal.valueOf(quantity));
        assertEquals(expectedSubtotal, orderItem.getSubtotal());
    }

    @Test
    void testSetUnitPriceUpdatesSubtotal() {
        Integer quantity = 2;
        orderItem.setQuantity(quantity);
        
        BigDecimal unitPrice = new BigDecimal("25.50");
        orderItem.setUnitPrice(unitPrice);
        
        BigDecimal expectedSubtotal = unitPrice.multiply(BigDecimal.valueOf(quantity));
        assertEquals(expectedSubtotal, orderItem.getSubtotal());
    }

    @Test
    void testSetQuantityWithNullUnitPriceDoesNotUpdateSubtotal() {
        orderItem.setUnitPrice(null);
        
        Integer quantity = 5;
        orderItem.setQuantity(quantity);
        
        assertNull(orderItem.getSubtotal());
    }

    @Test
    void testSetUnitPriceWithNullQuantityDoesNotUpdateSubtotal() {
        orderItem.setQuantity(null);
        
        BigDecimal unitPrice = new BigDecimal("19.99");
        orderItem.setUnitPrice(unitPrice);
        
        assertNull(orderItem.getSubtotal());
    }

    @Test
    void testUpdateSubtotalMethod() {
        BigDecimal unitPrice = new BigDecimal("15.99");
        Integer quantity = 4;
        
        orderItem.setUnitPrice(unitPrice);
        orderItem.setQuantity(quantity);
        orderItem.updateSubtotal();
        
        BigDecimal expectedSubtotal = unitPrice.multiply(BigDecimal.valueOf(quantity));
        assertEquals(expectedSubtotal, orderItem.getSubtotal());
    }

    @Test
    void testUpdateSubtotalWithNullValues() {
        orderItem.setUnitPrice(null);
        orderItem.setQuantity(null);
        orderItem.updateSubtotal();
        
        assertNull(orderItem.getSubtotal());
    }

    @Test
    void testUpdateSubtotalWithNullUnitPrice() {
        orderItem.setUnitPrice(null);
        orderItem.setQuantity(3);
        orderItem.updateSubtotal();
        
        assertNull(orderItem.getSubtotal());
    }

    @Test
    void testUpdateSubtotalWithNullQuantity() {
        orderItem.setUnitPrice(new BigDecimal("19.99"));
        orderItem.setQuantity(null);
        orderItem.updateSubtotal();
        
        // When quantity is null, subtotal should remain unchanged (not recalculated)
        // The method only updates subtotal when both unitPrice and quantity are not null
        assertNull(orderItem.getSubtotal());
    }

    @Test
    void testSetNullId() {
        orderItem.setId(null);
        assertNull(orderItem.getId());
    }

    @Test
    void testSetNullOrder() {
        orderItem.setOrder(null);
        assertNull(orderItem.getOrder());
    }

    @Test
    void testSetNullProduct() {
        orderItem.setProduct(null);
        assertNull(orderItem.getProduct());
    }

    @Test
    void testSetNullQuantity() {
        orderItem.setQuantity(null);
        assertNull(orderItem.getQuantity());
    }

    @Test
    void testSetNullUnitPrice() {
        orderItem.setUnitPrice(null);
        assertNull(orderItem.getUnitPrice());
    }

    @Test
    void testSetNullSubtotal() {
        orderItem.setSubtotal(null);
        assertNull(orderItem.getSubtotal());
    }

    @Test
    void testBigDecimalPrecision() {
        BigDecimal unitPrice = new BigDecimal("19.999");
        Integer quantity = 2;
        
        orderItem.setUnitPrice(unitPrice);
        orderItem.setQuantity(quantity);
        orderItem.updateSubtotal();
        
        BigDecimal expectedSubtotal = unitPrice.multiply(BigDecimal.valueOf(quantity));
        assertEquals(expectedSubtotal, orderItem.getSubtotal());
    }

    @Test
    void testZeroQuantity() {
        BigDecimal unitPrice = new BigDecimal("19.99");
        Integer quantity = 0;
        
        orderItem.setUnitPrice(unitPrice);
        orderItem.setQuantity(quantity);
        orderItem.updateSubtotal();
        
        BigDecimal expectedSubtotal = unitPrice.multiply(BigDecimal.valueOf(quantity));
        assertEquals(expectedSubtotal, orderItem.getSubtotal());
    }

    @Test
    void testZeroUnitPrice() {
        BigDecimal unitPrice = BigDecimal.ZERO;
        Integer quantity = 3;
        
        orderItem.setUnitPrice(unitPrice);
        orderItem.setQuantity(quantity);
        orderItem.updateSubtotal();
        
        BigDecimal expectedSubtotal = unitPrice.multiply(BigDecimal.valueOf(quantity));
        assertEquals(expectedSubtotal, orderItem.getSubtotal());
    }

    @Test
    void testLargeQuantities() {
        BigDecimal unitPrice = new BigDecimal("0.01");
        Integer quantity = 10000;
        
        orderItem.setUnitPrice(unitPrice);
        orderItem.setQuantity(quantity);
        orderItem.updateSubtotal();
        
        BigDecimal expectedSubtotal = unitPrice.multiply(BigDecimal.valueOf(quantity));
        assertEquals(expectedSubtotal, orderItem.getSubtotal());
    }
}
