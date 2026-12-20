package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import model.Pembayaran;
import model.Pemeriksaan;

/** DAO untuk tagihan/pembayaran. */
public class PembayaranDAO implements CrudDAO<Pembayaran> {

    // Data pembayaran + data pemeriksaan (hewan, owner) sekaligus, memakai potongan SQL milik PemeriksaanDAO.
    private static final String SELECT_PEMBAYARAN =
            "SELECT pb.id_pembayaran, pb.total_biaya, pb.metode_bayar, pb.tanggal_bayar, pb.status_lunas, "
          + PemeriksaanDAO.KOLOM
          + " FROM pembayaran pb JOIN pemeriksaan p ON p.id_pemeriksaan = pb.id_pemeriksaan"
          + PemeriksaanDAO.GABUNG;

    @Override
    public boolean simpan(Pembayaran b) throws SQLException {
        String sql = "INSERT INTO pembayaran (id_pemeriksaan, total_biaya, metode_bayar, tanggal_bayar, status_lunas) "
                   + "VALUES (?, ?, ?, ?, ?)";
        try (Connection con = DatabaseHelper.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, b.getPemeriksaan().getIdPemeriksaan());
            ps.setDouble(2, b.getTotalBiaya());
            ps.setString(3, b.getMetodeBayar());
            ps.setDate(4, b.getTanggalBayar() == null ? null : new java.sql.Date(b.getTanggalBayar().getTime()));
            ps.setBoolean(5, b.isStatusLunas());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean ubah(Pembayaran b) throws SQLException {
        String sql = "UPDATE pembayaran SET total_biaya = ?, metode_bayar = ?, tanggal_bayar = ?, status_lunas = ? "
                   + "WHERE id_pembayaran = ?";
        try (Connection con = DatabaseHelper.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDouble(1, b.getTotalBiaya());
            ps.setString(2, b.getMetodeBayar());
            ps.setDate(3, b.getTanggalBayar() == null ? null : new java.sql.Date(b.getTanggalBayar().getTime()));
            ps.setBoolean(4, b.isStatusLunas());
            ps.setInt(5, b.getIdPembayaran());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean hapus(int id) throws SQLException {
        try (Connection con = DatabaseHelper.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM pembayaran WHERE id_pembayaran = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public List<Pembayaran> ambilSemua() throws SQLException {
        return ambil("ORDER BY pb.id_pembayaran DESC", null);
    }

    /** Tagihan milik satu owner: yang belum lunas di atas, lalu yang terbaru. */
    public List<Pembayaran> ambilByOwner(int idOwner) throws SQLException {
        return ambil("WHERE h.id_user = ? ORDER BY pb.status_lunas, p.tanggal DESC, pb.id_pembayaran DESC", idOwner);
    }

    /** Pembayaran milik satu pemeriksaan; null kalau belum ada. */
    public Pembayaran ambilByPemeriksaan(int idPemeriksaan) throws SQLException {
        List<Pembayaran> hasil = ambil("WHERE pb.id_pemeriksaan = ?", idPemeriksaan);
        return hasil.isEmpty() ? null : hasil.get(0);
    }

    /** Pembayaran yang sudah lunas (untuk laporan), terbaru di atas. */
    public List<Pembayaran> ambilLunas() throws SQLException {
        return ambil("WHERE pb.status_lunas = 1 ORDER BY pb.tanggal_bayar DESC, pb.id_pembayaran DESC", null);
    }

    /** Jumlah seluruh uang yang sudah masuk (pembayaran lunas). */
    public double totalPemasukan() throws SQLException {
        String sql = "SELECT COALESCE(SUM(total_biaya), 0) FROM pembayaran WHERE status_lunas = 1";
        try (Connection con = DatabaseHelper.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getDouble(1);
        }
    }

    /** Menjalankan SELECT_PEMBAYARAN + kondisi. parameter boleh null kalau kondisinya tidak punya tanda tanya. */
    private List<Pembayaran> ambil(String kondisi, Integer parameter) throws SQLException {
        List<Pembayaran> hasil = new ArrayList<>();
        try (Connection con = DatabaseHelper.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_PEMBAYARAN + kondisi)) {
            if (parameter != null) ps.setInt(1, parameter);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) hasil.add(bacaPembayaran(rs));
            }
        }
        return hasil;
    }

    private Pembayaran bacaPembayaran(ResultSet rs) throws SQLException {
        Pemeriksaan p = PemeriksaanDAO.buatPemeriksaan(rs);
        Pembayaran b = new Pembayaran(p);
        b.setIdPembayaran(rs.getInt("id_pembayaran"));
        b.setTotalBiaya(rs.getDouble("total_biaya"));
        b.setMetodeBayar(rs.getString("metode_bayar"));
        b.setTanggalBayar(rs.getDate("tanggal_bayar"));
        b.setStatusLunas(rs.getBoolean("status_lunas"));
        return b;
    }
}
