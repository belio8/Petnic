package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import program.DatabaseHelper;
import program.RekamMedis;
import program.ResepObat;

public class RekamMedisDAO implements CrudDAO<RekamMedis> {

    @Override
    public boolean simpan(RekamMedis rm) throws SQLException {
        try (Connection con = DatabaseHelper.getConnection()) {
            con.setAutoCommit(false);
            try {
                String sql = "INSERT INTO rekam_medis (id_pemeriksaan, id_user, hasil_pemeriksaan, diagnosis, tindakan) "
                           + "VALUES (?, ?, ?, ?, ?)";
                try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, rm.getIdPemeriksaan());
                    ps.setInt(2, rm.getIdDokter());
                    ps.setString(3, rm.getHasilPemeriksaan());
                    ps.setString(4, rm.getDiagnosis());
                    ps.setString(5, rm.getTindakan());
                    ps.executeUpdate();
                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (!rs.next()) throw new SQLException("ID rekam medis tidak terbentuk");
                        rm.setIdRekamMedis(rs.getInt(1));
                    }
                }

                if (!rm.getResep().isEmpty()) {
                    try (PreparedStatement ps = con.prepareStatement(
                            "INSERT INTO resep_obat (id_rekam_medis, id_obat, jumlah) VALUES (?, ?, ?)")) {
                        for (ResepObat r : rm.getResep()) {
                            ps.setInt(1, rm.getIdRekamMedis());
                            ps.setInt(2, r.getObat().getIdObat());
                            ps.setInt(3, r.getJumlah());
                            ps.addBatch();
                        }
                        ps.executeBatch();
                    }
                }

                con.commit();
                return true;
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }

    public boolean sudahAda(int idPemeriksaan) throws SQLException {
        String sql = "SELECT 1 FROM rekam_medis WHERE id_pemeriksaan = ?";
        try (Connection con = DatabaseHelper.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idPemeriksaan);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }
}
