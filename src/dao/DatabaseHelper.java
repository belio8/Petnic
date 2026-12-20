package dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Satu-satunya tempat yang tahu cara terhubung ke MySQL.
 * Kalau user/password MySQL-mu beda, ubah di sini saja.
 */
public class DatabaseHelper {
    private static final String URL =
            System.getProperty("db.url", "jdbc:mysql://localhost:3306/klinik_hewan");
    private static final String USER = "root";
    private static final String PASS = "";

    /** Membuka koneksi baru. Pemanggil wajib menutupnya (cara mudah: try-with-resources). */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }
}
