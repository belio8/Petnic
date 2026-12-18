package dao;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/** Hash password dengan SHA-256 (hex huruf kecil), sama dengan SHA2(teks, 256) di MySQL. */
public final class PasswordUtil {
    private PasswordUtil() {}

    public static String hash(String teks) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] h = md.digest(teks.getBytes(StandardCharsets.UTF_8));
            return String.format("%064x", new BigInteger(1, h));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 tidak tersedia", e);
        }
    }
}
