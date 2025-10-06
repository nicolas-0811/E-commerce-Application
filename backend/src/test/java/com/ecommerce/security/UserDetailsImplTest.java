package com.ecommerce.security;

import com.ecommerce.entity.User;
import com.ecommerce.entity.UserRole;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;

public class UserDetailsImplTest {

    private User user;
    private UserDetailsImpl userDetails;

    @BeforeEach
    void setUp() {
        user = new User("testuser", "test@example.com", "password", "John", "Doe");
        user.setId(1L);
        user.setRole(UserRole.CUSTOMER);

        userDetails = new UserDetailsImpl(1L, "testuser", "test@example.com", "password", 
                Collections.singletonList(new SimpleGrantedAuthority("ROLE_CUSTOMER")));
    }

    @Test
    void testConstructor() {
        assertEquals(1L, userDetails.getId());
        assertEquals("testuser", userDetails.getUsername());
        assertEquals("test@example.com", userDetails.getEmail());
        assertEquals("password", userDetails.getPassword());
        
        Collection<? extends org.springframework.security.core.GrantedAuthority> authorities = userDetails.getAuthorities();
        assertEquals(1, authorities.size());
        assertTrue(authorities.contains(new SimpleGrantedAuthority("ROLE_CUSTOMER")));
    }

    @Test
    void testBuildFromUser() {
        UserDetailsImpl builtUserDetails = UserDetailsImpl.build(user);

        assertEquals(user.getId(), builtUserDetails.getId());
        assertEquals(user.getUsername(), builtUserDetails.getUsername());
        assertEquals(user.getEmail(), builtUserDetails.getEmail());
        assertEquals(user.getPassword(), builtUserDetails.getPassword());
        
        Collection<? extends org.springframework.security.core.GrantedAuthority> authorities = builtUserDetails.getAuthorities();
        assertEquals(1, authorities.size());
        assertTrue(authorities.contains(new SimpleGrantedAuthority("ROLE_CUSTOMER")));
    }

    @Test
    void testBuildFromUserWithAdminRole() {
        user.setRole(UserRole.ADMIN);
        UserDetailsImpl builtUserDetails = UserDetailsImpl.build(user);

        assertEquals(user.getId(), builtUserDetails.getId());
        assertEquals(user.getUsername(), builtUserDetails.getUsername());
        assertEquals(user.getEmail(), builtUserDetails.getEmail());
        assertEquals(user.getPassword(), builtUserDetails.getPassword());
        
        Collection<? extends org.springframework.security.core.GrantedAuthority> authorities = builtUserDetails.getAuthorities();
        assertEquals(1, authorities.size());
        assertTrue(authorities.contains(new SimpleGrantedAuthority("ROLE_ADMIN")));
    }

    @Test
    void testGetAuthorities() {
        Collection<? extends org.springframework.security.core.GrantedAuthority> authorities = userDetails.getAuthorities();
        
        assertNotNull(authorities);
        assertEquals(1, authorities.size());
        assertTrue(authorities.contains(new SimpleGrantedAuthority("ROLE_CUSTOMER")));
    }

    @Test
    void testGetAuthoritiesWithMultipleRoles() {
        UserDetailsImpl userWithMultipleRoles = new UserDetailsImpl(1L, "testuser", "test@example.com", "password", 
                Arrays.asList(new SimpleGrantedAuthority("ROLE_CUSTOMER"), new SimpleGrantedAuthority("ROLE_ADMIN")));

        Collection<? extends org.springframework.security.core.GrantedAuthority> authorities = userWithMultipleRoles.getAuthorities();
        
        assertNotNull(authorities);
        assertEquals(2, authorities.size());
        assertTrue(authorities.contains(new SimpleGrantedAuthority("ROLE_CUSTOMER")));
        assertTrue(authorities.contains(new SimpleGrantedAuthority("ROLE_ADMIN")));
    }

    @Test
    void testGetId() {
        assertEquals(1L, userDetails.getId());
    }

    @Test
    void testGetEmail() {
        assertEquals("test@example.com", userDetails.getEmail());
    }

    @Test
    void testGetPassword() {
        assertEquals("password", userDetails.getPassword());
    }

    @Test
    void testGetUsername() {
        assertEquals("testuser", userDetails.getUsername());
    }

    @Test
    void testIsAccountNonExpired() {
        assertTrue(userDetails.isAccountNonExpired());
    }

    @Test
    void testIsAccountNonLocked() {
        assertTrue(userDetails.isAccountNonLocked());
    }

    @Test
    void testIsCredentialsNonExpired() {
        assertTrue(userDetails.isCredentialsNonExpired());
    }

    @Test
    void testIsEnabled() {
        assertTrue(userDetails.isEnabled());
    }

    @Test
    void testEqualsWithSameObject() {
        assertTrue(userDetails.equals(userDetails));
    }

    @Test
    void testEqualsWithEqualObjects() {
        UserDetailsImpl otherUserDetails = new UserDetailsImpl(1L, "testuser", "test@example.com", "password", 
                Collections.singletonList(new SimpleGrantedAuthority("ROLE_CUSTOMER")));

        assertTrue(userDetails.equals(otherUserDetails));
    }

    @Test
    void testEqualsWithDifferentId() {
        UserDetailsImpl otherUserDetails = new UserDetailsImpl(2L, "testuser", "test@example.com", "password", 
                Collections.singletonList(new SimpleGrantedAuthority("ROLE_CUSTOMER")));

        assertFalse(userDetails.equals(otherUserDetails));
    }

    @Test
    void testEqualsWithDifferentUsername() {
        UserDetailsImpl otherUserDetails = new UserDetailsImpl(1L, "otheruser", "test@example.com", "password", 
                Collections.singletonList(new SimpleGrantedAuthority("ROLE_CUSTOMER")));

        assertTrue(userDetails.equals(otherUserDetails)); // Only ID matters for equality
    }

    @Test
    void testEqualsWithNull() {
        assertFalse(userDetails.equals(null));
    }

    @Test
    void testEqualsWithDifferentClass() {
        String otherObject = "not a UserDetailsImpl";
        assertFalse(userDetails.equals(otherObject));
    }

    @Test
    void testHashCode() {
        UserDetailsImpl otherUserDetails = new UserDetailsImpl(1L, "testuser", "test@example.com", "password", 
                Collections.singletonList(new SimpleGrantedAuthority("ROLE_CUSTOMER")));

        assertEquals(userDetails.hashCode(), otherUserDetails.hashCode());
    }

    @Test
    void testHashCodeWithDifferentId() {
        UserDetailsImpl otherUserDetails = new UserDetailsImpl(2L, "testuser", "test@example.com", "password", 
                Collections.singletonList(new SimpleGrantedAuthority("ROLE_CUSTOMER")));

        assertNotEquals(userDetails.hashCode(), otherUserDetails.hashCode());
    }

    @Test
    void testToString() {
        String toString = userDetails.toString();
        assertNotNull(toString);
        assertFalse(toString.isEmpty());
    }

    @Test
    void testBuildWithNullUser() {
        assertThrows(NullPointerException.class, () -> {
            UserDetailsImpl.build(null);
        });
    }

    @Test
    void testBuildWithUserHavingNullRole() {
        user.setRole(null);
        
        assertThrows(NullPointerException.class, () -> {
            UserDetailsImpl.build(user);
        });
    }

    @Test
    void testBuildWithUserHavingNullFields() {
        user.setUsername(null);
        user.setEmail(null);
        user.setPassword(null);

        UserDetailsImpl builtUserDetails = UserDetailsImpl.build(user);

        assertNull(builtUserDetails.getUsername());
        assertNull(builtUserDetails.getEmail());
        assertNull(builtUserDetails.getPassword());
        assertEquals(user.getId(), builtUserDetails.getId());
    }
}
