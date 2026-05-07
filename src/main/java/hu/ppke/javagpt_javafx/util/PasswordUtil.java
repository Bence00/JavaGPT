package hu.ppke.javagpt_javafx.util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Jelszó hasheléshez segédosztály.
 * SHA-256 algoritmust használ — egyirányú, visszafejthetetlen.
 */
public class PasswordUtil {

    private PasswordUtil() {}

    /**
     * SHA-256 hash-t számít a megadott jelszóból.
     *
     * @param password a plain text jelszó
     * @return a jelszó hexadecimális SHA-256 hash-e
     */
    public static String hash(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = digest.digest(password.getBytes());
            StringBuilder hex = new StringBuilder();
            for (byte b : hashBytes) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 nem elérhető", e);
        }
    }
}
