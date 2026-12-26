
package com.bankatm.service;

import java.security.MessageDigest;
import java.security.SecureRandom;
import java.security.spec.KeySpec;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class PinUtil {

    private static final int ITERATIONS = 120000;
    private static final int KEY_LENGTH = 256;

    // Generate PIN hash
    public static String hashPin(String pin) throws Exception {

        byte[] salt = new byte[16];

        SecureRandom random = new SecureRandom();
        random.nextBytes(salt);

        KeySpec spec = new PBEKeySpec(
                pin.toCharArray(),
                salt,
                ITERATIONS,
                KEY_LENGTH
        );

        PBEKeySpec pbeSpec = (PBEKeySpec) spec;

        try {
            SecretKeyFactory factory =
                    SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");

            byte[] hash = factory.generateSecret(spec).getEncoded();

            return Base64.getEncoder().encodeToString(salt)
                    + ":"
                    + Base64.getEncoder().encodeToString(hash);

        } finally {
            pbeSpec.clearPassword();
        }
    }

    // Verify entered PIN
    public static boolean verifyPin(
            String enteredPin, String storedValue) throws Exception {

        String[] parts = storedValue.split(":", 2);

        if (parts.length != 2) {
            return false;
        }

        byte[] salt = Base64.getDecoder().decode(parts[0]);
        byte[] storedHash = Base64.getDecoder().decode(parts[1]);

        PBEKeySpec spec = new PBEKeySpec(
                enteredPin.toCharArray(),
                salt,
                ITERATIONS,
                KEY_LENGTH
        );

        try {
            SecretKeyFactory factory =
                    SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");

            byte[] enteredHash = factory.generateSecret(spec).getEncoded();

            return MessageDigest.isEqual(storedHash, enteredHash);

        } finally {
            spec.clearPassword();
        }
    }
}

    	   
