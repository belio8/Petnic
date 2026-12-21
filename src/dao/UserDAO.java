package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import model.Admin;
import model.Dokter;
import model.Owner;
import model.User;

/**
 * DAO untuk akun pengguna. Data user dipecah di database:
 * tabel users (data umum) + tabel owner / dokter / admin (data khusus per role).
 * Jadi menyimpan satu user berarti mengisi DUA tabel; keduanya harus berhasil bersama (transaksi).
 */
public class UserDAO implements CrudDAO<User> {

    // Bagian awal SQL yang dipakai berulang. LEFT JOIN owner dipakai untuk mengambil alamat.
    private static final String SELECT_USER =
            "SELECT u.id_user, u.username, u.password, u.nama, u.no_telepon, u.role, o.alamat "
          + "FROM users u LEFT JOIN owner o ON o.id_user = u.id_user ";

    /** Login: mengembalikan User (Owner/Dokter/Admin sesuai role), atau null kalau salah. */
    public User login(String username, String password) throws SQLException {
        String sql = SELECT_USER + "WHERE u.username = ? AND u.password = ?";
        try (Connection con = DatabaseHelper.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, PasswordUtil.hash(password));   // yang dibandingkan adalah hash-nya
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? buatUser(rs) : null;
            }
        }
    }

    /** Registrasi owner baru. false = username sudah dipakai. */
    public boolean registrasi(Owner owner) throws SQLException {
        try {
            return simpan(owner);
        } catch (SQLIntegrityConstraintViolationException e) {
            return false;                                   // username UNIQUE bentrok
        }
    }

    @Override
    public boolean simpan(User u) throws SQLException {
        try (Connection con = DatabaseHelper.getConnection()) {
            con.setAutoCommit(false);                       // mulai transaksi
            try {
                // 1. tabel users
                String sql = "INSERT INTO users (username, password, nama, no_telepon, role) VALUES (?, ?, ?, ?, ?)";
                try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, u.getUsername());
                    ps.setString(2, u.getPassword());
                    ps.setString(3, u.getNama());
                    ps.setString(4, u.getNoTelepon());
                    ps.setString(5, u.getRole());
                    ps.executeUpdate();
                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        rs.next();
                        u.setIdUser(rs.getInt(1));          // id yang dibuat database
                    }
                }
                // 2. tabel khusus role
                if (u instanceof Owner) {
                    try (PreparedStatement ps = con.prepareStatement(
                            "INSERT INTO owner (id_user, alamat) VALUES (?, ?)")) {
                        ps.setInt(1, u.getIdUser());
                        ps.setString(2, ((Owner) u).getAlamat());
                        ps.executeUpdate();
                    }
                } else {
                    String tabel = (u instanceof Dokter) ? "dokter" : "admin";
                    try (PreparedStatement ps = con.prepareStatement(
                            "INSERT INTO " + tabel + " (id_user) VALUES (?)")) {
                        ps.setInt(1, u.getIdUser());
                        ps.executeUpdate();
                    }
                }
                con.commit();                               // semua berhasil -> simpan permanen
                return true;
            } catch (SQLException e) {
                con.rollback();                             // ada yang gagal -> batalkan semua
                throw e;
            }
        }
    }

    /** Mengubah data user. Kalau password kosong, password lama tidak diubah. */
    @Override
    public boolean ubah(User u) throws SQLException {
        boolean gantiPassword = u.getPassword() != null && !u.getPassword().isEmpty();
        try (Connection con = DatabaseHelper.getConnection()) {
            con.setAutoCommit(false);
            try {
                String sql = "UPDATE users SET username = ?, nama = ?, no_telepon = ?"
                           + (gantiPassword ? ", password = ?" : "") + " WHERE id_user = ?";
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    int i = 1;
                    ps.setString(i++, u.getUsername());
                    ps.setString(i++, u.getNama());
                    ps.setString(i++, u.getNoTelepon());
                    if (gantiPassword) ps.setString(i++, u.getPassword());
                    ps.setInt(i, u.getIdUser());
                    ps.executeUpdate();
                }
                if (u instanceof Owner) {
                    try (PreparedStatement ps = con.prepareStatement(
                            "UPDATE owner SET alamat = ? WHERE id_user = ?")) {
                        ps.setString(1, ((Owner) u).getAlamat());
                        ps.setInt(2, u.getIdUser());
                        ps.executeUpdate();
                    }
                }
                con.commit();
                return true;
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }

    /**
     * Menghapus user. Baris di tabel owner/dokter/admin ikut terhapus otomatis (ON DELETE CASCADE).
     * Kalau user ini owner, semua hewannya (beserta riwayat dan tagihannya) dihapus dulu,
     * karena database menolak menghapus owner yang masih punya hewan.
     * Dokter yang sudah pernah mengisi rekam medis tetap tidak bisa dihapus (riwayat medis dijaga).
     */
    @Override
    public boolean hapus(int id) throws SQLException {
        try (Connection con = DatabaseHelper.getConnection()) {
            con.setAutoCommit(false);
            try {
                // 1. cari hewan milik user ini (kosong kalau bukan owner)
                List<Integer> idHewan = new ArrayList<>();
                try (PreparedStatement ps = con.prepareStatement("SELECT id_hewan FROM hewan WHERE id_user = ?")) {
                    ps.setInt(1, id);
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) idHewan.add(rs.getInt(1));
                    }
                }
                // 2. hapus tiap hewan beserta riwayatnya
                for (int h : idHewan) HewanDAO.hapusDalamTransaksi(con, h);

                // 3. baru hapus akunnya
                boolean ada;
                try (PreparedStatement ps = con.prepareStatement("DELETE FROM users WHERE id_user = ?")) {
                    ps.setInt(1, id);
                    ada = ps.executeUpdate() > 0;
                }
                con.commit();
                return ada;
            } catch (SQLException | RuntimeException e) {
                con.rollback();
                throw e;
            }
        }
    }

    @Override
    public List<User> ambilSemua() throws SQLException {
        List<User> hasil = new ArrayList<>();
        for (User u : ambilByRole("OWNER")) hasil.add(u);
        for (User u : ambilByRole("DOKTER")) hasil.add(u);
        for (User u : ambilByRole("ADMIN")) hasil.add(u);
        return hasil;
    }

    public List<Owner> ambilOwner() throws SQLException {
        List<Owner> hasil = new ArrayList<>();
        for (User u : ambilByRole("OWNER")) hasil.add((Owner) u);
        return hasil;
    }

    public List<Dokter> ambilDokter() throws SQLException {
        List<Dokter> hasil = new ArrayList<>();
        for (User u : ambilByRole("DOKTER")) hasil.add((Dokter) u);
        return hasil;
    }

    private List<User> ambilByRole(String role) throws SQLException {
        String sql = SELECT_USER + "WHERE u.role = ? ORDER BY u.nama";
        List<User> hasil = new ArrayList<>();
        try (Connection con = DatabaseHelper.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, role);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) hasil.add(buatUser(rs));
            }
        }
        return hasil;
    }

    /** Membuat objek yang tepat (Owner / Dokter / Admin) dari satu baris hasil query. */
    private User buatUser(ResultSet rs) throws SQLException {
        int id = rs.getInt("id_user");
        String username = rs.getString("username");
        String password = rs.getString("password");
        String nama = rs.getString("nama");
        String telepon = rs.getString("no_telepon");
        String role = rs.getString("role");

        if ("OWNER".equals(role)) {
            return new Owner(id, username, password, nama, telepon, rs.getString("alamat"));
        } else if ("DOKTER".equals(role)) {
            return new Dokter(id, username, password, nama, telepon);
        } else {
            return new Admin(id, username, password, nama, telepon);
        }
    }
}
