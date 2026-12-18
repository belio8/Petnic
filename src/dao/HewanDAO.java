package dao;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import program.Canine;
import program.DatabaseHelper;
import program.ExoticPet;
import program.Feline;
import program.Hewan;
public class HewanDAO implements CrudDAO<Hewan> {

    public List<Hewan> cariByOwner(int idOwner) throws SQLException {
        String sql = "SELECT h.id_hewan, h.id_user, h.nama, h.berat_badan, h.jenis, "
                   + "c.ras_anjing, f.ras_kucing, e.jenis_habitat "
                   + "FROM hewan h "
                   + "LEFT JOIN canine c ON c.id_hewan = h.id_hewan "
                   + "LEFT JOIN feline f ON f.id_hewan = h.id_hewan "
                   + "LEFT JOIN exotic_pet e ON e.id_hewan = h.id_hewan "
                   + "WHERE h.id_user = ? ORDER BY h.nama";
        List<Hewan> hasil = new ArrayList<>();
        try (Connection con = DatabaseHelper.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idOwner);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int id = rs.getInt("id_hewan");
                    int owner = rs.getInt("id_user");
                    String nama = rs.getString("nama");
                    double berat = rs.getDouble("berat_badan");
                    switch (rs.getString("jenis")) {
                        case "CANINE": hasil.add(new Canine(id, owner, nama, berat, rs.getString("ras_anjing"))); break;
                        case "FELINE": hasil.add(new Feline(id, owner, nama, berat, rs.getString("ras_kucing"))); break;
                        default:       hasil.add(new ExoticPet(id, owner, nama, berat, rs.getString("jenis_habitat")));
                    }
                }
            }
        }
        return hasil;
    }

    @Override
    public boolean simpan(Hewan h) throws SQLException {
        try (Connection con = DatabaseHelper.getConnection()) {
            con.setAutoCommit(false);
            try {
                simpan(con, h);
                con.commit();
                return true;
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }

    /** Dipakai di dalam transaksi milik pemanggil (mis. PemeriksaanDAO). Mengisi idHewan. */
    public void simpan(Connection con, Hewan h) throws SQLException {
        String sql = "INSERT INTO hewan (id_user, nama, berat_badan, jenis) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, h.getIdOwner());
            ps.setString(2, h.getNama());
            ps.setDouble(3, h.getBeratBadan());
            ps.setString(4, h.getJenis());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (!rs.next()) throw new SQLException("ID hewan tidak terbentuk");
                h.setIdHewan(rs.getInt(1));
            }
        }
        String khusus;
        String nilai;
        if (h instanceof Canine) {
            khusus = "INSERT INTO canine (id_hewan, ras_anjing) VALUES (?, ?)";
            nilai = ((Canine) h).getRasAnjing();
        } else if (h instanceof Feline) {
            khusus = "INSERT INTO feline (id_hewan, ras_kucing) VALUES (?, ?)";
            nilai = ((Feline) h).getRasKucing();
        } else {
            khusus = "INSERT INTO exotic_pet (id_hewan, jenis_habitat) VALUES (?, ?)";
            nilai = ((ExoticPet) h).getJenisHabitat();
        }
        try (PreparedStatement ps = con.prepareStatement(khusus)) {
            ps.setInt(1, h.getIdHewan());
            ps.setString(2, nilai);
            ps.executeUpdate();
        }
    }
}