package main;
import javax.swing.*;

import dao.UserDAO;
import program.Admin;
import program.Dokter;
import program.Owner;
import program.User;

import java.awt.*;
import java.sql.SQLException;

public class HalamanLogin extends JPanel {
    private final Main frame;
    private final JTextField txtUsername = new JTextField(20);
    private final JPasswordField txtPassword = new JPasswordField(20);
    private final JButton btnLogin = new JButton("Masuk");
    private final JButton btnDaftar = new JButton("Belum punya akun? Daftar");

    public HalamanLogin(Main frame) {
        this.frame = frame;
        setLayout(new BorderLayout());

        JLabel judul = new JLabel("Klinik Hewan", SwingConstants.CENTER);
        judul.setFont(judul.getFont().deriveFont(Font.BOLD, 26f));
        JLabel sub = new JLabel("Sistem Informasi Klinik Hewan", SwingConstants.CENTER);
        sub.setForeground(Color.GRAY);
        JPanel atas = new JPanel(new GridLayout(0, 1, 0, 4));
        atas.setBorder(BorderFactory.createEmptyBorder(60, 0, 10, 0));
        atas.add(judul);
        atas.add(sub);
        add(atas, BorderLayout.NORTH);

        JPanel form = FormUtil.panelForm();
        FormUtil.baris(form, 0, "Username", txtUsername);
        FormUtil.baris(form, 1, "Password", txtPassword);

        btnLogin.setPreferredSize(new Dimension(120, 32));
        btnDaftar.setBorderPainted(false);
        btnDaftar.setContentAreaFilled(false);
        btnDaftar.setForeground(new Color(0x1A5FB4));
        btnDaftar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        JPanel tombol = new JPanel(new GridLayout(0, 1, 0, 6));
        JPanel tombolMasuk = new JPanel();
        tombolMasuk.add(btnLogin);
        JPanel tombolDaftar = new JPanel();
        tombolDaftar.add(btnDaftar);
        tombol.add(tombolMasuk);
        tombol.add(tombolDaftar);

        JPanel kartu = new JPanel(new BorderLayout(0, 8));
        kartu.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xD0D0D0)),
                BorderFactory.createEmptyBorder(20, 24, 12, 24)));
        kartu.add(form, BorderLayout.CENTER);
        kartu.add(tombol, BorderLayout.SOUTH);

        JPanel tengah = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 10));
        tengah.add(kartu);
        add(tengah, BorderLayout.CENTER);

        btnLogin.addActionListener(e -> prosesLogin());
        txtPassword.addActionListener(e -> prosesLogin());
        btnDaftar.addActionListener(e -> frame.bukaHalaman("registrasi"));
    }

    void bersihkan() {
        txtUsername.setText("");
        txtPassword.setText("");
    }

    private void prosesLogin() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());
        if (username.isEmpty() || password.isEmpty()) {
            FormUtil.peringatan(this, "Username dan password wajib diisi.");
            return;
        }
        try {
            UserDAO dao = new UserDAO();
            User user = dao.login(username, password);
            if (user instanceof Owner) {
                bersihkan();
                frame.masuk((Owner) user);
                return;
            }
            Dokter dokter = dao.loginDokter(username, password);
            if (dokter != null) {
                bersihkan();
                frame.masukDokter(dokter);
                return;
            }
            Admin admin = dao.loginAdmin(username, password);
            if (admin != null) {
                bersihkan();
                frame.masukAdmin(admin);
            } else {
                FormUtil.peringatan(this, "Username atau password salah.");
            }
        } catch (SQLException e) {
            FormUtil.kesalahan(this, "Tidak dapat terhubung ke database.", e);
        }
    }
}
