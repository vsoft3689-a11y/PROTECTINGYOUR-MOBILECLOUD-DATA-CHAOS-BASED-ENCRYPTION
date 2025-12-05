package com.encryption.service;

import org.springframework.stereotype.Service;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

@Service
public class ChaosEncryptionService {

    private static final String ALGORITHM = "AES";
    private static final int KEY_SIZE = 256;

    /**
     * Generates a chaos-based encryption key using logistic map
     * @param seed Initial seed value
     * @return Generated key
     */
    public String generateChaosKey(double seed) {
        double x = seed;
        byte[] keyBytes = new byte[KEY_SIZE / 8];
        
        // Use logistic map for chaos: x_n+1 = r * x_n * (1 - x_n)
        double r = 3.999; // Parameter that ensures chaotic behavior
        SecureRandom random = new SecureRandom();
        
        for (int i = 0; i < keyBytes.length; i++) {
            // Iterate logistic map
            for (int j = 0; j < 100; j++) {
                x = r * x * (1 - x);
            }
            // Convert to byte value
            keyBytes[i] = (byte) ((int) (x * 256) % 256);
            // Add randomness
            x = (x + random.nextDouble()) % 1.0;
        }
        
        return Base64.getEncoder().encodeToString(keyBytes);
    }

    /**
     * Generates a chaos-based key from user input and timestamp
     */
    public String generateDynamicKey(String username, long timestamp) {
        String combined = username + timestamp;
        MessageDigest digest;
        try {
            digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(combined.getBytes(StandardCharsets.UTF_8));
            double seed = (double) (hash[0] & 0xFF) / 256.0;
            return generateChaosKey(seed);
        } catch (Exception e) {
            throw new RuntimeException("Error generating chaos key", e);
        }
    }

    /**
     * Encrypts data using chaos-based key
     */
    public byte[] encrypt(byte[] data, String keyBase64) throws Exception {
        byte[] keyBytes = Base64.getDecoder().decode(keyBase64);
        SecretKeySpec secretKey = new SecretKeySpec(keyBytes, ALGORITHM);
        
        Cipher cipher = Cipher.getInstance("AES/ECB/PKCS5Padding");
        cipher.init(Cipher.ENCRYPT_MODE, secretKey);
        
        return cipher.doFinal(data);
    }

    /**
     * Decrypts data using chaos-based key
     */
    public byte[] decrypt(byte[] encryptedData, String keyBase64) throws Exception {
        byte[] keyBytes = Base64.getDecoder().decode(keyBase64);
        SecretKeySpec secretKey = new SecretKeySpec(keyBytes, ALGORITHM);
        
        Cipher cipher = Cipher.getInstance("AES/ECB/PKCS5Padding");
        cipher.init(Cipher.DECRYPT_MODE, secretKey);
        
        return cipher.doFinal(encryptedData);
    }

    /**
     * Encrypts a string and returns base64 encoded result
     */
    public String encryptString(String plainText, String keyBase64) throws Exception {
        byte[] encrypted = encrypt(plainText.getBytes(StandardCharsets.UTF_8), keyBase64);
        return Base64.getEncoder().encodeToString(encrypted);
    }

    /**
     * Decrypts a base64 encoded string
     */
    public String decryptString(String encryptedTextBase64, String keyBase64) throws Exception {
        byte[] encrypted = Base64.getDecoder().decode(encryptedTextBase64);
        byte[] decrypted = decrypt(encrypted, keyBase64);
        return new String(decrypted, StandardCharsets.UTF_8);
    }

    /**
     * Hash a string for secure storage (e.g., search queries)
     */
    public String hashString(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(input.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(hash);
        } catch (Exception e) {
            throw new RuntimeException("Error hashing string", e);
        }
    }
}
