package ui.admin;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import dao.PasswordUtil;
import model.Admin;
import model.Dokter;
import ui.Main;

/** Admin mengelola akun Dokter. */
public class HalamanKelolaDataDokter extends HalamanKelolaData {

    public HalamanKelolaDataDokter(Main frame, Admin admin) {
        super(frame, admin, "Data Dokter");
        bangun();
    }

    @Override
    protected String[] kolom() {
        return new String[]{"ID", "Nama", "Username", "No. Telepon"};
    }

    @Override
    protected String[] labelForm() {
        return new String[]{"Nama", "Username", "No. Telepon", "Password"};
    }

    @Override
    protected boolean wajib(int indeks) {
        return indeks != 3;
    }

    @Override
    protected List<Object[]> ambilData() throws SQLException {
        List<Object[]> baris = new ArrayList<>();
        for (Dokter d : admin.lihatDataDokter()) {
            baris.add(new Object[]{d.getIdUser(), d.getNama(), d.getUsername(), d.getNoTelepon()});
        }
        return baris;
    }

    @Override
    protected void simpan(int id, String[] nilai) throws SQLException {
        String nama = nilai[0], username = nilai[1], telepon = nilai[2], password = nilai[3];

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
        Dokter d = new Dokter(id, username, hash, nama, telepon);
        if (id == 0) admin.tambahDataDokter(d);
        else admin.editDataDokter(d);
    }

    @Override
    protected void hapus(int id) throws SQLException {
        admin.hapusDataDokter(id);
    }
}
