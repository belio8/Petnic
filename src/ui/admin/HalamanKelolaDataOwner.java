package ui.admin;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import dao.PasswordUtil;
import model.Admin;
import model.Owner;
import ui.Main;

/** Admin mengelola akun Owner. Cukup menjawab 5 pertanyaan dari HalamanKelolaData. */
public class HalamanKelolaDataOwner extends HalamanKelolaData {

    public HalamanKelolaDataOwner(Main frame, Admin admin) {
        super(frame, admin, "Data Owner");
        bangun();                                   // wajib di baris terakhir
    }

    @Override
    protected String[] kolom() {
        return new String[]{"ID", "Nama", "Username", "No. Telepon", "Alamat"};
    }

    @Override
    protected String[] labelForm() {
        // Password tidak ada di tabel; saat mengubah data, dikosongkan = password tidak diganti
        return new String[]{"Nama", "Username", "No. Telepon", "Alamat", "Password"};
    }

    @Override
    protected boolean wajib(int indeks) {
        return indeks != 4;                         // password boleh kosong (saat ubah data)
    }

    @Override
    protected List<Object[]> ambilData() throws SQLException {
        List<Object[]> baris = new ArrayList<>();
        for (Owner o : admin.lihatDataOwner()) {
            baris.add(new Object[]{o.getIdUser(), o.getNama(), o.getUsername(), o.getNoTelepon(), o.getAlamat()});
        }
        return baris;
    }

    @Override
    protected void simpan(int id, String[] nilai) throws SQLException {
        String nama = nilai[0], username = nilai[1], telepon = nilai[2], alamat = nilai[3], password = nilai[4];

        if (!username.matches("[A-Za-z0-9_]{4,20}")) {
            throw new IllegalArgumentException("Username 4-20 karakter, hanya huruf, angka, dan garis bawah (_).");
        }
        if (!telepon.matches("[0-9+]{8,15}")) {
            throw new IllegalArgumentException("No. telepon hanya angka (boleh diawali +), 8-15 digit.");
        }
        if (id == 0 && password.isEmpty()) {
            throw new IllegalArgumentException("Password wajib diisi untuk akun baru.");
        }
        if (!password.isEmpty() && password.length() < 6) {
            throw new IllegalArgumentException("Password minimal 6 karakter.");
        }

        String hash = password.isEmpty() ? "" : PasswordUtil.hash(password);
        Owner o = new Owner(id, username, hash, nama, telepon, alamat);
        if (id == 0) admin.tambahDataOwner(o);
        else admin.editDataOwner(o);
    }

    @Override
    protected void hapus(int id) throws SQLException {
        admin.hapusDataOwner(id);
    }

    @Override
    protected String pesanHapus() {
        return "Hapus owner ini beserta SEMUA hewan, riwayat pemeriksaan, dan tagihannya?\n\n"
             + "Data yang dihapus tidak bisa dikembalikan, dan total laporan pemasukan ikut berubah.";
    }
}
