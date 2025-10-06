package com.ecommerce.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
public class JwtUtilsTest {

    @InjectMocks
    private JwtUtils jwtUtils;

    private UserDetailsImpl userDetails;
    private Authentication authentication;

    @BeforeEach
    void setUp() {
        // Set up test values using reflection
        ReflectionTestUtils.setField(jwtUtils, "jwtSecret", "testSecretKeyForJwtTokenGenerationAndValidationThatIsLongEnoughForHS512Algorithm");
        ReflectionTestUtils.setField(jwtUtils, "jwtExpirationMs", 86400000); // 24 hours

        userDetails = new UserDetailsImpl(1L, "testuser", "test@example.com", "password", 
                Arrays.asList(new SimpleGrantedAuthority("ROLE_CUSTOMER")));
        authentication = new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
    }

    @Test
    void testGenerateJwtToken() {
        String token = jwtUtils.generateJwtToken(authentication);

        assertNotNull(token);
        assertFalse(token.isEmpty());
        
        // Verify token structure (should have 3 parts separated by dots)
        String[] parts = token.split("\\.");
        assertEquals(3, parts.length);
    }

    @Test
    void testGenerateTokenFromUsername() {
        String username = "testuser";
        String token = jwtUtils.generateTokenFromUsername(username);

        assertNotNull(token);
        assertFalse(token.isEmpty());
        
        // Verify token structure
        String[] parts = token.split("\\.");
        assertEquals(3, parts.length);
    }

    @Test
    void testGetUserNameFromJwtToken() {
        String token = jwtUtils.generateJwtToken(authentication);
        String username = jwtUtils.getUserNameFromJwtToken(token);

        assertEquals("testuser", username);
    }

    @Test
    void testGetUserNameFromTokenGeneratedFromUsername() {
        String username = "testuser";
        String token = jwtUtils.generateTokenFromUsername(username);
        String extractedUsername = jwtUtils.getUserNameFromJwtToken(token);

        assertEquals(username, extractedUsername);
    }

    @Test
    void testValidateJwtTokenWithValidToken() {
        String token = jwtUtils.generateJwtToken(authentication);
        boolean isValid = jwtUtils.validateJwtToken(token);

        assertTrue(isValid);
    }

    @Test
    void testValidateJwtTokenWithInvalidToken() {
        String invalidToken = "invalid.token.here";
        boolean isValid = jwtUtils.validateJwtToken(invalidToken);

        assertFalse(isValid);
    }

    @Test
    void testValidateJwtTokenWithNullToken() {
        boolean isValid = jwtUtils.validateJwtToken(null);

        assertFalse(isValid);
    }

    @Test
    void testValidateJwtTokenWithEmptyToken() {
        boolean isValid = jwtUtils.validateJwtToken("");

        assertFalse(isValid);
    }

    @Test
    void testValidateJwtTokenWithMalformedToken() {
        String malformedToken = "not.a.valid.jwt.token";
        boolean isValid = jwtUtils.validateJwtToken(malformedToken);

        assertFalse(isValid);
    }

    @Test
    void testValidateJwtTokenWithExpiredToken() {
        // Set a very short expiration time (1ms)
        ReflectionTestUtils.setField(jwtUtils, "jwtExpirationMs", 1);
        
        String token = jwtUtils.generateJwtToken(authentication);
        
        // Wait for token to expire
        try {
            Thread.sleep(10);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        boolean isValid = jwtUtils.validateJwtToken(token);

        assertFalse(isValid);
    }

    @Test
    void testValidateJwtTokenWithWrongSecret() {
        String token = jwtUtils.generateJwtToken(authentication);
        
        // Change the secret key to a different but valid length key
        ReflectionTestUtils.setField(jwtUtils, "jwtSecret", "differentSecretKeyForJwtTokenGenerationThatIsLongEnoughForHS512Algorithm");
        
        // Should throw SignatureException when validating with wrong secret
        assertThrows(Exception.class, () -> {
            jwtUtils.validateJwtToken(token);
        });
    }

    @Test
    void testTokenConsistency() {
        String token1 = jwtUtils.generateJwtToken(authentication);
        
        // Add delay to ensure different timestamps (JWT uses second precision)
        try {
            Thread.sleep(1100); // Wait more than 1 second
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        String token2 = jwtUtils.generateJwtToken(authentication);

        // Tokens should be different due to different issued times
        assertNotEquals(token1, token2);
        
        // But both should be valid and extract the same username
        assertTrue(jwtUtils.validateJwtToken(token1));
        assertTrue(jwtUtils.validateJwtToken(token2));
        assertEquals("testuser", jwtUtils.getUserNameFromJwtToken(token1));
        assertEquals("testuser", jwtUtils.getUserNameFromJwtToken(token2));
    }

    @Test
    void testGenerateTokenWithDifferentUsers() {
        UserDetailsImpl userDetails2 = new UserDetailsImpl(2L, "testuser2", "test2@example.com", "password", 
                Arrays.asList(new SimpleGrantedAuthority("ROLE_ADMIN")));
        Authentication authentication2 = new UsernamePasswordAuthenticationToken(userDetails2, null, userDetails2.getAuthorities());

        String token1 = jwtUtils.generateJwtToken(authentication);
        String token2 = jwtUtils.generateJwtToken(authentication2);

        assertNotEquals(token1, token2);
        assertEquals("testuser", jwtUtils.getUserNameFromJwtToken(token1));
        assertEquals("testuser2", jwtUtils.getUserNameFromJwtToken(token2));
    }

    @Test
    void testTokenWithSpecialCharactersInUsername() {
        String specialUsername = "test@user#123";
        String token = jwtUtils.generateTokenFromUsername(specialUsername);
        String extractedUsername = jwtUtils.getUserNameFromJwtToken(token);

        assertEquals(specialUsername, extractedUsername);
    }

    @Test
    void testTokenWithLongUsername() {
        String longUsername = "a".repeat(1000);
        String token = jwtUtils.generateTokenFromUsername(longUsername);
        String extractedUsername = jwtUtils.getUserNameFromJwtToken(token);

        assertEquals(longUsername, extractedUsername);
    }

    @Test
    void testGetUserNameFromJwtTokenWithInvalidToken() {
        String invalidToken = "invalid.token.here";

        assertThrows(Exception.class, () -> {
            jwtUtils.getUserNameFromJwtToken(invalidToken);
        });
    }

    @Test
    void testGetUserNameFromJwtTokenWithNullToken() {
        assertThrows(Exception.class, () -> {
            jwtUtils.getUserNameFromJwtToken(null);
        });
    }

    @Test
    void testGetUserNameFromJwtTokenWithEmptyToken() {
        assertThrows(Exception.class, () -> {
            jwtUtils.getUserNameFromJwtToken("");
        });
    }
}
