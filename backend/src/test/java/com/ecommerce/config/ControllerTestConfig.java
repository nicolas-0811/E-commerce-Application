package com.ecommerce.config;

import com.ecommerce.security.AuthTokenFilter;
import com.ecommerce.security.JwtUtils;
import com.ecommerce.security.UserDetailsServiceImpl;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@TestConfiguration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
public class ControllerTestConfig {

    @Bean
    @Primary
    public PasswordEncoder testPasswordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    @Primary
    public JwtUtils testJwtUtils() {
        JwtUtils jwtUtils = new JwtUtils();
        // Set test values for JWT configuration
        try {
            java.lang.reflect.Field secretField = JwtUtils.class.getDeclaredField("jwtSecret");
            secretField.setAccessible(true);
            secretField.set(jwtUtils, "testSecretKeyForJWTTokenGeneration123456789012345678901234567890");
            
            java.lang.reflect.Field expirationField = JwtUtils.class.getDeclaredField("jwtExpirationMs");
            expirationField.setAccessible(true);
            expirationField.set(jwtUtils, 86400000); // 24 hours
        } catch (Exception e) {
            // Fallback to default values
        }
        return jwtUtils;
    }

    @Bean
    @Primary
    public UserDetailsServiceImpl testUserDetailsService() {
        // For @WebMvcTest, we need to handle the case where UserRepository might not be available
        // This will be handled by Spring's autowiring if the repository is available
        return new UserDetailsServiceImpl();
    }

    @Bean
    @Primary
    public AuthTokenFilter testAuthTokenFilter(JwtUtils jwtUtils, UserDetailsServiceImpl userDetailsService) {
        AuthTokenFilter filter = new AuthTokenFilter();
        // Set dependencies using reflection
        try {
            java.lang.reflect.Field jwtUtilsField = AuthTokenFilter.class.getDeclaredField("jwtUtils");
            jwtUtilsField.setAccessible(true);
            jwtUtilsField.set(filter, jwtUtils);
            
            java.lang.reflect.Field userDetailsServiceField = AuthTokenFilter.class.getDeclaredField("userDetailsService");
            userDetailsServiceField.setAccessible(true);
            userDetailsServiceField.set(filter, userDetailsService);
        } catch (Exception e) {
            // Fallback - dependencies might be autowired
        }
        return filter;
    }

    @Bean
    @Primary
    public DaoAuthenticationProvider testAuthenticationProvider(UserDetailsServiceImpl userDetailsService, PasswordEncoder passwordEncoder) {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder);
        return authProvider;
    }

    @Bean
    @Primary
    public SecurityFilterChain testSecurityFilterChain(HttpSecurity http, AuthTokenFilter authTokenFilter, DaoAuthenticationProvider authProvider) throws Exception {
        http.cors(cors -> cors.disable())
            .csrf(csrf -> csrf.disable())
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> 
                auth.requestMatchers("/api/auth/**").permitAll()
                    .requestMatchers("/api/products/**").permitAll()
                    .requestMatchers("/api/users/register").permitAll()
                    .requestMatchers("/api/orders/**").hasAnyRole("CUSTOMER", "ADMIN")
                    .requestMatchers("/api/users/**").hasRole("ADMIN")
                    .anyRequest().authenticated()
            );

        http.authenticationProvider(authProvider);
        http.addFilterBefore(authTokenFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
