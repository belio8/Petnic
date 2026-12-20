package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import model.Canine;
import model.ExoticPet;
import model.Feline;
import model.Hewan;

/**
 * DAO untuk hewan. Seperti user, data hewan dipecah: tabel hewan (data umum)
 * + tabel canine / feline / exotic_pet (data khusus per jenis).
 */
public class HewanDAO implements CrudDAO<Hewan> {

    // COALESCE mengambil kolom pertama yang tidak NULL: ras anjing, atau ras kucing, atau habitat.
    private static final String SELECT_HEWAN =
            "SELECT h.id_hewan, h.id_user, h.nama, h.berat_badan, h.jenis, "
          + "COALESCE(c.ras_anjing, f.ras_kucing, e.jenis_habitat) AS info "
          + "FROM hewan h "
          + "LEFT JOIN canine c ON c.id_hewan = h.id_hewan "
          + "LEFT JOIN feline f ON f.id_hewan = h.id_hewan "
          + "LEFT JOIN exotic_pet e ON e.id_hewan = h.id_hewan ";

    /** Semua hewan milik satu owner. */
    public List<Hewan> cariByOwner(int idOwner) throws SQLException {
        String sql = SELECT_HEWAN + "WHERE h.id_user = ? ORDER BY h.nama";
        List<Hewan> hasil = new ArrayList<>();
        try (Connection con = DatabaseHelper.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idOwner);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) hasil.add(bacaHewan(rs));
            }
        }
        return hasil;
    }

    @Override
    public List<Hewan> ambilSemua() throws SQLException {
        List<Hewan> hasil = new ArrayList<>();
        try (Connection con = DatabaseHelper.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_HEWAN + "ORDER BY h.nama");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) hasil.add(bacaHewan(rs));
        }
        return hasil;
    }

    @Override
    public boolean simpan(Hewan h) throws SQLException {
        try (Connection con = DatabaseHelper.getConnection()) {
            con.setAutoCommit(false);
            try {
                String sql = "INSERT INTO hewan (id_user, nama, berat_badan, jenis) VALUES (?, ?, ?, ?)";
                try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, h.getIdOwner());
                    ps.setString(2, h.getNama());
                    ps.setDouble(3, h.getBeratBadan());
                    ps.setString(4, h.getJenis());
                    ps.executeUpdate();
                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        rs.next();
                        h.setIdHewan(rs.getInt(1));
                    }
                }
                // tabel khusus jenis hewan
                String tabelKhusus;
                if (h instanceof Canine) {
                    tabelKhusus = "INSERT INTO canine (ras_anjing, id_hewan) VALUES (?, ?)";
                } else if (h instanceof Feline) {
                    tabelKhusus = "INSERT INTO feline (ras_kucing, id_hewan) VALUES (?, ?)";
                } else {
                    tabelKhusus = "INSERT INTO exotic_pet (jenis_habitat, id_hewan) VALUES (?, ?)";
                }
                try (PreparedStatement ps = con.prepareStatement(tabelKhusus)) {
                    ps.setString(1, infoMentah(h));
                    ps.setInt(2, h.getIdHewan());
                    ps.executeUpdate();
                }
                con.commit();
                return true;
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }

    /** Mengubah nama, pemilik, berat, dan info khusus. (Jenis hewan tidak bisa diganti.) */
    @Override
    public boolean ubah(Hewan h) throws SQLException {
        try (Connection con = DatabaseHelper.getConnection()) {
            con.setAutoCommit(false);
            try {
                try (PreparedStatement ps = con.prepareStatement(
                        "UPDATE hewan SET id_user = ?, nama = ?, berat_badan = ? WHERE id_hewan = ?")) {
                    ps.setInt(1, h.getIdOwner());
                    ps.setString(2, h.getNama());
                    ps.setDouble(3, h.getBeratBadan());
                    ps.setInt(4, h.getIdHewan());
                    ps.executeUpdate();
                }
                String tabelKhusus;
                if (h instanceof Canine) {
                    tabelKhusus = "UPDATE canine SET ras_anjing = ? WHERE id_hewan = ?";
                } else if (h instanceof Feline) {
                    tabelKhusus = "UPDATE feline SET ras_kucing = ? WHERE id_hewan = ?";
                } else {
                    tabelKhusus = "UPDATE exotic_pet SET jenis_habitat = ? WHERE id_hewan = ?";
                }
                try (PreparedStatement ps = con.prepareStatement(tabelKhusus)) {
                    ps.setString(1, infoMentah(h));
                    ps.setInt(2, h.getIdHewan());
                    ps.executeUpdate();
                }
                con.commit();
                return true;
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }

    @Override
    public boolean hapus(int id) throws SQLException {
        try (Connection con = DatabaseHelper.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM hewan WHERE id_hewan = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    /** Membuat objek Canine / Feline / ExoticPet sesuai kode jenis dari database. */
    public static Hewan buatHewan(String jenis, int id, int idOwner, String nama, double berat, String info) {
        if ("CANINE".equals(jenis)) return new Canine(id, idOwner, nama, berat, info);
        if ("FELINE".equals(jenis)) return new Feline(id, idOwner, nama, berat, info);
        return new ExoticPet(id, idOwner, nama, berat, info);
    }

    private Hewan bacaHewan(ResultSet rs) throws SQLException {
        return buatHewan(rs.getString("jenis"), rs.getInt("id_hewan"), rs.getInt("id_user"),
                rs.getString("nama"), rs.getDouble("berat_badan"), rs.getString("info"));
    }

    /** Isi mentah info khusus (ras/habitat), tanpa tulisan "Ras: " di depannya. */
    private String infoMentah(Hewan h) {
        String isi;
        if (h instanceof Canine) isi = ((Canine) h).getRasAnjing();
        else if (h instanceof Feline) isi = ((Feline) h).getRasKucing();
        else isi = ((ExoticPet) h).getJenisHabitat();
        return (isi == null || isi.trim().isEmpty()) ? null : isi.trim();
    }
}
