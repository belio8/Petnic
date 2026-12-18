package main;
import javax.swing.*;

import program.Owner;
import program.User;

import java.awt.*;
public class Main extends JFrame {
    private final CardLayout navigasi = new CardLayout();
    private final JPanel halaman = new JPanel(navigasi);
    User user;

    private final HalamanLogin halamanLogin;
    private final HalamanRegistrasi halamanRegistrasi;
    private final HalamanOwner halamanOwner;

    public Main() {
        super("Sistem Informasi Klinik Hewan");
        halamanLogin = new HalamanLogin(this);
        halamanRegistrasi = new HalamanRegistrasi(this);
        halamanOwner = new HalamanOwner(this);

        halaman.add(halamanLogin, "login");
        halaman.add(halamanRegistrasi, "registrasi");
        halaman.add(halamanOwner, "owner");
        add(halaman);

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(780, 760);
        setLocationRelativeTo(null);
        bukaHalaman("login");
    }

    public void bukaHalaman(String nama) {
        navigasi.show(halaman, nama);
    }

    /** Dipanggil setelah login berhasil. */
    void masuk(Owner owner) {
        this.user = owner;
        halamanOwner.setOwner(owner);
        bukaHalaman("owner");
    }

    void keluar() {
        if (user != null) user.logout();
        this.user = null;
        halamanLogin.bersihkan();
        bukaHalaman("login");
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) { /* pakai tampilan bawaan */ }
        SwingUtilities.invokeLater(() -> new Main().setVisible(true));
    }
}