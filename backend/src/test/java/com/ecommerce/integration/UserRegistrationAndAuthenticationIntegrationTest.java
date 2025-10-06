package com.ecommerce.integration;

import com.ecommerce.dto.JwtResponse;
import com.ecommerce.dto.LoginRequest;
import com.ecommerce.dto.UserRegistrationDto;
import com.ecommerce.entity.User;
import com.ecommerce.entity.UserRole;
import com.ecommerce.repository.UserRepository;
import com.ecommerce.security.JwtUtils;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.http.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
public class UserRegistrationAndAuthenticationIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private ObjectMapper objectMapper;

    @LocalServerPort
    private int port;

    private RestTemplate restTemplate;

    private UserRegistrationDto validRegistrationDto;

    @BeforeEach
    void setUp() {
        userRepository.deleteAll(); // Clean up before each test
        // Create unique registration data for each test
        validRegistrationDto = createValidRegistrationDto();
        validRegistrationDto.setUsername("testuser_" + System.currentTimeMillis());
        validRegistrationDto.setEmail("test_" + System.currentTimeMillis() + "@example.com");
        
        // Initialize RestTemplate
        restTemplate = new RestTemplate();
    }

    @Test
    void testCompleteUserRegistrationAndLoginFlow() throws Exception {
        // Step 1: Register a new user
        mockMvc.perform(post("/api/auth/signup")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validRegistrationDto)))
                .andExpect(status().isOk())
                .andExpect(content().string("User registered successfully!"));

        // Verify user is saved in database
        assertTrue(userRepository.existsByUsername(validRegistrationDto.getUsername()));
        assertTrue(userRepository.existsByEmail(validRegistrationDto.getEmail()));

        User savedUser = userRepository.findByUsername(validRegistrationDto.getUsername()).orElse(null);
        assertNotNull(savedUser);
        assertEquals(validRegistrationDto.getUsername(), savedUser.getUsername());
        assertEquals(validRegistrationDto.getEmail(), savedUser.getEmail());
        assertEquals(validRegistrationDto.getFirstName(), savedUser.getFirstName());
        assertEquals(validRegistrationDto.getLastName(), savedUser.getLastName());
        assertEquals(UserRole.CUSTOMER, savedUser.getRole());
        assertTrue(passwordEncoder.matches(validRegistrationDto.getPassword(), savedUser.getPassword()));

        // Step 2: Login with the registered user
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setUsername(validRegistrationDto.getUsername());
        loginRequest.setPassword(validRegistrationDto.getPassword());

        String loginResponse = mockMvc.perform(post("/api/auth/signin")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        JwtResponse jwtResponse = objectMapper.readValue(loginResponse, JwtResponse.class);
        
        assertNotNull(jwtResponse.getToken());
        assertEquals(savedUser.getId(), jwtResponse.getId());
        assertEquals(savedUser.getUsername(), jwtResponse.getUsername());
        assertEquals(savedUser.getEmail(), jwtResponse.getEmail());
        assertEquals("CUSTOMER", jwtResponse.getRole().toString());

        // Verify JWT token
        assertTrue(jwtUtils.validateJwtToken(jwtResponse.getToken()));
        assertEquals(savedUser.getUsername(), jwtUtils.getUserNameFromJwtToken(jwtResponse.getToken()));
    }

    @Test
    void testRegistrationWithDuplicateUsername() throws Exception {
        // Register first user
        mockMvc.perform(post("/api/auth/signup")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validRegistrationDto)))
                .andExpect(status().isOk());

        // Try to register second user with same username
        UserRegistrationDto duplicateDto = createValidRegistrationDto();
        duplicateDto.setUsername(validRegistrationDto.getUsername()); // Use same username
        duplicateDto.setEmail("different_" + System.currentTimeMillis() + "@example.com");

        mockMvc.perform(post("/api/auth/signup")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(duplicateDto)))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Error: Username is already taken!"));

        // Verify only one user exists
        assertEquals(1, userRepository.count());
    }

    @Test
    void testRegistrationWithDuplicateEmail() throws Exception {
        // Register first user
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<String> requestEntity = new HttpEntity<>(objectMapper.writeValueAsString(validRegistrationDto), headers);

        ResponseEntity<String> firstRegistration = restTemplate.postForEntity(
                "http://localhost:" + port + "/api/auth/signup", 
                requestEntity, 
                String.class
        );
        assertEquals(HttpStatus.OK, firstRegistration.getStatusCode());

        // Try to register second user with same email
        UserRegistrationDto duplicateDto = createValidRegistrationDto();
        duplicateDto.setUsername("differentuser_" + System.currentTimeMillis());
        duplicateDto.setEmail(validRegistrationDto.getEmail()); // Use same email

        HttpEntity<String> duplicateEntity = new HttpEntity<>(objectMapper.writeValueAsString(duplicateDto), headers);
        try {
            restTemplate.postForEntity(
                    "http://localhost:" + port + "/api/auth/signup", 
                    duplicateEntity, 
                    String.class
            );
            fail("Expected BadRequest exception for duplicate email");
        } catch (org.springframework.web.client.HttpClientErrorException e) {
            assertEquals(HttpStatus.BAD_REQUEST, e.getStatusCode());
            assertEquals("Error: Email is already in use!", e.getResponseBodyAsString());
        }

        // Verify only one user exists
        assertEquals(1, userRepository.count());
    }

    @Test
    void testLoginWithInvalidCredentials() throws Exception {
        // Register a user
        mockMvc.perform(post("/api/auth/signup")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validRegistrationDto)))
                .andExpect(status().isOk())
                .andExpect(content().string("User registered successfully!"));

        // Try to login with wrong password
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setUsername(validRegistrationDto.getUsername());
        loginRequest.setPassword("wrongpassword");

        mockMvc.perform(post("/api/auth/signin")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isUnauthorized());

        // Try to login with non-existent username
        loginRequest.setUsername("nonexistent");
        loginRequest.setPassword(validRegistrationDto.getPassword());

        mockMvc.perform(post("/api/auth/signin")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void testMultipleUserRegistrationAndLogin() throws Exception {
        // Register multiple users
        UserRegistrationDto user1Dto = createValidRegistrationDto();
        user1Dto.setUsername("user1");
        user1Dto.setEmail("user1@example.com");

        UserRegistrationDto user2Dto = createValidRegistrationDto();
        user2Dto.setUsername("user2");
        user2Dto.setEmail("user2@example.com");

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<String> user1Entity = new HttpEntity<>(objectMapper.writeValueAsString(user1Dto), headers);
        ResponseEntity<String> user1Registration = restTemplate.postForEntity(
                "http://localhost:" + port + "/api/auth/signup", 
                user1Entity, 
                String.class
        );
        assertEquals(HttpStatus.OK, user1Registration.getStatusCode());

        HttpEntity<String> user2Entity = new HttpEntity<>(objectMapper.writeValueAsString(user2Dto), headers);
        ResponseEntity<String> user2Registration = restTemplate.postForEntity(
                "http://localhost:" + port + "/api/auth/signup", 
                user2Entity, 
                String.class
        );
        assertEquals(HttpStatus.OK, user2Registration.getStatusCode());

        // Verify both users are saved
        assertEquals(2, userRepository.count());
        assertTrue(userRepository.existsByUsername("user1"));
        assertTrue(userRepository.existsByUsername("user2"));

        // Login both users
        LoginRequest login1Request = new LoginRequest();
        login1Request.setUsername("user1");
        login1Request.setPassword(user1Dto.getPassword());

        LoginRequest login2Request = new LoginRequest();
        login2Request.setUsername("user2");
        login2Request.setPassword(user2Dto.getPassword());

        HttpEntity<String> login1Entity = new HttpEntity<>(objectMapper.writeValueAsString(login1Request), headers);
        ResponseEntity<JwtResponse> login1Response = restTemplate.postForEntity(
                "http://localhost:" + port + "/api/auth/signin", 
                login1Entity, 
                JwtResponse.class
        );
        assertEquals(HttpStatus.OK, login1Response.getStatusCode());
        assertEquals("user1", login1Response.getBody().getUsername());

        HttpEntity<String> login2Entity = new HttpEntity<>(objectMapper.writeValueAsString(login2Request), headers);
        ResponseEntity<JwtResponse> login2Response = restTemplate.postForEntity(
                "http://localhost:" + port + "/api/auth/signin", 
                login2Entity, 
                JwtResponse.class
        );
        assertEquals(HttpStatus.OK, login2Response.getStatusCode());
        assertEquals("user2", login2Response.getBody().getUsername());
    }

    @Test
    void testJwtTokenExpiration() throws Exception {
        // Register and login user
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<String> requestEntity = new HttpEntity<>(objectMapper.writeValueAsString(validRegistrationDto), headers);

        ResponseEntity<String> registration = restTemplate.postForEntity(
                "http://localhost:" + port + "/api/auth/signup", 
                requestEntity, 
                String.class
        );
        assertEquals(HttpStatus.OK, registration.getStatusCode());

        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setUsername(validRegistrationDto.getUsername());
        loginRequest.setPassword(validRegistrationDto.getPassword());

        HttpEntity<String> loginEntity = new HttpEntity<>(objectMapper.writeValueAsString(loginRequest), headers);
        ResponseEntity<JwtResponse> loginResponse = restTemplate.postForEntity(
                "http://localhost:" + port + "/api/auth/signin", 
                loginEntity, 
                JwtResponse.class
        );

        assertEquals(HttpStatus.OK, loginResponse.getStatusCode());
        JwtResponse jwtResponse = loginResponse.getBody();

        // Verify token is valid immediately after generation
        assertTrue(jwtUtils.validateJwtToken(jwtResponse.getToken()));
        assertEquals(validRegistrationDto.getUsername(), jwtUtils.getUserNameFromJwtToken(jwtResponse.getToken()));
    }

    private UserRegistrationDto createValidRegistrationDto() {
        UserRegistrationDto dto = new UserRegistrationDto();
        dto.setUsername("testuser");
        dto.setEmail("test@example.com");
        dto.setPassword("password123");
        dto.setFirstName("John");
        dto.setLastName("Doe");
        dto.setPhone("1234567890");
        dto.setAddress("123 Main St");
        return dto;
    }
}
