package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import program.DatabaseHelper;
import program.Dokter; // TAMBAHAN DOKTER
import program.Owner;
import program.User;


public class UserDAO implements CrudDAO<User>{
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
    public boolean simpan(User data) throws SQLException {
        if (data instanceof Owner) return registrasi((Owner) data);
        throw new UnsupportedOperationException("Hanya Owner yang didukung di modul ini");
    }
}