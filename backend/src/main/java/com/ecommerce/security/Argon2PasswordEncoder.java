package com.ecommerce.security;

import com.ecommerce.util.PasswordUtils;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Spring Security PasswordEncoder implementation using Argon2
 */
public class Argon2PasswordEncoder implements PasswordEncoder {

    @Override
    public String encode(CharSequence rawPassword) {
        return PasswordUtils.hashPassword(rawPassword.toString());
    }

    @Override
    public boolean matches(CharSequence rawPassword, String encodedPassword) {
        return PasswordUtils.verifyPassword(rawPassword.toString(), encodedPassword);
    }
}
