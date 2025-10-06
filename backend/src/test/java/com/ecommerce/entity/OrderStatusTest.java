package com.ecommerce.entity;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class OrderStatusTest {

    @Test
    void testOrderStatusValues() {
        OrderStatus[] statuses = OrderStatus.values();
        assertEquals(6, statuses.length);
        assertEquals(OrderStatus.PENDING, statuses[0]);
        assertEquals(OrderStatus.CONFIRMED, statuses[1]);
        assertEquals(OrderStatus.SHIPPED, statuses[2]);
        assertEquals(OrderStatus.DELIVERED, statuses[3]);
        assertEquals(OrderStatus.COMPLETED, statuses[4]);
        assertEquals(OrderStatus.CANCELLED, statuses[5]);
    }

    @Test
    void testOrderStatusValueOf() {
        assertEquals(OrderStatus.PENDING, OrderStatus.valueOf("PENDING"));
        assertEquals(OrderStatus.CONFIRMED, OrderStatus.valueOf("CONFIRMED"));
        assertEquals(OrderStatus.SHIPPED, OrderStatus.valueOf("SHIPPED"));
        assertEquals(OrderStatus.DELIVERED, OrderStatus.valueOf("DELIVERED"));
        assertEquals(OrderStatus.COMPLETED, OrderStatus.valueOf("COMPLETED"));
        assertEquals(OrderStatus.CANCELLED, OrderStatus.valueOf("CANCELLED"));
    }

    @Test
    void testOrderStatusValueOfInvalidName() {
        assertThrows(IllegalArgumentException.class, () -> {
            OrderStatus.valueOf("INVALID");
        });
    }

    @Test
    void testOrderStatusValueOfNull() {
        assertThrows(NullPointerException.class, () -> {
            OrderStatus.valueOf(null);
        });
    }

    @Test
    void testOrderStatusOrdinal() {
        assertEquals(0, OrderStatus.PENDING.ordinal());
        assertEquals(1, OrderStatus.CONFIRMED.ordinal());
        assertEquals(2, OrderStatus.SHIPPED.ordinal());
        assertEquals(3, OrderStatus.DELIVERED.ordinal());
        assertEquals(4, OrderStatus.COMPLETED.ordinal());
        assertEquals(5, OrderStatus.CANCELLED.ordinal());
    }

    @Test
    void testOrderStatusName() {
        assertEquals("PENDING", OrderStatus.PENDING.name());
        assertEquals("CONFIRMED", OrderStatus.CONFIRMED.name());
        assertEquals("SHIPPED", OrderStatus.SHIPPED.name());
        assertEquals("DELIVERED", OrderStatus.DELIVERED.name());
        assertEquals("COMPLETED", OrderStatus.COMPLETED.name());
        assertEquals("CANCELLED", OrderStatus.CANCELLED.name());
    }
}
