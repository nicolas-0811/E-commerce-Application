package com.ecommerce.entity;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class UserRoleTest {

    @Test
    void testUserRoleValues() {
        UserRole[] roles = UserRole.values();
        assertEquals(2, roles.length);
        assertEquals(UserRole.CUSTOMER, roles[0]);
        assertEquals(UserRole.ADMIN, roles[1]);
    }

    @Test
    void testUserRoleValueOf() {
        assertEquals(UserRole.CUSTOMER, UserRole.valueOf("CUSTOMER"));
        assertEquals(UserRole.ADMIN, UserRole.valueOf("ADMIN"));
    }

    @Test
    void testUserRoleValueOfInvalidName() {
        assertThrows(IllegalArgumentException.class, () -> {
            UserRole.valueOf("INVALID");
        });
    }

    @Test
    void testUserRoleValueOfNull() {
        assertThrows(NullPointerException.class, () -> {
            UserRole.valueOf(null);
        });
    }

    @Test
    void testUserRoleOrdinal() {
        assertEquals(0, UserRole.CUSTOMER.ordinal());
        assertEquals(1, UserRole.ADMIN.ordinal());
    }

    @Test
    void testUserRoleName() {
        assertEquals("CUSTOMER", UserRole.CUSTOMER.name());
        assertEquals("ADMIN", UserRole.ADMIN.name());
    }
}
