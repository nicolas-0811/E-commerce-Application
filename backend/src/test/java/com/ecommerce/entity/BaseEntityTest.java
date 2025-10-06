package com.ecommerce.entity;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.*;

public class BaseEntityTest {

    // Concrete implementation for testing
    private static class TestEntity extends BaseEntity {
        private String testField;
        
        @SuppressWarnings("unused")
        public String getTestField() { return testField; }
        
        @SuppressWarnings("unused")
        public void setTestField(String testField) { this.testField = testField; }
    }

    private TestEntity testEntity;

    @BeforeEach
    void setUp() {
        testEntity = new TestEntity();
    }

    @Test
    void testIdGetterAndSetter() {
        Long id = 1L;
        testEntity.setId(id);
        assertEquals(id, testEntity.getId());
    }

    @Test
    void testCreatedAtGetterAndSetter() {
        LocalDateTime now = LocalDateTime.now();
        testEntity.setCreatedAt(now);
        assertEquals(now, testEntity.getCreatedAt());
    }

    @Test
    void testUpdatedAtGetterAndSetter() {
        LocalDateTime now = LocalDateTime.now();
        testEntity.setUpdatedAt(now);
        assertEquals(now, testEntity.getUpdatedAt());
    }

    @Test
    void testIdIsInitiallyNull() {
        assertNull(testEntity.getId());
    }

    @Test
    void testCreatedAtIsInitiallyNull() {
        assertNull(testEntity.getCreatedAt());
    }

    @Test
    void testUpdatedAtIsInitiallyNull() {
        assertNull(testEntity.getUpdatedAt());
    }

    @Test
    void testSetNullId() {
        testEntity.setId(null);
        assertNull(testEntity.getId());
    }

    @Test
    void testSetNullCreatedAt() {
        testEntity.setCreatedAt(null);
        assertNull(testEntity.getCreatedAt());
    }

    @Test
    void testSetNullUpdatedAt() {
        testEntity.setUpdatedAt(null);
        assertNull(testEntity.getUpdatedAt());
    }
}
