package Ap.Sut.model.util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

public class HashUtil {

    private static final String ALGORITHM = "SHA-256";
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    /**
     * Hash a string using SHA-256
     * @param input The string to hash
     * @return The hashed string in hexadecimal format
     */
    public static String sha256(String input) {
        if (input == null) {
            return null;
        }
        try {
            MessageDigest digest = MessageDigest.getInstance(ALGORITHM);
            byte[] hash = digest.digest(input.getBytes());
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 algorithm not found.", e);
        }
    }

    /**
     * Hash a string with salt
     * @param input The string to hash
     * @param salt The salt to add
     * @return The hashed string
     */
    public static String sha256WithSalt(String input, String salt) {
        return sha256(input + salt);
    }

    /**
     * Generate a random salt
     * @return A random salt string
     */
    public static String generateSalt() {
        byte[] salt = new byte[16];
        SECURE_RANDOM.nextBytes(salt);
        return Base64.getEncoder().encodeToString(salt);
    }

    /**
     * Hash a password with a salt
     * @param password The password
     * @param salt The salt
     * @return The hashed password
     */
    public static String hashPassword(String password, String salt) {
        return sha256WithSalt(password, salt);
    }

    /**
     * Verify a password against a hash
     * @param password The password to verify
     * @param salt The salt used
     * @param hash The hash to compare against
     * @return true if the password matches
     */
    public static boolean verifyPassword(String password, String salt, String hash) {
        String computedHash = hashPassword(password, salt);
        return computedHash.equals(hash);
    }

    /**
     * Compare two hashes securely (constant time)
     * @param hash1 First hash
     * @param hash2 Second hash
     * @return true if they are equal
     */
    public static boolean compareHashes(String hash1, String hash2) {
        if (hash1 == null || hash2 == null) {
            return false;
        }
        if (hash1.length() != hash2.length()) {
            return false;
        }

        int result = 0;
        for (int i = 0; i < hash1.length(); i++) {
            result |= hash1.charAt(i) ^ hash2.charAt(i);
        }
        return result == 0;
    }
}
