package main;
import javax.swing.*;

import program.Admin;
import program.Dokter;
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
    private final HalamanDokter halamanDokter;
    private final HalamanAdmin halamanAdmin;

    public Main() {
        super("Sistem Informasi Klinik Hewan");
        halamanLogin = new HalamanLogin(this);
        halamanRegistrasi = new HalamanRegistrasi(this);
        halamanOwner = new HalamanOwner(this);
        halamanDokter = new HalamanDokter(this);
        halamanAdmin = new HalamanAdmin(this);

        halaman.add(halamanLogin, "login");
        halaman.add(halamanRegistrasi, "registrasi");
        halaman.add(halamanOwner, "owner");
        halaman.add(halamanDokter, "dokter");
        halaman.add(halamanAdmin, "admin");
        add(halaman);
        FormUtil.rapikanTabel(halaman);

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(900, 760);
        setMinimumSize(new Dimension(820, 600));
        setLocationRelativeTo(null);
        bukaHalaman("login");
    }

    public void bukaHalaman(String nama) {
        navigasi.show(halaman, nama);
    }

    void masuk(Owner owner) {
        this.user = owner;
        halamanOwner.setOwner(owner);
        bukaHalaman("owner");
    }

    void masukDokter(Dokter dokter) {
        this.user = dokter;
        halamanDokter.setDokter(dokter);
        bukaHalaman("dokter");
    }

    void masukAdmin(Admin admin) {
        this.user = admin;
        halamanAdmin.setAdmin(admin);
        bukaHalaman("admin");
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
        FormUtil.tema();
        SwingUtilities.invokeLater(() -> new Main().setVisible(true));
    }
}
