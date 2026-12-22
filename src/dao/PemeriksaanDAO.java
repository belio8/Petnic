package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import model.Dokter;
import model.Gejala;
import model.Hewan;
import model.Obat;
import model.Pembayaran;
import model.Pemeriksaan;
import model.Perawatan;
import model.PrioritasAntrean;
import model.RekamMedis;
import model.ResepObat;
import model.StatusKunjungan;

/**
 * DAO terbesar: mengurus pemeriksaan (antrean), rekam medis, dan resep obat.
 */
public class PemeriksaanDAO implements CrudDAO<Pemeriksaan> {

    // ---- potongan SQL yang dipakai bersama (juga oleh PembayaranDAO) ----
    static final String KOLOM =
            "p.id_pemeriksaan, p.tanggal, p.keluhan_lain, p.berat_badan_terbaru, p.status, "
          + "p.nomor_antrean, p.prioritas, "
          + "h.id_hewan, h.id_user AS id_owner, h.nama AS nama_hewan, h.berat_badan AS berat_hewan, h.jenis, "
          + "COALESCE(c.ras_anjing, f.ras_kucing, e.jenis_habitat) AS info_khusus, "
          + "u.nama AS nama_owner";

    static final String GABUNG =
            " JOIN hewan h ON h.id_hewan = p.id_hewan "
          + "JOIN users u ON u.id_user = h.id_user "
          + "LEFT JOIN canine c ON c.id_hewan = h.id_hewan "
          + "LEFT JOIN feline f ON f.id_hewan = h.id_hewan "
          + "LEFT JOIN exotic_pet e ON e.id_hewan = h.id_hewan ";

    // Urutan antrean: darurat dulu, lalu sedang, lalu biasa; sama-sama prioritas -> nomor kecil dulu.
    private static final String URUTAN_ANTREAN =
            " ORDER BY FIELD(p.prioritas, 'DARURAT', 'SEDANG', 'BIASA'), p.nomor_antrean";

    // =====================================================================
    //  MENDAFTARKAN PEMERIKSAAN (sekaligus membuat nomor antrean)
    // =====================================================================

    @Override
    public boolean simpan(Pemeriksaan p) throws SQLException {
        try (Connection con = DatabaseHelper.getConnection()) {
            con.setAutoCommit(false);
            try {
                simpanDalamTransaksi(con, p);
                con.commit();
                return true;
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }

    private void simpanDalamTransaksi(Connection con, Pemeriksaan p) throws SQLException {
        Hewan h = p.getHewan();

        // 1. berat badan terbaru juga disimpan di data hewan
        try (PreparedStatement ps = con.prepareStatement(
                "UPDATE hewan SET berat_badan = ? WHERE id_hewan = ?")) {
            ps.setDouble(1, p.getBeratBadanTerbaru());
            ps.setInt(2, h.getIdHewan());
            ps.executeUpdate();
        }

        // 2. nomor antrean = nomor terbesar hari ini + 1 (besok mulai dari 1 lagi)
        // Kunci dulu supaya dua pendaftaran bersamaan tidak dapat nomor yang sama.
        // Kunci lepas sendiri saat koneksi ditutup, yaitu setelah commit.
        try (PreparedStatement ps = con.prepareStatement("SELECT GET_LOCK('petnic_antrean', 10)");
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            if (rs.getInt(1) != 1) throw new SQLException("Antrean sedang sibuk, coba daftar lagi.");
        }
        int nomor;
        try (PreparedStatement ps = con.prepareStatement(
                "SELECT COALESCE(MAX(nomor_antrean), 0) + 1 FROM pemeriksaan WHERE DATE(tanggal) = ?")) {
            ps.setDate(1, new java.sql.Date(p.getTanggal().getTime()));
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                nomor = rs.getInt(1);
            }
        }

        // 3. data pemeriksaan
        String sql = "INSERT INTO pemeriksaan "
                   + "(id_hewan, tanggal, keluhan_lain, berat_badan_terbaru, status, nomor_antrean, prioritas) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, h.getIdHewan());
            ps.setTimestamp(2, new java.sql.Timestamp(p.getTanggal().getTime()));
            ps.setString(3, p.getKeluhanLain());
            ps.setDouble(4, p.getBeratBadanTerbaru());
            ps.setString(5, p.getStatus().name());
            ps.setInt(6, nomor);
            ps.setString(7, p.getPrioritas().name());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                p.setIdPemeriksaan(rs.getInt(1));
            }
        }
        p.setNomorAntrean(nomor);

        // 4. gejala yang dicentang (satu baris per gejala)
        try (PreparedStatement ps = con.prepareStatement(
                "INSERT INTO pemeriksaan_gejala (id_pemeriksaan, id_gejala) "
              + "VALUES (?, (SELECT id_gejala FROM gejala WHERE nama_gejala = ?))")) {
            for (Gejala g : p.getGejala()) {
                ps.setInt(1, p.getIdPemeriksaan());
                ps.setString(2, g.name());
                ps.addBatch();
            }
            ps.executeBatch();
        }

        // 5. perawatan yang dipilih (satu baris per perawatan)
        try (PreparedStatement ps = con.prepareStatement(
                "INSERT INTO pemeriksaan_perawatan (id_pemeriksaan, id_perawatan) VALUES (?, ?)")) {
            for (Perawatan pr : p.getPerawatan()) {
                ps.setInt(1, p.getIdPemeriksaan());
                ps.setInt(2, pr.getIdPerawatan());
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    // =====================================================================
    //  MEMBACA ANTREAN
    // =====================================================================

    /** Antrean hari ini yang masih aktif (MENUNGGU dan DIPERIKSA). Dipakai dokter. */
    public List<Pemeriksaan> ambilAntrean() throws SQLException {
        return ambil("WHERE DATE(p.tanggal) = CURDATE() AND p.status IN ('MENUNGGU', 'DIPERIKSA')"
                + URUTAN_ANTREAN);
    }

    /** Semua pemeriksaan hari ini, termasuk yang sudah selesai. Dipakai admin. */
    public List<Pemeriksaan> ambilHariIni() throws SQLException {
        return ambil("WHERE DATE(p.tanggal) = CURDATE()" + URUTAN_ANTREAN);
    }

    @Override
    public List<Pemeriksaan> ambilSemua() throws SQLException {
        return ambil("ORDER BY DATE(p.tanggal) DESC, p.nomor_antrean");
    }

    private List<Pemeriksaan> ambil(String kondisi) throws SQLException {
        String sql = "SELECT " + KOLOM + " FROM pemeriksaan p" + GABUNG + kondisi;
        List<Pemeriksaan> hasil = new ArrayList<>();
        try (Connection con = DatabaseHelper.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) hasil.add(buatPemeriksaan(rs));
        }
        return hasil;
    }

    /** Membuat objek Pemeriksaan (lengkap dengan Hewan) dari satu baris hasil query. */
    static Pemeriksaan buatPemeriksaan(ResultSet rs) throws SQLException {
        Hewan hewan = HewanDAO.buatHewan(rs.getString("jenis"), rs.getInt("id_hewan"),
                rs.getInt("id_owner"), rs.getString("nama_hewan"),
                rs.getDouble("berat_hewan"), rs.getString("info_khusus"));

        Pemeriksaan p = new Pemeriksaan();
        p.setIdPemeriksaan(rs.getInt("id_pemeriksaan"));
        p.setTanggal(rs.getTimestamp("tanggal"));
        p.setKeluhanLain(rs.getString("keluhan_lain"));
        p.setBeratBadanTerbaru(rs.getDouble("berat_badan_terbaru"));
        p.ubahStatus(StatusKunjungan.valueOf(rs.getString("status")));
        p.setNomorAntrean(rs.getInt("nomor_antrean"));     // NULL dibaca sebagai 0
        String prioritas = rs.getString("prioritas");
        if (prioritas != null) p.setPrioritas(PrioritasAntrean.valueOf(prioritas));
        p.setHewan(hewan);
        p.setNamaOwner(rs.getString("nama_owner"));
        return p;
    }

    /**
     * Melengkapi data sebuah pemeriksaan: gejala, perawatan, dan rekam medis (kalau sudah ada).
     * Daftar antrean sengaja tidak memuat ini supaya cepat; dimuat hanya saat pemeriksaan dibuka.
     */
    public void lengkapi(Pemeriksaan p) throws SQLException {
        List<Gejala> gejala = new ArrayList<>();
        List<Perawatan> perawatan = new ArrayList<>();
        try (Connection con = DatabaseHelper.getConnection()) {
            try (PreparedStatement ps = con.prepareStatement(
                    "SELECT g.nama_gejala FROM pemeriksaan_gejala pg "
                  + "JOIN gejala g ON g.id_gejala = pg.id_gejala WHERE pg.id_pemeriksaan = ?")) {
                ps.setInt(1, p.getIdPemeriksaan());
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) gejala.add(Gejala.valueOf(rs.getString(1)));
                }
            }
            String sql = "SELECT pr.id_perawatan, pr.nama_perawatan, pr.harga "
                       + "FROM pemeriksaan_perawatan pp "
                       + "JOIN perawatan pr ON pr.id_perawatan = pp.id_perawatan "
                       + "WHERE pp.id_pemeriksaan = ?";
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, p.getIdPemeriksaan());
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        perawatan.add(new Perawatan(rs.getInt(1), rs.getString(2), rs.getDouble(3)));
                    }
                }
            }
            p.setGejala(gejala);
            p.setPerawatan(perawatan);
            p.setRekamMedis(ambilRekamMedis(con, p.getIdPemeriksaan()));
        }
    }

    /** True kalau hewan ini masih punya pemeriksaan yang belum selesai (menunggu di antrean atau sedang diperiksa). */
    public boolean hewanSedangAktif(int idHewan) throws SQLException {
        String sql = "SELECT COUNT(*) FROM pemeriksaan WHERE id_hewan = ? "
                   + "AND status IN ('TERDAFTAR', 'MENUNGGU', 'DIPERIKSA')";
        try (Connection con = DatabaseHelper.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idHewan);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }

    @Override
    public boolean ubah(Pemeriksaan p) throws SQLException {
        String sql = "UPDATE pemeriksaan SET status = ?, prioritas = ? WHERE id_pemeriksaan = ?";
        try (Connection con = DatabaseHelper.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, p.getStatus().name());
            ps.setString(2, p.getPrioritas().name());
            ps.setInt(3, p.getIdPemeriksaan());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean hapus(int id) throws SQLException {
        try (Connection con = DatabaseHelper.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM pemeriksaan WHERE id_pemeriksaan = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    // =====================================================================
    //  REKAM MEDIS
    // =====================================================================

    /**
     * Menyimpan rekam medis beserta resep obatnya.
     * Kalau rekam medis pemeriksaan ini sudah pernah disimpan, yang lama diganti dengan yang baru.
     */
    public boolean simpanRekamMedis(RekamMedis r) throws SQLException {
        try (Connection con = DatabaseHelper.getConnection()) {
            con.setAutoCommit(false);
            try {
                // hapus yang lama (resep lama ikut terhapus otomatis)
                try (PreparedStatement ps = con.prepareStatement(
                        "DELETE FROM rekam_medis WHERE id_pemeriksaan = ?")) {
                    ps.setInt(1, r.getIdPemeriksaan());
                    ps.executeUpdate();
                }
                String sql = "INSERT INTO rekam_medis "
                           + "(id_pemeriksaan, id_user, hasil_pemeriksaan, diagnosis, tindakan) "
                           + "VALUES (?, ?, ?, ?, ?)";
                try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, r.getIdPemeriksaan());
                    ps.setInt(2, r.getDokter().getIdUser());
                    ps.setString(3, r.getHasilPemeriksaan());
                    ps.setString(4, r.getDiagnosis());
                    ps.setString(5, r.getTindakan());
                    ps.executeUpdate();
                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        rs.next();
                        r.setIdRekamMedis(rs.getInt(1));
                    }
                }
                try (PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO resep_obat (id_rekam_medis, id_obat, jumlah) VALUES (?, ?, ?)")) {
                    for (ResepObat resep : r.getResep()) {
                        ps.setInt(1, r.getIdRekamMedis());
                        ps.setInt(2, resep.getObat().getIdObat());
                        ps.setInt(3, resep.getJumlah());
                        ps.addBatch();
                    }
                    ps.executeBatch();
                }
                con.commit();
                return true;
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }

    /** Riwayat rekam medis sebuah hewan (hanya dari kunjungan yang sudah SELESAI), terbaru di atas. */
    public List<RekamMedis> ambilRiwayat(int idHewan) throws SQLException {
        String sql = SELECT_REKAM
                   + "WHERE p.id_hewan = ? AND p.status = 'SELESAI' "
                   + "ORDER BY p.tanggal DESC, r.id_rekam_medis DESC";
        List<RekamMedis> hasil = new ArrayList<>();
        try (Connection con = DatabaseHelper.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idHewan);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) hasil.add(bacaRekamMedis(con, rs));
            }
        }
        return hasil;
    }

    private static final String SELECT_REKAM =
            "SELECT r.id_rekam_medis, r.id_pemeriksaan, r.id_user, r.hasil_pemeriksaan, "
          + "r.diagnosis, r.tindakan, p.tanggal, d.nama AS nama_dokter "
          + "FROM rekam_medis r "
          + "JOIN pemeriksaan p ON p.id_pemeriksaan = r.id_pemeriksaan "
          + "JOIN users d ON d.id_user = r.id_user ";

    /** Rekam medis milik satu pemeriksaan; null kalau belum ada. */
    private RekamMedis ambilRekamMedis(Connection con, int idPemeriksaan) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(SELECT_REKAM + "WHERE r.id_pemeriksaan = ?")) {
            ps.setInt(1, idPemeriksaan);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? bacaRekamMedis(con, rs) : null;
            }
        }
    }

    private RekamMedis bacaRekamMedis(Connection con, ResultSet rs) throws SQLException {
        // Dokter cukup berisi id dan nama (data lain tidak dibutuhkan di sini)
        Dokter dokter = new Dokter(rs.getInt("id_user"), null, null, rs.getString("nama_dokter"), null);
        RekamMedis r = new RekamMedis(dokter, rs.getInt("id_pemeriksaan"));
        r.setIdRekamMedis(rs.getInt("id_rekam_medis"));
        r.setTanggal(rs.getTimestamp("tanggal"));
        r.setHasilPemeriksaan(rs.getString("hasil_pemeriksaan"));
        r.setDiagnosis(rs.getString("diagnosis"));
        r.setTindakan(rs.getString("tindakan"));

        // resep obat dari rekam medis ini
        String sql = "SELECT o.id_obat, o.nama_obat, o.harga, ro.jumlah "
                   + "FROM resep_obat ro JOIN obat o ON o.id_obat = ro.id_obat "
                   + "WHERE ro.id_rekam_medis = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, r.getIdRekamMedis());
            try (ResultSet rs2 = ps.executeQuery()) {
                while (rs2.next()) {
                    Obat obat = new Obat(rs2.getInt(1), rs2.getString(2), rs2.getDouble(3));
                    r.tambahResep(obat, rs2.getInt(4));
                }
            }
        }
        return r;
    }

    // =====================================================================
    //  MENYELESAIKAN LAYANAN
    // =====================================================================

    /** Status jadi SELESAI dan tagihan dibuat; keduanya berhasil bersama atau batal bersama. */
    public void selesaikanLayanan(Pemeriksaan p, Pembayaran tagihan) throws SQLException {
        try (Connection con = DatabaseHelper.getConnection()) {
            con.setAutoCommit(false);
            try {
                try (PreparedStatement ps = con.prepareStatement(
                        "UPDATE pemeriksaan SET status = 'SELESAI' WHERE id_pemeriksaan = ?")) {
                    ps.setInt(1, p.getIdPemeriksaan());
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO pembayaran (id_pemeriksaan, total_biaya, status_lunas) VALUES (?, ?, 0)")) {
                    ps.setInt(1, p.getIdPemeriksaan());
                    ps.setDouble(2, tagihan.getTotalBiaya());
                    ps.executeUpdate();
                }
                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }
}