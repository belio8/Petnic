package ui.admin;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import model.Admin;
import model.Perawatan;
import ui.Main;

/** Admin mengelola daftar perawatan dan harganya. */
public class HalamanKelolaDataPerawatan extends HalamanKelolaData {

    public HalamanKelolaDataPerawatan(Main frame, Admin admin) {
        super(frame, admin, "Data Perawatan");
        bangun();
    }

    @Override
    protected String[] kolom() {
        return new String[]{"ID", "Nama Perawatan", "Harga (Rp)"};
    }

    @Override
    protected String[] labelForm() {
        return new String[]{"Nama perawatan", "Harga (Rp)"};
    }

    @Override
    protected List<Object[]> ambilData() throws SQLException {
        List<Object[]> baris = new ArrayList<>();
        for (Perawatan p : admin.lihatDataPerawatan()) {
            baris.add(new Object[]{p.getIdPerawatan(), p.getNamaPerawatan(), (long) p.getHarga()});
        }
        return baris;
    }

    @Override
    protected void simpan(int id, String[] nilai) throws SQLException {
        double harga;
        try {
            harga = Double.parseDouble(nilai[1]);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Harga harus berupa angka.");
        }
        if (harga < 0) throw new IllegalArgumentException("Harga tidak boleh negatif.");

        Perawatan p = new Perawatan(id, nilai[0], harga);
        if (id == 0) admin.tambahDataPerawatan(p);
        else admin.editDataPerawatan(p);
    }

    @Override
    protected void hapus(int id) throws SQLException {
        admin.hapusDataPerawatan(id);
    }
}
