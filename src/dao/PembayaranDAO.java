package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import program.ItemTagihan;
import program.Pembayaran;

public class PembayaranDAO implements CrudDAO<Pembayaran> {

    /** Semua tagihan milik hewan-hewan seorang owner; yang belum lunas tampil lebih dulu. */
    public List<Pembayaran> cariByOwner(int idOwner) throws SQLException {
        String sql = "SELECT pb.id_pembayaran, pb.id_pemeriksaan, p.tanggal, h.nama AS nama_hewan, "
                   + "pb.total_biaya, pb.metode_bayar, pb.tanggal_bayar, pb.status_lunas "
                   + "FROM pembayaran pb "
                   + "JOIN pemeriksaan p ON p.id_pemeriksaan = pb.id_pemeriksaan "
                   + "JOIN hewan h ON h.id_hewan = p.id_hewan "
                   + "WHERE h.id_user = ? "
                   + "ORDER BY pb.status_lunas ASC, p.tanggal DESC, pb.id_pembayaran DESC";
        List<Pembayaran> hasil = new ArrayList<>();
        try (Connection con = DatabaseHelper.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idOwner);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(new Pembayaran(
                            rs.getInt("id_pembayaran"),
                            rs.getInt("id_pemeriksaan"),
                            rs.getDate("tanggal"),
                            rs.getString("nama_hewan"),
                            rs.getDouble("total_biaya"),
                            rs.getString("metode_bayar"),
                            rs.getDate("tanggal_bayar"),
                            rs.getInt("status_lunas") == 1));
                }
            }
        }
        return hasil;
    }

    /** Rincian biaya: obat (harga x jumlah dari resep) dan perawatan yang dipilih. */
    public List<ItemTagihan> ambilRincian(int idPemeriksaan) throws SQLException {
        String sql = "SELECT 'Obat' AS jenis, ob.nama_obat AS nama, ob.harga AS harga, ro.jumlah AS jumlah "
                   + "FROM rekam_medis rm "
                   + "JOIN resep_obat ro ON ro.id_rekam_medis = rm.id_rekam_medis "
                   + "JOIN obat ob ON ob.id_obat = ro.id_obat "
                   + "WHERE rm.id_pemeriksaan = ? "
                   + "UNION ALL "
                   + "SELECT 'Perawatan', pr.nama_perawatan, pr.harga, 1 "
                   + "FROM pemeriksaan_perawatan pp "
                   + "JOIN perawatan pr ON pr.id_perawatan = pp.id_perawatan "
                   + "WHERE pp.id_pemeriksaan = ? "
                   + "ORDER BY 1, 2";
        List<ItemTagihan> hasil = new ArrayList<>();
        try (Connection con = DatabaseHelper.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idPemeriksaan);
            ps.setInt(2, idPemeriksaan);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(new ItemTagihan(rs.getString("jenis"), rs.getString("nama"),
                            rs.getDouble("harga"), rs.getInt("jumlah")));
                }
            }
        }
        return hasil;
    }

    /**
     * Menandai tagihan lunas. Hanya berhasil bila tagihan milik hewan si owner dan belum lunas,
     * sehingga tidak bisa dibayar dua kali atau dibayar oleh owner lain.
     */
    public boolean bayar(int idPembayaran, int idOwner, String metodeBayar) throws SQLException {
        String sql = "UPDATE pembayaran pb "
                   + "JOIN pemeriksaan p ON p.id_pemeriksaan = pb.id_pemeriksaan "
                   + "JOIN hewan h ON h.id_hewan = p.id_hewan "
                   + "SET pb.metode_bayar = ?, pb.tanggal_bayar = CURDATE(), pb.status_lunas = 1 "
                   + "WHERE pb.id_pembayaran = ? AND h.id_user = ? AND pb.status_lunas = 0";
        try (Connection con = DatabaseHelper.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, metodeBayar);
            ps.setInt(2, idPembayaran);
            ps.setInt(3, idOwner);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean simpan(Pembayaran data) {
        throw new UnsupportedOperationException(
                "Tagihan dibuat otomatis oleh DokterDAO.selesaikanLayanan()");
    }
}
