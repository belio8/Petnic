package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import model.Perawatan;

/** DAO untuk tabel perawatan. Polanya sama persis dengan ObatDAO. */
public class PerawatanDAO implements CrudDAO<Perawatan> {

    @Override
    public boolean simpan(Perawatan p) throws SQLException {
        String sql = "INSERT INTO perawatan (nama_perawatan, harga) VALUES (?, ?)";
        try (Connection con = DatabaseHelper.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, p.getNamaPerawatan());
            ps.setDouble(2, p.getHarga());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean ubah(Perawatan p) throws SQLException {
        String sql = "UPDATE perawatan SET nama_perawatan = ?, harga = ? WHERE id_perawatan = ?";
        try (Connection con = DatabaseHelper.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, p.getNamaPerawatan());
            ps.setDouble(2, p.getHarga());
            ps.setInt(3, p.getIdPerawatan());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean hapus(int id) throws SQLException {
        String sql = "DELETE FROM perawatan WHERE id_perawatan = ?";
        try (Connection con = DatabaseHelper.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public List<Perawatan> ambilSemua() throws SQLException {
        String sql = "SELECT id_perawatan, nama_perawatan, harga FROM perawatan ORDER BY nama_perawatan";
        List<Perawatan> hasil = new ArrayList<>();
        try (Connection con = DatabaseHelper.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.add(new Perawatan(rs.getInt("id_perawatan"),
                        rs.getString("nama_perawatan"),
                        rs.getDouble("harga")));
            }
        }
        return hasil;
    }
}
