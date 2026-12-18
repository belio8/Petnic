package dao;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import program.DatabaseHelper;
import program.Perawatan;

public class PerawatanDAO implements CrudDAO<Perawatan> {

    @Override
    public List<Perawatan> ambilSemua() throws SQLException {
        String sql = "SELECT id_perawatan, nama_perawatan, harga FROM perawatan ORDER BY nama_perawatan";
        List<Perawatan> hasil = new ArrayList<>();
        try (Connection con = DatabaseHelper.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                hasil.add(new Perawatan(rs.getInt("id_perawatan"),
                        rs.getString("nama_perawatan"), rs.getDouble("harga")));
            }
        }
        return hasil;
    }

    @Override
    public boolean simpan(Perawatan data) {
        throw new UnsupportedOperationException("Perawatan dikelola Admin, bukan modul Owner");
    }
}