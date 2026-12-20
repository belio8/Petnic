package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import model.Obat;

/**
 * DAO = Data Access Object: class yang khusus mengurus SQL untuk satu jenis data.
 * Pola di tiap method: buka koneksi -> siapkan SQL -> isi tanda tanya (?) -> jalankan.
 * PreparedStatement dengan tanda tanya dipakai agar aman dari SQL injection.
 */
public class ObatDAO implements CrudDAO<Obat> {

    @Override
    public boolean simpan(Obat o) throws SQLException {
        String sql = "INSERT INTO obat (nama_obat, harga) VALUES (?, ?)";
        try (Connection con = DatabaseHelper.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, o.getNamaObat());
            ps.setDouble(2, o.getHarga());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean ubah(Obat o) throws SQLException {
        String sql = "UPDATE obat SET nama_obat = ?, harga = ? WHERE id_obat = ?";
        try (Connection con = DatabaseHelper.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, o.getNamaObat());
            ps.setDouble(2, o.getHarga());
            ps.setInt(3, o.getIdObat());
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

    @Override
    public List<Obat> ambilSemua() throws SQLException {
        String sql = "SELECT id_obat, nama_obat, harga FROM obat ORDER BY nama_obat";
        List<Obat> hasil = new ArrayList<>();
        try (Connection con = DatabaseHelper.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {                       // satu putaran = satu baris tabel
                hasil.add(new Obat(rs.getInt("id_obat"),
                        rs.getString("nama_obat"),
                        rs.getDouble("harga")));
            }
        }
        return hasil;
    }
}
