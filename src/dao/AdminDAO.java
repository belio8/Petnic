package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import program.DatabaseHelper;

public class AdminDAO {

    public List<Object[]> ambilDaftarPemeriksaan() throws SQLException {
        String sql = "SELECT p.id_pemeriksaan, p.tanggal, p.nomor_antrean, p.prioritas, p.status, "
                   + "h.nama AS nama_hewan, u.nama AS nama_owner, "
                   + "COALESCE(vb.total_biaya, 0) AS total_biaya, "
                   + "CASE WHEN pb.status_lunas = 1 THEN 'LUNAS' ELSE 'BELUM LUNAS' END AS status_bayar "
                   + "FROM pemeriksaan p "
                   + "JOIN hewan h ON h.id_hewan = p.id_hewan "
                   + "JOIN users u ON u.id_user = h.id_user "
                   + "LEFT JOIN v_total_biaya vb ON vb.id_pemeriksaan = p.id_pemeriksaan "
                   + "LEFT JOIN pembayaran pb ON pb.id_pemeriksaan = p.id_pemeriksaan "
                   + "ORDER BY p.tanggal DESC, FIELD(p.prioritas,'DARURAT','SEDANG','BIASA'), p.nomor_antrean";
        List<Object[]> hasil = new ArrayList<>();
        try (Connection con = DatabaseHelper.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                hasil.add(new Object[]{
                        rs.getInt("id_pemeriksaan"),
                        rs.getDate("tanggal"),
                        rs.getObject("nomor_antrean") == null ? "-" : rs.getInt("nomor_antrean"),
                        rs.getString("prioritas") == null ? "-" : rs.getString("prioritas"),
                        rs.getString("status"),
                        rs.getString("nama_hewan"),
                        rs.getString("nama_owner"),
                        rs.getDouble("total_biaya"),
                        rs.getString("status_bayar")
                });
            }
        }
        return hasil;
    }

    public boolean ubahPrioritas(int idPemeriksaan, String prioritas) throws SQLException {
        String sql = "UPDATE pemeriksaan SET prioritas = ? WHERE id_pemeriksaan = ?";
        try (Connection con = DatabaseHelper.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, prioritas);
            ps.setInt(2, idPemeriksaan);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean prosesPembayaran(int idPemeriksaan, double totalBiaya, String metodeBayar) throws SQLException {
        String sql = "INSERT INTO pembayaran (id_pemeriksaan, total_biaya, metode_bayar, tanggal_bayar, status_lunas) "
                   + "VALUES (?, ?, ?, CURDATE(), 1) "
                   + "ON DUPLICATE KEY UPDATE total_biaya = VALUES(total_biaya), "
                   + "metode_bayar = VALUES(metode_bayar), tanggal_bayar = CURDATE(), status_lunas = 1";
        try (Connection con = DatabaseHelper.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idPemeriksaan);
            ps.setDouble(2, totalBiaya);
            ps.setString(3, metodeBayar);
            return ps.executeUpdate() > 0;
        }
    }

    public List<Object[]> ambilLaporanPemasukan() throws SQLException {
        String sql = "SELECT tanggal_bayar, jumlah_transaksi, total_pemasukan "
                   + "FROM v_laporan_pemasukan ORDER BY tanggal_bayar DESC";
        List<Object[]> hasil = new ArrayList<>();
        try (Connection con = DatabaseHelper.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                hasil.add(new Object[]{
                        rs.getDate("tanggal_bayar"),
                        rs.getInt("jumlah_transaksi"),
                        rs.getDouble("total_pemasukan")
                });
            }
        }
        return hasil;
    }

    public double ambilTotalPemasukan() throws SQLException {
        String sql = "SELECT COALESCE(SUM(total_biaya), 0) AS total FROM pembayaran WHERE status_lunas = 1";
        try (Connection con = DatabaseHelper.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            return rs.next() ? rs.getDouble("total") : 0;
        }
    }
}
