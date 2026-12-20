package ui.admin;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import model.Admin;
import model.Obat;
import ui.Main;

/** Admin mengelola daftar obat dan harganya. */
public class HalamanKelolaDataObat extends HalamanKelolaData {

    public HalamanKelolaDataObat(Main frame, Admin admin) {
        super(frame, admin, "Data Obat");
        bangun();
    }

    @Override
    protected String[] kolom() {
        return new String[]{"ID", "Nama Obat", "Harga (Rp)"};
    }

    @Override
    protected String[] labelForm() {
        return new String[]{"Nama obat", "Harga (Rp)"};
    }

    @Override
    protected List<Object[]> ambilData() throws SQLException {
        List<Object[]> baris = new ArrayList<>();
        for (Obat o : admin.lihatDataObat()) {
            baris.add(new Object[]{o.getIdObat(), o.getNamaObat(), (long) o.getHarga()});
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

        Obat o = new Obat(id, nilai[0], harga);
        if (id == 0) admin.tambahDataObat(o);
        else admin.editDataObat(o);
    }

    @Override
    protected void hapus(int id) throws SQLException {
        admin.hapusDataObat(id);
    }
}
