package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import program.Admin;
import program.DatabaseHelper;
import program.Dokter;
import program.Owner;
import program.User;

public class UserDAO implements CrudDAO<User> {
    private static final int ERR_DUPLIKAT = 1062;

    public User login(String username, String password) throws SQLException {
        String sql = "SELECT u.id_user, u.username, u.password, u.nama, u.no_telepon, o.alamat "
                   + "FROM users u JOIN owner o ON o.id_user = u.id_user "
                   + "WHERE u.username = ? AND u.password = ? AND u.role = 'OWNER'";
        try (Connection con = DatabaseHelper.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, PasswordUtil.hash(password));
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                return new Owner(rs.getInt("id_user"), rs.getString("username"),
                        rs.getString("password"), rs.getString("nama"),
                        rs.getString("no_telepon"), rs.getString("alamat"));
            }
        }
    }

    public Dokter loginDokter(String username, String password) throws SQLException {
        String sql = "SELECT u.id_user, u.username, u.password, u.nama, u.no_telepon "
                   + "FROM users u JOIN dokter d ON d.id_user = u.id_user "
                   + "WHERE u.username = ? AND u.password = ? AND u.role = 'DOKTER'";
        try (Connection con = DatabaseHelper.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, PasswordUtil.hash(password));
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                return new Dokter(rs.getInt("id_user"), rs.getString("username"),
                        rs.getString("password"), rs.getString("nama"), rs.getString("no_telepon"));
            }
        }
    }

    public Admin loginAdmin(String username, String password) throws SQLException {
        String sql = "SELECT u.id_user, u.username, u.password, u.nama, u.no_telepon "
                   + "FROM users u JOIN admin a ON a.id_user = u.id_user "
                   + "WHERE u.username = ? AND u.password = ? AND u.role = 'ADMIN'";
        try (Connection con = DatabaseHelper.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, PasswordUtil.hash(password));
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                return new Admin(rs.getInt("id_user"), rs.getString("username"),
                        rs.getString("password"), rs.getString("nama"), rs.getString("no_telepon"));
            }
        }
    }

    public boolean usernameTerpakai(String username) throws SQLException {
        String sql = "SELECT 1 FROM users WHERE username = ?";
        try (Connection con = DatabaseHelper.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean registrasi(Owner owner) throws SQLException {
        String sqlUser = "INSERT INTO users (username, password, nama, no_telepon, role) "
                       + "VALUES (?, ?, ?, ?, 'OWNER')";
        String sqlOwner = "INSERT INTO owner (id_user, alamat) VALUES (?, ?)";
        try (Connection con = DatabaseHelper.getConnection()) {
            con.setAutoCommit(false);
            try {
                int id;
                try (PreparedStatement ps = con.prepareStatement(sqlUser, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, owner.getUsername());
                    ps.setString(2, PasswordUtil.hash(owner.getPassword()));
                    ps.setString(3, owner.getNama());
                    ps.setString(4, owner.getNoTelepon());
                    ps.executeUpdate();
                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (!rs.next()) throw new SQLException("ID user tidak terbentuk");
                        id = rs.getInt(1);
                    }
                }
                try (PreparedStatement ps = con.prepareStatement(sqlOwner)) {
                    ps.setInt(1, id);
                    ps.setString(2, owner.getAlamat());
                    ps.executeUpdate();
                }
                con.commit();
                owner.setIdUser(id);
                return true;
            } catch (SQLException e) {
                con.rollback();
                if (e.getErrorCode() == ERR_DUPLIKAT) return false;
                throw e;
            }
        }
    }

    @Override
    public List<User> ambilSemua() throws SQLException {
        String sql = "SELECT u.id_user, u.username, u.password, u.nama, u.no_telepon, u.role, o.alamat "
                   + "FROM users u LEFT JOIN owner o ON o.id_user = u.id_user "
                   + "ORDER BY u.role, u.nama";
        List<User> hasil = new ArrayList<>();
        try (Connection con = DatabaseHelper.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                String role = rs.getString("role");
                int id = rs.getInt("id_user");
                String username = rs.getString("username");
                String password = rs.getString("password");
                String nama = rs.getString("nama");
                String telp = rs.getString("no_telepon");
                if ("ADMIN".equals(role)) {
                    hasil.add(new Admin(id, username, password, nama, telp));
                } else if ("DOKTER".equals(role)) {
                    hasil.add(new Dokter(id, username, password, nama, telp));
                } else {
                    hasil.add(new Owner(id, username, password, nama, telp, rs.getString("alamat")));
                }
            }
        }
        return hasil;
    }

    public boolean tambahUser(String username, String password, String nama,
                              String noTelepon, String role, String alamat) throws SQLException {
        String sqlUser = "INSERT INTO users (username, password, nama, no_telepon, role) VALUES (?, ?, ?, ?, ?)";
        try (Connection con = DatabaseHelper.getConnection()) {
            con.setAutoCommit(false);
            try {
                int id;
                try (PreparedStatement ps = con.prepareStatement(sqlUser, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, username);
                    ps.setString(2, PasswordUtil.hash(password));
                    ps.setString(3, nama);
                    ps.setString(4, noTelepon);
                    ps.setString(5, role);
                    ps.executeUpdate();
                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (!rs.next()) throw new SQLException("ID user tidak terbentuk");
                        id = rs.getInt(1);
                    }
                }
                if ("OWNER".equals(role)) {
                    try (PreparedStatement ps = con.prepareStatement("INSERT INTO owner (id_user, alamat) VALUES (?, ?)")) {
                        ps.setInt(1, id);
                        ps.setString(2, alamat);
                        ps.executeUpdate();
                    }
                } else if ("DOKTER".equals(role)) {
                    try (PreparedStatement ps = con.prepareStatement("INSERT INTO dokter (id_user) VALUES (?)")) {
                        ps.setInt(1, id);
                        ps.executeUpdate();
                    }
                } else if ("ADMIN".equals(role)) {
                    try (PreparedStatement ps = con.prepareStatement("INSERT INTO admin (id_user) VALUES (?)")) {
                        ps.setInt(1, id);
                        ps.executeUpdate();
                    }
                }
                con.commit();
                return true;
            } catch (SQLException e) {
                con.rollback();
                if (e.getErrorCode() == ERR_DUPLIKAT) return false;
                throw e;
            }
        }
    }

    public boolean ubahUser(int idUser, String username, String passwordBaru,
                            String nama, String noTelepon, String role, String alamat) throws SQLException {
        boolean gantiPass = passwordBaru != null && !passwordBaru.trim().isEmpty();
        String sqlUser = gantiPass
                ? "UPDATE users SET username = ?, password = ?, nama = ?, no_telepon = ? WHERE id_user = ?"
                : "UPDATE users SET username = ?, nama = ?, no_telepon = ? WHERE id_user = ?";
        try (Connection con = DatabaseHelper.getConnection()) {
            con.setAutoCommit(false);
            try {
                try (PreparedStatement ps = con.prepareStatement(sqlUser)) {
                    int idx = 1;
                    ps.setString(idx++, username);
                    if (gantiPass) ps.setString(idx++, PasswordUtil.hash(passwordBaru));
                    ps.setString(idx++, nama);
                    ps.setString(idx++, noTelepon);
                    ps.setInt(idx, idUser);
                    ps.executeUpdate();
                }
                if ("OWNER".equals(role)) {
                    try (PreparedStatement ps = con.prepareStatement("UPDATE owner SET alamat = ? WHERE id_user = ?")) {
                        ps.setString(1, alamat);
                        ps.setInt(2, idUser);
                        ps.executeUpdate();
                    }
                }
                con.commit();
                return true;
            } catch (SQLException e) {
                con.rollback();
                if (e.getErrorCode() == ERR_DUPLIKAT) return false;
                throw e;
            }
        }
    }

    @Override
    public boolean hapus(int idUser) throws SQLException {
        String sql = "DELETE FROM users WHERE id_user = ?";
        try (Connection con = DatabaseHelper.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idUser);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean simpan(User data) throws SQLException {
        if (data instanceof Owner) return registrasi((Owner) data);
        return tambahUser(data.getUsername(), data.getPassword(), data.getNama(),
                data.getNoTelepon(), data.getRole(), null);
    }
}
