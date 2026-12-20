package dao;

import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Mengubah password menjadi hash SHA-256 supaya password asli tidak tersimpan di database.
 * Hasilnya sama dengan SHA2(teks, 256) milik MySQL (yang dipakai di file .sql).
 */
public final class PasswordUtil {
    private PasswordUtil() {
    }

    public static String hash(String teks) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hasil = md.digest(teks.getBytes(StandardCharsets.UTF_8));
            return String.format("%064x", new BigInteger(1, hasil));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 tidak tersedia", e);
        }
    }
}
