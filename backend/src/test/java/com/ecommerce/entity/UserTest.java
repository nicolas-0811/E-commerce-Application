package com.ecommerce.entity;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

public class UserTest {

    private User user;

    @BeforeEach
    void setUp() {
        user = new User();
    }

    @Test
    void testDefaultConstructor() {
        assertNotNull(user);
        assertNull(user.getUsername());
        assertNull(user.getEmail());
        assertNull(user.getPassword());
        assertNull(user.getFirstName());
        assertNull(user.getLastName());
        assertNull(user.getPhone());
        assertNull(user.getAddress());
        assertEquals(UserRole.CUSTOMER, user.getRole());
        assertNotNull(user.getOrders());
        assertTrue(user.getOrders().isEmpty());
    }

    @Test
    void testParameterizedConstructor() {
        String username = "testuser";
        String email = "test@example.com";
        String password = "password123";
        String firstName = "John";
        String lastName = "Doe";

        User testUser = new User(username, email, password, firstName, lastName);

        assertEquals(username, testUser.getUsername());
        assertEquals(email, testUser.getEmail());
        assertEquals(password, testUser.getPassword());
        assertEquals(firstName, testUser.getFirstName());
        assertEquals(lastName, testUser.getLastName());
        assertNotNull(testUser.getOrders());
        assertTrue(testUser.getOrders().isEmpty());
    }

    @Test
    void testUsernameGetterAndSetter() {
        String username = "testuser";
        user.setUsername(username);
        assertEquals(username, user.getUsername());
    }

    @Test
    void testEmailGetterAndSetter() {
        String email = "test@example.com";
        user.setEmail(email);
        assertEquals(email, user.getEmail());
    }

    @Test
    void testPasswordGetterAndSetter() {
        String password = "password123";
        user.setPassword(password);
        assertEquals(password, user.getPassword());
    }

    @Test
    void testFirstNameGetterAndSetter() {
        String firstName = "John";
        user.setFirstName(firstName);
        assertEquals(firstName, user.getFirstName());
    }

    @Test
    void testLastNameGetterAndSetter() {
        String lastName = "Doe";
        user.setLastName(lastName);
        assertEquals(lastName, user.getLastName());
    }

    @Test
    void testPhoneGetterAndSetter() {
        String phone = "1234567890";
        user.setPhone(phone);
        assertEquals(phone, user.getPhone());
    }

    @Test
    void testAddressGetterAndSetter() {
        String address = "123 Main St";
        user.setAddress(address);
        assertEquals(address, user.getAddress());
    }

    @Test
    void testRoleGetterAndSetter() {
        user.setRole(UserRole.ADMIN);
        assertEquals(UserRole.ADMIN, user.getRole());
    }

    @Test
    void testDefaultRoleIsCustomer() {
        assertEquals(UserRole.CUSTOMER, user.getRole());
    }

    @Test
    void testOrdersGetterAndSetter() {
        List<Order> orders = new ArrayList<>();
        Order order1 = new Order();
        Order order2 = new Order();
        orders.add(order1);
        orders.add(order2);

        user.setOrders(orders);
        assertEquals(orders, user.getOrders());
        assertEquals(2, user.getOrders().size());
    }

    @Test
    void testOrdersIsInitializedAsEmptyList() {
        assertNotNull(user.getOrders());
        assertTrue(user.getOrders().isEmpty());
    }

    @Test
    void testAddOrderToUser() {
        Order order = new Order();
        user.getOrders().add(order);
        assertEquals(1, user.getOrders().size());
        assertTrue(user.getOrders().contains(order));
    }

    @Test
    void testSetNullUsername() {
        user.setUsername(null);
        assertNull(user.getUsername());
    }

    @Test
    void testSetNullEmail() {
        user.setEmail(null);
        assertNull(user.getEmail());
    }

    @Test
    void testSetNullPassword() {
        user.setPassword(null);
        assertNull(user.getPassword());
    }

    @Test
    void testSetNullFirstName() {
        user.setFirstName(null);
        assertNull(user.getFirstName());
    }

    @Test
    void testSetNullLastName() {
        user.setLastName(null);
        assertNull(user.getLastName());
    }

    @Test
    void testSetNullPhone() {
        user.setPhone(null);
        assertNull(user.getPhone());
    }

    @Test
    void testSetNullAddress() {
        user.setAddress(null);
        assertNull(user.getAddress());
    }

    @Test
    void testSetNullRole() {
        user.setRole(null);
        assertNull(user.getRole());
    }

    @Test
    void testSetNullOrders() {
        user.setOrders(null);
        assertNull(user.getOrders());
    }

    @Test
    void testInheritedBaseEntityFields() {
        Long id = 1L;
        user.setId(id);
        assertEquals(id, user.getId());
    }
}
