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
        judul.setFont(judul.getFont().deriveFont(Font.BOLD, 24f));
        judul.setBorder(BorderFactory.createEmptyBorder(40, 0, 10, 0));
        add(judul, BorderLayout.NORTH);

        JPanel form = FormUtil.panelForm();
        FormUtil.baris(form, 0, "Username", txtUsername);
        FormUtil.baris(form, 1, "Password", txtPassword);

        JPanel tombol = new JPanel();
        tombol.add(btnLogin);
        tombol.add(btnDaftar);

        JPanel tengah = new JPanel(new BorderLayout());
        tengah.setBorder(BorderFactory.createEmptyBorder(20, 180, 20, 180));
        tengah.add(form, BorderLayout.CENTER);
        tengah.add(tombol, BorderLayout.SOUTH);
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
