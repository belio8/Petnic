package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import program.DatabaseHelper;
import program.Obat;

public class ObatDAO implements CrudDAO<Obat> {

    @Override
    public List<Obat> ambilSemua() throws SQLException {
        String sql = "SELECT id_obat, nama_obat, harga FROM obat ORDER BY nama_obat";
        List<Obat> hasil = new ArrayList<>();
        try (Connection con = DatabaseHelper.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                hasil.add(new Obat(
                        rs.getInt("id_obat"),
                        rs.getString("nama_obat"),
                        rs.getDouble("harga")
                ));
            }
        }
        return hasil;
    }

    @Override
    public boolean simpan(Obat data) throws SQLException {
        String sql = "INSERT INTO obat (nama_obat, harga) VALUES (?, ?)";
        try (Connection con = DatabaseHelper.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, data.getNamaObat());
            ps.setDouble(2, data.getHarga());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean ubah(Obat data) throws SQLException {
        String sql = "UPDATE obat SET nama_obat = ?, harga = ? WHERE id_obat = ?";
        try (Connection con = DatabaseHelper.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, data.getNamaObat());
            ps.setDouble(2, data.getHarga());
            ps.setInt(3, data.getIdObat());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean hapus(int id) throws SQLException {
        String sql = "DELETE FROM obat WHERE id_obat = ?";
        try (Connection con = DatabaseHelper.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }
}
