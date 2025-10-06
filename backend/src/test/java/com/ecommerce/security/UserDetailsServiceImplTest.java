package com.ecommerce.security;

import com.ecommerce.entity.User;
import com.ecommerce.entity.UserRole;
import com.ecommerce.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserDetailsServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserDetailsServiceImpl userDetailsService;

    private User user;

    @BeforeEach
    void setUp() {
        user = new User("testuser", "test@example.com", "password", "John", "Doe");
        user.setId(1L);
        user.setRole(UserRole.CUSTOMER);
    }

    @Test
    void testLoadUserByUsernameSuccess() {
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(user));

        UserDetails userDetails = userDetailsService.loadUserByUsername("testuser");

        assertNotNull(userDetails);
        assertEquals("testuser", userDetails.getUsername());
        assertEquals("password", userDetails.getPassword());
        assertTrue(userDetails.getAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals("ROLE_CUSTOMER")));

        verify(userRepository).findByUsername("testuser");
    }

    @Test
    void testLoadUserByUsernameWithAdminRole() {
        User adminUser = new User("admin", "admin@example.com", "password", "Admin", "User");
        adminUser.setRole(UserRole.ADMIN);
        when(userRepository.findByUsername("admin")).thenReturn(Optional.of(adminUser));

        UserDetails userDetails = userDetailsService.loadUserByUsername("admin");

        assertNotNull(userDetails);
        assertEquals("admin", userDetails.getUsername());
        assertEquals("password", userDetails.getPassword());
        assertTrue(userDetails.getAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals("ROLE_ADMIN")));

        verify(userRepository).findByUsername("admin");
    }

    @Test
    void testLoadUserByUsernameNotFound() {
        when(userRepository.findByUsername("nonexistent")).thenReturn(Optional.empty());

        UsernameNotFoundException exception = assertThrows(UsernameNotFoundException.class, () -> {
            userDetailsService.loadUserByUsername("nonexistent");
        });

        assertEquals("User Not Found with username: nonexistent", exception.getMessage());
        verify(userRepository).findByUsername("nonexistent");
    }

    @Test
    void testLoadUserByUsernameWithNullUsername() {
        when(userRepository.findByUsername(null)).thenReturn(Optional.empty());

        UsernameNotFoundException exception = assertThrows(UsernameNotFoundException.class, () -> {
            userDetailsService.loadUserByUsername(null);
        });

        assertEquals("User Not Found with username: null", exception.getMessage());
        verify(userRepository).findByUsername(null);
    }

    @Test
    void testLoadUserByUsernameWithEmptyUsername() {
        when(userRepository.findByUsername("")).thenReturn(Optional.empty());

        UsernameNotFoundException exception = assertThrows(UsernameNotFoundException.class, () -> {
            userDetailsService.loadUserByUsername("");
        });

        assertEquals("User Not Found with username: ", exception.getMessage());
        verify(userRepository).findByUsername("");
    }

    @Test
    void testLoadUserByUsernameWithSpecialCharacters() {
        String specialUsername = "test@user#123";
        User specialUser = new User(specialUsername, "special@example.com", "password", "Special", "User");
        when(userRepository.findByUsername(specialUsername)).thenReturn(Optional.of(specialUser));

        UserDetails userDetails = userDetailsService.loadUserByUsername(specialUsername);

        assertNotNull(userDetails);
        assertEquals(specialUsername, userDetails.getUsername());
        verify(userRepository).findByUsername(specialUsername);
    }

    @Test
    void testLoadUserByUsernameWithLongUsername() {
        String longUsername = "a".repeat(1000);
        User longUser = new User(longUsername, "long@example.com", "password", "Long", "User");
        when(userRepository.findByUsername(longUsername)).thenReturn(Optional.of(longUser));

        UserDetails userDetails = userDetailsService.loadUserByUsername(longUsername);

        assertNotNull(userDetails);
        assertEquals(longUsername, userDetails.getUsername());
        verify(userRepository).findByUsername(longUsername);
    }

    @Test
    void testLoadUserByUsernameReturnsUserDetailsImpl() {
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(user));

        UserDetails userDetails = userDetailsService.loadUserByUsername("testuser");

        assertTrue(userDetails instanceof UserDetailsImpl);
        UserDetailsImpl userDetailsImpl = (UserDetailsImpl) userDetails;
        assertEquals(1L, userDetailsImpl.getId());
        assertEquals("test@example.com", userDetailsImpl.getEmail());
    }

    @Test
    void testLoadUserByUsernameWithUserHavingNullRole() {
        user.setRole(null);
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(user));

        assertThrows(NullPointerException.class, () -> {
            userDetailsService.loadUserByUsername("testuser");
        });

        verify(userRepository).findByUsername("testuser");
    }

    @Test
    void testLoadUserByUsernameWithUserHavingNullFields() {
        user.setUsername(null);
        user.setEmail(null);
        user.setPassword(null);
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(user));

        UserDetails userDetails = userDetailsService.loadUserByUsername("testuser");

        assertNotNull(userDetails);
        assertNull(userDetails.getUsername());
        assertNull(userDetails.getPassword());
        assertTrue(userDetails instanceof UserDetailsImpl);
        
        UserDetailsImpl userDetailsImpl = (UserDetailsImpl) userDetails;
        assertNull(userDetailsImpl.getEmail());
        assertEquals(1L, userDetailsImpl.getId());

        verify(userRepository).findByUsername("testuser");
    }

    @Test
    void testLoadUserByUsernameTransactionAnnotation() throws NoSuchMethodException {
        // Verify that the method has @Transactional annotation
        var method = UserDetailsServiceImpl.class.getMethod("loadUserByUsername", String.class);
        assertNotNull(method.getAnnotation(org.springframework.transaction.annotation.Transactional.class));
    }

    @Test
    void testLoadUserByUsernameRepositoryInteraction() {
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(user));

        userDetailsService.loadUserByUsername("testuser");

        // Verify that findByUsername is called exactly once
        verify(userRepository, times(1)).findByUsername("testuser");
        verify(userRepository, never()).findByEmail(anyString());
        verify(userRepository, never()).findById(anyLong());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void testLoadUserByUsernameMultipleCalls() {
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(user));

        userDetailsService.loadUserByUsername("testuser");
        userDetailsService.loadUserByUsername("testuser");

        // Verify that findByUsername is called twice
        verify(userRepository, times(2)).findByUsername("testuser");
    }
}
