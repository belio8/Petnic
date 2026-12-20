package ui.umum;

import java.awt.*;
import java.sql.SQLException;
import javax.swing.*;

import dao.PasswordUtil;
import model.Owner;
import ui.Main;
import ui.Tema;

/** Pendaftaran akun untuk Owner (pemilik hewan). Dokter dan admin dibuat oleh admin. */
public class HalamanRegistrasi extends JPanel {
    private final Main frame;

    private final JTextField txtNama = new JTextField(22);
    private final JTextField txtUsername = new JTextField(22);
    private final JPasswordField txtPassword = new JPasswordField(22);
    private final JPasswordField txtUlangi = new JPasswordField(22);
    private final JTextField txtTelepon = new JTextField(22);
    private final JTextField txtAlamat = new JTextField(22);

    public HalamanRegistrasi(Main frame) {
        this.frame = frame;
        setLayout(new GridBagLayout());

        JLabel judul = new JLabel("Daftar Akun Owner");
        judul.setFont(judul.getFont().deriveFont(Font.BOLD, 22f));
        judul.setForeground(Tema.UTAMA);

        JPanel form = Tema.panelPolos(new GridBagLayout());
        Tema.barisForm(form, 0, "Nama lengkap", txtNama);
        Tema.barisForm(form, 1, "Username", txtUsername);
        Tema.barisForm(form, 2, "Password", txtPassword);
        Tema.barisForm(form, 3, "Ulangi password", txtUlangi);
        Tema.barisForm(form, 4, "No. telepon", txtTelepon);
        Tema.barisForm(form, 5, "Alamat", txtAlamat);

        JButton btnDaftar = Tema.tombol("Daftar");
        btnDaftar.addActionListener(e -> prosesRegistrasi());
        JButton btnKembali = Tema.tombolSekunder("Kembali ke login");
        btnKembali.addActionListener(e -> {
            bersihkan();
            frame.bukaHalaman("login");
        });
        JPanel tombol = Tema.panelPolos(new FlowLayout(FlowLayout.CENTER, 10, 0));
        tombol.add(btnDaftar);
        tombol.add(btnKembali);

        JPanel kartu = Tema.kartu(null);
        kartu.setLayout(new BorderLayout(0, 14));
        kartu.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Tema.GARIS),
                BorderFactory.createEmptyBorder(24, 30, 24, 30)));
        kartu.add(judul, BorderLayout.NORTH);
        kartu.add(form, BorderLayout.CENTER);
        kartu.add(tombol, BorderLayout.SOUTH);
        add(kartu);
    }

    /** Memeriksa isian, lalu menyimpan akun owner baru. */
    private void prosesRegistrasi() {
        String nama = txtNama.getText().trim();
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());
        String ulangi = new String(txtUlangi.getPassword());
        String telepon = txtTelepon.getText().trim();
        String alamat = txtAlamat.getText().trim();

        // ----- pemeriksaan isian -----
        if (nama.isEmpty() || username.isEmpty() || password.isEmpty() || telepon.isEmpty() || alamat.isEmpty()) {
            Tema.peringatan(this, "Semua kolom harus diisi.");
            return;
        }
        if (!username.matches("[A-Za-z0-9_]{4,20}")) {
            Tema.peringatan(this, "Username 4-20 karakter, hanya huruf, angka, dan garis bawah (_).");
            return;
        }
        if (password.length() < 6) {
            Tema.peringatan(this, "Password minimal 6 karakter.");
            return;
        }
        if (!password.equals(ulangi)) {
            Tema.peringatan(this, "Password dan ulangi password tidak sama.");
            return;
        }
        if (!telepon.matches("[0-9+]{8,15}")) {
            Tema.peringatan(this, "No. telepon hanya angka (boleh diawali +), 8-15 digit.");
            return;
        }

        // ----- simpan -----
        try {
            // password langsung diubah menjadi hash sebelum masuk ke objek
            Owner owner = new Owner(0, username, PasswordUtil.hash(password), nama, telepon, alamat);
            if (owner.registrasi()) {
                Tema.info(this, "Akun berhasil dibuat. Silakan login.");
                bersihkan();
                frame.bukaHalaman("login");
            } else {
                Tema.peringatan(this, "Username \"" + username + "\" sudah dipakai. Coba username lain.");
            }
        } catch (SQLException e) {
            Tema.kesalahan(this, "Registrasi gagal.", e);
        }
    }

    private void bersihkan() {
        txtNama.setText("");
        txtUsername.setText("");
        txtPassword.setText("");
        txtUlangi.setText("");
        txtTelepon.setText("");
        txtAlamat.setText("");
    }
}
