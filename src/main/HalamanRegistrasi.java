package main;
import javax.swing.*;

import dao.UserDAO;
import program.Owner;

import java.awt.*;
import java.sql.SQLException;
import java.util.regex.Pattern;

/** Halaman pendaftaran akun Owner baru. */
public class HalamanRegistrasi extends JPanel {
    private static final Pattern POLA_USERNAME = Pattern.compile("^[A-Za-z0-9_.]{4,50}$");
    private static final Pattern POLA_TELEPON = Pattern.compile("^\\+?[0-9]{8,15}$");

    private final Main frame;
    private final JTextField txtNama = new JTextField(24);
    private final JTextField txtUsername = new JTextField(24);
    private final JPasswordField txtPassword = new JPasswordField(24);
    private final JPasswordField txtKonfirmasi = new JPasswordField(24);
    private final JTextField txtNoTelepon = new JTextField(24);
    private final JTextArea txtAlamat = new JTextArea(3, 24);
    private final JButton btnDaftar = new JButton("Daftar");
    private final JButton btnKembali = new JButton("Kembali ke Login");

    public HalamanRegistrasi(Main frame) {
        this.frame = frame;
        setLayout(new BorderLayout());

        JLabel judul = new JLabel("Registrasi Owner", SwingConstants.CENTER);
        judul.setFont(judul.getFont().deriveFont(Font.BOLD, 22f));
        judul.setBorder(BorderFactory.createEmptyBorder(40, 0, 10, 0));
        add(judul, BorderLayout.NORTH);

        txtAlamat.setLineWrap(true);
        txtAlamat.setWrapStyleWord(true);

        JPanel form = FormUtil.panelForm();
        FormUtil.baris(form, 0, "Nama lengkap", txtNama);
        FormUtil.baris(form, 1, "Username", txtUsername);
        FormUtil.baris(form, 2, "Password", txtPassword);
        FormUtil.baris(form, 3, "Ulangi password", txtKonfirmasi);
        FormUtil.baris(form, 4, "No. telepon", txtNoTelepon);
        FormUtil.baris(form, 5, "Alamat", new JScrollPane(txtAlamat));

        JPanel tombol = new JPanel();
        tombol.add(btnDaftar);
        tombol.add(btnKembali);

        JPanel kartu = new JPanel(new BorderLayout(0, 8));
        kartu.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xD0D0D0)),
                BorderFactory.createEmptyBorder(20, 24, 12, 24)));
        kartu.add(form, BorderLayout.CENTER);
        kartu.add(tombol, BorderLayout.SOUTH);

        JPanel tengah = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 10));
        tengah.add(kartu);
        add(tengah, BorderLayout.CENTER);

        btnDaftar.addActionListener(e -> prosesRegistrasi());
        btnKembali.addActionListener(e -> frame.bukaHalaman("login"));
    }

    private void bersihkan() {
        txtNama.setText("");
        txtUsername.setText("");
        txtPassword.setText("");
        txtKonfirmasi.setText("");
        txtNoTelepon.setText("");
        txtAlamat.setText("");
    }

    private void prosesRegistrasi() {
        String nama = txtNama.getText().trim();
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());
        String konfirmasi = new String(txtKonfirmasi.getPassword());
        String telepon = txtNoTelepon.getText().trim();
        String alamat = txtAlamat.getText().trim();

        if (nama.isEmpty()) { FormUtil.peringatan(this, "Nama lengkap wajib diisi."); txtNama.requestFocus(); return; }
        if (!POLA_USERNAME.matcher(username).matches()) {
            FormUtil.peringatan(this, "Username 4-50 karakter, hanya huruf, angka, titik, atau garis bawah.");
            txtUsername.requestFocus(); return;
        }
        if (password.length() < 6) {
            FormUtil.peringatan(this, "Password minimal 6 karakter."); txtPassword.requestFocus(); return;
        }
        if (!password.equals(konfirmasi)) {
            FormUtil.peringatan(this, "Konfirmasi password tidak sama."); txtKonfirmasi.requestFocus(); return;
        }
        if (!POLA_TELEPON.matcher(telepon).matches()) {
            FormUtil.peringatan(this, "No. telepon 8-15 digit (boleh diawali +).");
            txtNoTelepon.requestFocus(); return;
        }
        if (alamat.isEmpty()) { FormUtil.peringatan(this, "Alamat wajib diisi."); txtAlamat.requestFocus(); return; }

        try {
            UserDAO dao = new UserDAO();
            if (dao.usernameTerpakai(username)) {
                FormUtil.peringatan(this, "Username \"" + username + "\" sudah dipakai. Pilih username lain.");
                txtUsername.requestFocus();
                return;
            }
            Owner owner = new Owner(0, username, password, nama, telepon, alamat);
            if (dao.registrasi(owner)) {
                FormUtil.info(this, "Registrasi berhasil. Silakan login.");
                bersihkan();
                frame.bukaHalaman("login");
            } else {
                FormUtil.peringatan(this, "Username sudah dipakai. Pilih username lain.");
            }
        } catch (SQLException e) {
            FormUtil.kesalahan(this, "Registrasi gagal disimpan.", e);
        }
    }
}
