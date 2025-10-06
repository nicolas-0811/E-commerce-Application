package com.ecommerce.entity;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

public class ProductTest {

    private Product product;

    @BeforeEach
    void setUp() {
        product = new Product();
    }

    @Test
    void testDefaultConstructor() {
        assertNotNull(product);
        assertNull(product.getName());
        assertNull(product.getDescription());
        assertNull(product.getPrice());
        assertEquals(0, product.getStockQuantity());
        assertNull(product.getCategory());
        assertNull(product.getImageUrl());
        assertTrue(product.getIsActive());
        assertNotNull(product.getOrderItems());
        assertTrue(product.getOrderItems().isEmpty());
    }

    @Test
    void testParameterizedConstructor() {
        String name = "Test Product";
        String description = "Test Description";
        BigDecimal price = new BigDecimal("19.99");
        Integer stockQuantity = 100;
        String category = "Electronics";

        Product testProduct = new Product(name, description, price, stockQuantity, category);

        assertEquals(name, testProduct.getName());
        assertEquals(description, testProduct.getDescription());
        assertEquals(price, testProduct.getPrice());
        assertEquals(stockQuantity, testProduct.getStockQuantity());
        assertEquals(category, testProduct.getCategory());
        assertNotNull(testProduct.getOrderItems());
        assertTrue(testProduct.getOrderItems().isEmpty());
    }

    @Test
    void testNameGetterAndSetter() {
        String name = "Test Product";
        product.setName(name);
        assertEquals(name, product.getName());
    }

    @Test
    void testDescriptionGetterAndSetter() {
        String description = "Test Description";
        product.setDescription(description);
        assertEquals(description, product.getDescription());
    }

    @Test
    void testPriceGetterAndSetter() {
        BigDecimal price = new BigDecimal("19.99");
        product.setPrice(price);
        assertEquals(price, product.getPrice());
    }

    @Test
    void testStockQuantityGetterAndSetter() {
        Integer stockQuantity = 100;
        product.setStockQuantity(stockQuantity);
        assertEquals(stockQuantity, product.getStockQuantity());
    }

    @Test
    void testDefaultStockQuantityIsZero() {
        assertEquals(0, product.getStockQuantity());
    }

    @Test
    void testCategoryGetterAndSetter() {
        String category = "Electronics";
        product.setCategory(category);
        assertEquals(category, product.getCategory());
    }

    @Test
    void testImageUrlGetterAndSetter() {
        String imageUrl = "https://example.com/image.jpg";
        product.setImageUrl(imageUrl);
        assertEquals(imageUrl, product.getImageUrl());
    }

    @Test
    void testIsActiveGetterAndSetter() {
        product.setIsActive(false);
        assertFalse(product.getIsActive());
        
        product.setIsActive(true);
        assertTrue(product.getIsActive());
    }

    @Test
    void testDefaultIsActiveIsTrue() {
        assertTrue(product.getIsActive());
    }

    @Test
    void testOrderItemsGetterAndSetter() {
        List<OrderItem> orderItems = new ArrayList<>();
        OrderItem item1 = new OrderItem();
        OrderItem item2 = new OrderItem();
        orderItems.add(item1);
        orderItems.add(item2);

        product.setOrderItems(orderItems);
        assertEquals(orderItems, product.getOrderItems());
        assertEquals(2, product.getOrderItems().size());
    }

    @Test
    void testOrderItemsIsInitializedAsEmptyList() {
        assertNotNull(product.getOrderItems());
        assertTrue(product.getOrderItems().isEmpty());
    }

    @Test
    void testAddOrderItemToProduct() {
        OrderItem orderItem = new OrderItem();
        product.getOrderItems().add(orderItem);
        assertEquals(1, product.getOrderItems().size());
        assertTrue(product.getOrderItems().contains(orderItem));
    }

    @Test
    void testSetNullName() {
        product.setName(null);
        assertNull(product.getName());
    }

    @Test
    void testSetNullDescription() {
        product.setDescription(null);
        assertNull(product.getDescription());
    }

    @Test
    void testSetNullPrice() {
        product.setPrice(null);
        assertNull(product.getPrice());
    }

    @Test
    void testSetNullStockQuantity() {
        product.setStockQuantity(null);
        assertNull(product.getStockQuantity());
    }

    @Test
    void testSetNullCategory() {
        product.setCategory(null);
        assertNull(product.getCategory());
    }

    @Test
    void testSetNullImageUrl() {
        product.setImageUrl(null);
        assertNull(product.getImageUrl());
    }

    @Test
    void testSetNullIsActive() {
        product.setIsActive(null);
        assertNull(product.getIsActive());
    }

    @Test
    void testSetNullOrderItems() {
        product.setOrderItems(null);
        assertNull(product.getOrderItems());
    }

    @Test
    void testInheritedBaseEntityFields() {
        Long id = 1L;
        product.setId(id);
        assertEquals(id, product.getId());
    }

    @Test
    void testBigDecimalPricePrecision() {
        BigDecimal price = new BigDecimal("19.999");
        product.setPrice(price);
        assertEquals(price, product.getPrice());
    }

    @Test
    void testZeroPrice() {
        BigDecimal price = BigDecimal.ZERO;
        product.setPrice(price);
        assertEquals(price, product.getPrice());
    }

    @Test
    void testNegativeStockQuantity() {
        Integer stockQuantity = -5;
        product.setStockQuantity(stockQuantity);
        assertEquals(stockQuantity, product.getStockQuantity());
    }
}
