package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import program.DatabaseHelper;
import program.Perawatan;

public class PerawatanDAO implements CrudDAO<Perawatan> {

    @Override
    public List<Perawatan> ambilSemua() throws SQLException {
        String sql = "SELECT id_perawatan, nama_perawatan, harga FROM perawatan ORDER BY nama_perawatan";
        List<Perawatan> hasil = new ArrayList<>();
        try (Connection con = DatabaseHelper.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                hasil.add(new Perawatan(
                        rs.getInt("id_perawatan"),
                        rs.getString("nama_perawatan"),
                        rs.getDouble("harga")
                ));
            }
        }
        return hasil;
    }

    @Override
    public boolean simpan(Perawatan data) throws SQLException {
        String sql = "INSERT INTO perawatan (nama_perawatan, harga) VALUES (?, ?)";
        try (Connection con = DatabaseHelper.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, data.getNamaPerawatan());
            ps.setDouble(2, data.getHarga());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean ubah(Perawatan data) throws SQLException {
        String sql = "UPDATE perawatan SET nama_perawatan = ?, harga = ? WHERE id_perawatan = ?";
        try (Connection con = DatabaseHelper.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, data.getNamaPerawatan());
            ps.setDouble(2, data.getHarga());
            ps.setInt(3, data.getIdPerawatan());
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
}
