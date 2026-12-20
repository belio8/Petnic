package ui.umum;

import java.awt.*;
import java.sql.SQLException;
import javax.swing.*;

import dao.UserDAO;
import model.User;
import ui.Main;
import ui.Tema;

/** Halaman pertama: login. Setelah berhasil, Main yang menyiapkan halaman sesuai role. */
public class HalamanLogin extends JPanel {
    private final Main frame;
    private final UserDAO userDAO = new UserDAO();

    private final JTextField txtUsername = new JTextField(20);
    private final JPasswordField txtPassword = new JPasswordField(20);

    public HalamanLogin(Main frame) {
        this.frame = frame;
        setLayout(new GridBagLayout());          // GridBagLayout tanpa aturan = isi otomatis di tengah

        JLabel judul = new JLabel("Petnic");
        judul.setFont(judul.getFont().deriveFont(Font.BOLD, 34f));
        judul.setForeground(Tema.UTAMA);
        judul.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel sub = Tema.keterangan("Sistem Informasi Klinik Hewan");
        sub.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel form = Tema.panelPolos(new GridBagLayout());
        Tema.barisForm(form, 0, "Username", txtUsername);
        Tema.barisForm(form, 1, "Password", txtPassword);

        JButton btnMasuk = Tema.tombol("Masuk");
        btnMasuk.addActionListener(e -> prosesLogin());
        JButton btnDaftar = Tema.tombolSekunder("Daftar akun baru");
        btnDaftar.addActionListener(e -> frame.bukaHalaman("registrasi"));

        JPanel tombol = Tema.panelPolos(new GridLayout(0, 1, 0, 8));
        tombol.add(btnMasuk);
        tombol.add(btnDaftar);

        JPanel kartu = Tema.kartu(null);
        kartu.setLayout(new BorderLayout(0, 14));
        kartu.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Tema.GARIS),
                BorderFactory.createEmptyBorder(24, 30, 24, 30)));
        JPanel atas = Tema.panelPolos(null);
        atas.setLayout(new BoxLayout(atas, BoxLayout.Y_AXIS));
        atas.add(judul);
        atas.add(sub);
        kartu.add(atas, BorderLayout.NORTH);
        kartu.add(form, BorderLayout.CENTER);
        kartu.add(tombol, BorderLayout.SOUTH);
        add(kartu);

        // tekan Enter di kolom password = klik Masuk
        txtPassword.addActionListener(e -> prosesLogin());
    }

    /** Membaca isian lalu mencocokkannya dengan database. */
    private void prosesLogin() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            Tema.peringatan(this, "Username dan password harus diisi.");
            return;
        }
        try {
            User user = userDAO.login(username, password);
            if (user == null) {
                Tema.peringatan(this, "Username atau password salah.");
                return;
            }
            bersihkan();
            frame.masuk(user);
        } catch (SQLException e) {
            Tema.kesalahan(this, "Tidak bisa terhubung ke database. Pastikan MySQL sudah menyala.", e);
        }
    }

    public void bersihkan() {
        txtUsername.setText("");
        txtPassword.setText("");
    }
}
