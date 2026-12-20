package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import program.Gejala;
import program.Obat;
import program.ResepObat;
import program.RiwayatPemeriksaan;

public class RiwayatDAO {

    /** Riwayat pemeriksaan hewan-hewan milik owner, terbaru di atas. idHewan = 0 berarti semua hewan. */
    public List<RiwayatPemeriksaan> cariByOwner(int idOwner, int idHewan) throws SQLException {
        String sql = "SELECT p.id_pemeriksaan, p.tanggal, p.nomor_antrean, p.prioritas, p.status, "
                   + "p.berat_badan, p.keluhan_lain, h.id_hewan, h.nama AS nama_hewan, h.jenis, "
                   + "rm.id_rekam_medis, rm.hasil_pemeriksaan, rm.diagnosis, rm.tindakan, u.nama AS nama_dokter "
                   + "FROM pemeriksaan p "
                   + "JOIN hewan h ON h.id_hewan = p.id_hewan "
                   + "LEFT JOIN rekam_medis rm ON rm.id_pemeriksaan = p.id_pemeriksaan "
                   + "LEFT JOIN users u ON u.id_user = rm.id_user "
                   + "WHERE h.id_user = ? " + (idHewan > 0 ? "AND h.id_hewan = ? " : "")
                   + "ORDER BY p.tanggal DESC, p.id_pemeriksaan DESC";
        List<RiwayatPemeriksaan> hasil = new ArrayList<>();
        try (Connection con = DatabaseHelper.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idOwner);
            if (idHewan > 0) ps.setInt(2, idHewan);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    RiwayatPemeriksaan r = new RiwayatPemeriksaan();
                    r.idPemeriksaan = rs.getInt("id_pemeriksaan");
                    r.tanggal = rs.getDate("tanggal");
                    r.idHewan = rs.getInt("id_hewan");
                    r.namaHewan = rs.getString("nama_hewan");
                    r.jenis = rs.getString("jenis");
                    r.beratBadan = rs.getDouble("berat_badan");
                    r.nomorAntrean = rs.getObject("nomor_antrean") == null ? 0 : rs.getInt("nomor_antrean");
                    r.prioritas = rs.getString("prioritas");
                    r.status = rs.getString("status");
                    r.keluhanLain = rs.getString("keluhan_lain");
                    r.adaRekamMedis = rs.getObject("id_rekam_medis") != null;
                    r.namaDokter = rs.getString("nama_dokter");
                    r.hasilPemeriksaan = rs.getString("hasil_pemeriksaan");
                    r.diagnosis = rs.getString("diagnosis");
                    r.tindakan = rs.getString("tindakan");
                    hasil.add(r);
                }
            }
        }
        return hasil;
    }

    /** Mengisi gejala, perawatan, dan resep obat sebuah pemeriksaan (dipanggil saat barisnya dipilih). */
    public void lengkapi(RiwayatPemeriksaan r) throws SQLException {
        r.gejala.clear();
        r.perawatan.clear();
        r.resep.clear();
        try (Connection con = DatabaseHelper.getConnection()) {
            try (PreparedStatement ps = con.prepareStatement(
                    "SELECT gejala FROM pemeriksaan_gejala WHERE id_pemeriksaan = ? ORDER BY gejala")) {
                ps.setInt(1, r.idPemeriksaan);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        String kode = rs.getString(1);
                        try { r.gejala.add(Gejala.valueOf(kode).getLabel()); }
                        catch (IllegalArgumentException e) { r.gejala.add(kode); }
                    }
                }
            }
            try (PreparedStatement ps = con.prepareStatement(
                    "SELECT pr.nama_perawatan FROM pemeriksaan_perawatan pp "
                  + "JOIN perawatan pr ON pr.id_perawatan = pp.id_perawatan "
                  + "WHERE pp.id_pemeriksaan = ? ORDER BY pr.nama_perawatan")) {
                ps.setInt(1, r.idPemeriksaan);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) r.perawatan.add(rs.getString(1));
                }
            }
            if (r.adaRekamMedis) {
                try (PreparedStatement ps = con.prepareStatement(
                        "SELECT ob.id_obat, ob.nama_obat, ob.harga, ro.jumlah FROM rekam_medis rm "
                      + "JOIN resep_obat ro ON ro.id_rekam_medis = rm.id_rekam_medis "
                      + "JOIN obat ob ON ob.id_obat = ro.id_obat "
                      + "WHERE rm.id_pemeriksaan = ? ORDER BY ob.nama_obat")) {
                    ps.setInt(1, r.idPemeriksaan);
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            r.resep.add(new ResepObat(
                                    new Obat(rs.getInt("id_obat"), rs.getString("nama_obat"), rs.getDouble("harga")),
                                    rs.getInt("jumlah")));
                        }
                    }
                }
            }
        }
        r.lengkap = true;
    }
}