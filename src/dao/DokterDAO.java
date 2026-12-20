package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import program.Gejala;
import program.Obat;
import program.PasienAntrean;


public class DokterDAO {

    // BIAYA PEMERIKSAAN: biaya tetap setiap pemeriksaan, supaya tagihan tidak pernah Rp0
    public static final double BIAYA_PEMERIKSAAN = 50000;

    public List<PasienAntrean> ambilAntrean() throws SQLException {
        String sql = "SELECT id_pemeriksaan, nomor_antrean, prioritas, status, nama_hewan, jenis, "
                   + "nama_owner, keluhan_lain FROM v_antrean WHERE tanggal = CURDATE() "
                   + "ORDER BY FIELD(prioritas, 'DARURAT', 'SEDANG', 'BIASA'), nomor_antrean";
        List<PasienAntrean> hasil = new ArrayList<>();
        try (Connection con = DatabaseHelper.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.add(bacaBaris(rs));
            }
        }
        return hasil;
    }

    public PasienAntrean ambilPasienDiperiksa() throws SQLException {
        String sql = "SELECT p.id_pemeriksaan, p.nomor_antrean, p.prioritas, p.status, h.nama AS nama_hewan, "
                   + "h.jenis, u.nama AS nama_owner, p.keluhan_lain "
                   + "FROM pemeriksaan p JOIN hewan h ON h.id_hewan = p.id_hewan "
                   + "JOIN users u ON u.id_user = h.id_user "
                   + "WHERE p.tanggal = CURDATE() AND p.status = 'DIPERIKSA' "
                   + "ORDER BY p.nomor_antrean LIMIT 1";
        try (Connection con = DatabaseHelper.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? bacaBaris(rs) : null;
        }
    }

    private PasienAntrean bacaBaris(ResultSet rs) throws SQLException {
        PasienAntrean p = new PasienAntrean();
        p.idPemeriksaan = rs.getInt("id_pemeriksaan");
        p.nomorAntrean = rs.getInt("nomor_antrean");
        p.prioritas = rs.getString("prioritas");
        p.status = rs.getString("status");
        p.namaHewan = rs.getString("nama_hewan");
        p.jenis = rs.getString("jenis");
        p.namaOwner = rs.getString("nama_owner");
        p.keluhanLain = rs.getString("keluhan_lain");
        return p;
    }

    public boolean panggilPasien(int idPemeriksaan) throws SQLException {
        String sql = "UPDATE pemeriksaan SET status = 'DIPERIKSA' "
                   + "WHERE id_pemeriksaan = ? AND status = 'MENUNGGU'";
        try (Connection con = DatabaseHelper.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idPemeriksaan);
            return ps.executeUpdate() == 1;
        }
    }

    public void lengkapiDataPasien(PasienAntrean p) throws SQLException {
        String sql = "SELECT p.berat_badan, c.ras_anjing, f.ras_kucing, e.jenis_habitat "
                   + "FROM pemeriksaan p JOIN hewan h ON h.id_hewan = p.id_hewan "
                   + "LEFT JOIN canine c ON c.id_hewan = h.id_hewan "
                   + "LEFT JOIN feline f ON f.id_hewan = h.id_hewan "
                   + "LEFT JOIN exotic_pet e ON e.id_hewan = h.id_hewan "
                   + "WHERE p.id_pemeriksaan = ?";
        try (Connection con = DatabaseHelper.getConnection()) {
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, p.idPemeriksaan);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        p.beratBadan = rs.getDouble("berat_badan");
                        if ("CANINE".equals(p.jenis)) p.infoKhusus = "Ras: " + strip(rs.getString("ras_anjing"));
                        else if ("FELINE".equals(p.jenis)) p.infoKhusus = "Ras: " + strip(rs.getString("ras_kucing"));
                        else p.infoKhusus = "Habitat: " + strip(rs.getString("jenis_habitat"));
                    }
                }
            }

            StringBuilder gejala = new StringBuilder();
            try (PreparedStatement ps = con.prepareStatement(
                    "SELECT gejala FROM pemeriksaan_gejala WHERE id_pemeriksaan = ?")) {
                ps.setInt(1, p.idPemeriksaan);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        if (gejala.length() > 0) gejala.append(", ");
                        gejala.append(Gejala.valueOf(rs.getString(1)).getLabel());
                    }
                }
            }
            p.gejala = gejala.length() == 0 ? "-" : gejala.toString();

            StringBuilder perawatan = new StringBuilder();
            try (PreparedStatement ps = con.prepareStatement(
                    "SELECT pr.nama_perawatan FROM pemeriksaan_perawatan pp "
                  + "JOIN perawatan pr ON pr.id_perawatan = pp.id_perawatan WHERE pp.id_pemeriksaan = ?")) {
                ps.setInt(1, p.idPemeriksaan);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        if (perawatan.length() > 0) perawatan.append(", ");
                        perawatan.append(rs.getString(1));
                    }
                }
            }
            p.perawatan = perawatan.length() == 0 ? "-" : perawatan.toString();
        }
    }

    private static String strip(String s) {
        return (s == null || s.trim().isEmpty()) ? "-" : s;
    }

    public List<Obat> ambilDaftarObat() throws SQLException {
        String sql = "SELECT id_obat, nama_obat, harga FROM obat ORDER BY nama_obat";
        List<Obat> hasil = new ArrayList<>();
        try (Connection con = DatabaseHelper.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.add(new Obat(rs.getInt("id_obat"), rs.getString("nama_obat"), rs.getDouble("harga")));
            }
        }
        return hasil;
    }

    public double ambilBiayaPerawatan(int idPemeriksaan) throws SQLException {
        String sql = "SELECT biaya_perawatan FROM v_total_biaya WHERE id_pemeriksaan = ?";
        try (Connection con = DatabaseHelper.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idPemeriksaan);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getDouble(1) : 0;
            }
        }
    }

    public double selesaikanLayanan(int idPemeriksaan) throws SQLException {
        try (Connection con = DatabaseHelper.getConnection()) {
            con.setAutoCommit(false);
            try {
                double total = BIAYA_PEMERIKSAAN; // BIAYA PEMERIKSAAN: tagihan dimulai dari biaya pemeriksaan
                try (PreparedStatement ps = con.prepareStatement(
                        "SELECT total_biaya FROM v_total_biaya WHERE id_pemeriksaan = ?")) {
                    ps.setInt(1, idPemeriksaan);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) total += rs.getDouble(1); // BIAYA PEMERIKSAAN: ditambah obat dan perawatan
                    }
                }
                try (PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO pembayaran (id_pemeriksaan, total_biaya, status_lunas) VALUES (?, ?, 0)")) {
                    ps.setInt(1, idPemeriksaan);
                    ps.setDouble(2, total);
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = con.prepareStatement(
                        "UPDATE pemeriksaan SET status = 'SELESAI' WHERE id_pemeriksaan = ?")) {
                    ps.setInt(1, idPemeriksaan);
                    ps.executeUpdate();
                }
                con.commit();
                return total;
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }
}