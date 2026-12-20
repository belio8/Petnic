package dao;
import java.sql.*;

import program.Gejala;
import program.Hewan;
import program.Pemeriksaan;
import program.Perawatan;

public class PemeriksaanDAO implements CrudDAO<Pemeriksaan> {

    /**
     * Mendaftarkan pemeriksaan dalam SATU transaksi:
     * hewan baru (bila idHewan = 0) atau pembaruan berat hewan lama,
     * nomor antrean hari ini, pemeriksaan, gejala, dan perawatan.
     * Gagal di mana pun = batal semua. Nomor antrean diisi ke objek p.
     */
    @Override
    public boolean simpan(Pemeriksaan p) throws SQLException {
        Hewan h = p.getHewan();
        int idHewanAwal = h.getIdHewan();
        SQLException terakhir = null;

        // bila dua owner mendaftar bersamaan dan nomornya bentrok, ulangi
        for (int percobaan = 0; percobaan < 3; percobaan++) {
            h.setIdHewan(idHewanAwal);
            try (Connection con = DatabaseHelper.getConnection()) {
                con.setAutoCommit(false);
                try {
                    simpanSemua(con, p, h);
                    con.commit();
                    return true;
                } catch (SQLException e) {
                    con.rollback();
                    throw e;
                }
            } catch (SQLIntegrityConstraintViolationException e) {
                terakhir = e;
            }
        }
        h.setIdHewan(idHewanAwal);
        throw terakhir;
    }

    private void simpanSemua(Connection con, Pemeriksaan p, Hewan h) throws SQLException {
        if (h.getIdHewan() == 0) {
            new HewanDAO().simpan(con, h);
        } else {
            try (PreparedStatement ps = con.prepareStatement(
                    "UPDATE hewan SET berat_badan = ? WHERE id_hewan = ?")) {
                ps.setDouble(1, p.getBeratBadan());
                ps.setInt(2, h.getIdHewan());
                ps.executeUpdate();
            }
        }

        int nomor;
        try (PreparedStatement ps = con.prepareStatement(
                "SELECT COALESCE(MAX(nomor_antrean), 0) + 1 FROM pemeriksaan WHERE tanggal = ?")) {
            ps.setDate(1, new java.sql.Date(p.getTanggal().getTime()));
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                nomor = rs.getInt(1);
            }
        }

        String sql = "INSERT INTO pemeriksaan (id_hewan, tanggal, keluhan_lain, berat_badan, status, nomor_antrean, prioritas) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, h.getIdHewan());
            ps.setDate(2, new java.sql.Date(p.getTanggal().getTime()));
            ps.setString(3, p.getKeluhanLain());
            ps.setDouble(4, p.getBeratBadan());
            ps.setString(5, p.getStatus().name());
            ps.setInt(6, nomor);
            ps.setString(7, p.getPrioritas().name());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (!rs.next()) throw new SQLException("ID pemeriksaan tidak terbentuk");
                p.setIdPemeriksaan(rs.getInt(1));
            }
        }
        p.setNomorAntrean(nomor);

        if (!p.getGejala().isEmpty()) {
            try (PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO pemeriksaan_gejala (id_pemeriksaan, gejala) VALUES (?, ?)")) {
                for (Gejala g : p.getGejala()) {
                    ps.setInt(1, p.getIdPemeriksaan());
                    ps.setString(2, g.name());
                    ps.addBatch();
                }
                ps.executeBatch();
            }
        }

        if (!p.getPerawatan().isEmpty()) {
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
    }
}
