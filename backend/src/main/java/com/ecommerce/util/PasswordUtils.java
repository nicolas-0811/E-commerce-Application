package com.ecommerce.util;

import org.bouncycastle.crypto.generators.Argon2BytesGenerator;
import org.bouncycastle.crypto.params.Argon2Parameters;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Utility class for Argon2 password hashing
 */
public class PasswordUtils {

    private static final Logger logger = LoggerFactory.getLogger(PasswordUtils.class);
    private static final int SALT_LENGTH = 16;
    private static final int HASH_LENGTH = 32;
    private static final int PARALLELISM = 1;
    private static final int MEMORY = 65536; // 64 MB
    private static final int ITERATIONS = 3;

    /**
     * Hash a password using Argon2id
     * @param password the plain text password
     * @return the Argon2 hash string
     */
    public static String hashPassword(String password) {
        byte[] salt = generateSalt();
        byte[] hash = generateHash(password.toCharArray(), salt);
        
        // Encode parameters and hash
        String encodedHash = Base64.getEncoder().encodeToString(hash);
        
        return "$argon2id$v=" + Argon2Parameters.ARGON2_VERSION_13 + 
               "$m=" + (MEMORY / 1024) + ",t=" + ITERATIONS + ",p=" + PARALLELISM + 
               "$" + Base64.getEncoder().encodeToString(salt) + 
               "$" + encodedHash;
    }

    /**
     * Verify a password against an Argon2 hash
     * @param password the plain text password
     * @param encodedPassword the Argon2 hash string
     * @return true if the password matches, false otherwise
     */
    public static boolean verifyPassword(String password, String encodedPassword) {
        try {
            // Parse the encoded password
            String[] parts = encodedPassword.split("\\$");
            if (parts.length != 6 || !parts[1].equals("argon2id")) {
                return false;
            }
            
            // Extract parameters
            String memoryIterationsParallelism = parts[3]; // Remove "m="
            String[] mip = memoryIterationsParallelism.split(",");
            int memory = Integer.parseInt(mip[0].substring(2)) * 1024; // Convert KB to bytes
            int iterations = Integer.parseInt(mip[1].substring(2));
            int parallelism = Integer.parseInt(mip[2].substring(2));
            
            // Extract salt and hash
            byte[] salt = Base64.getDecoder().decode(parts[4]);
            byte[] storedHash = Base64.getDecoder().decode(parts[5]);
            
            // Generate hash with same parameters
            byte[] computedHash = generateHash(password.toCharArray(), salt, 
                    memory, iterations, parallelism);
            
            // Compare hashes
            return java.util.Arrays.equals(storedHash, computedHash);
            
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Generate a random salt
     * @return random salt bytes
     */
    private static byte[] generateSalt() {
        byte[] salt = new byte[SALT_LENGTH];
        new SecureRandom().nextBytes(salt);
        return salt;
    }

    /**
     * Generate Argon2 hash with default parameters
     * @param password the password as char array
     * @param salt the salt bytes
     * @return the hash bytes
     */
    private static byte[] generateHash(char[] password, byte[] salt) {
        return generateHash(password, salt, MEMORY, ITERATIONS, PARALLELISM);
    }

    /**
     * Generate Argon2 hash with specified parameters
     * @param password the password as char array
     * @param salt the salt bytes
     * @param memory memory in bytes
     * @param iterations number of iterations
     * @param parallelism parallelism level
     * @return the hash bytes
     */
    private static byte[] generateHash(char[] password, byte[] salt, int memory, int iterations, int parallelism) {
        Argon2Parameters params = new Argon2Parameters.Builder(Argon2Parameters.ARGON2_id)
                .withVersion(Argon2Parameters.ARGON2_VERSION_13)
                .withIterations(iterations)
                .withMemoryAsKB(memory / 1024)
                .withParallelism(parallelism)
                .withSalt(salt)
                .build();

        Argon2BytesGenerator generator = new Argon2BytesGenerator();
        generator.init(params);
        
        byte[] hash = new byte[HASH_LENGTH];
        generator.generateBytes(password, hash);
        
        return hash;
    }

    /**
     * Main method for testing - generates hash for adminpwd
     */
    public static void main(String[] args) {
        String password = "adminpwd";
        String hash = hashPassword(password);
        
        logger.info("Password: {}", password);
        logger.info("Argon2 Hash: {}", hash);
        logger.info("Hash Length: {}", hash.length());
        
        // Verify it works
        boolean matches = verifyPassword(password, hash);
        logger.info("Verification: {}", matches);
    }
}
