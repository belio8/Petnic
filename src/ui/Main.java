package ui;

import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.*;

import model.Admin;
import model.Dokter;
import model.Owner;
import model.User;
import ui.admin.HalamanKelolaDataDokter;
import ui.admin.HalamanKelolaDataHewan;
import ui.admin.HalamanKelolaDataObat;
import ui.admin.HalamanKelolaDataOwner;
import ui.admin.HalamanKelolaDataPerawatan;
import ui.admin.HalamanLaporan;
import ui.admin.HalamanPantauAntrean;
import ui.dokter.HalamanLihatAntrean;
import ui.dokter.HalamanPemeriksaan;
import ui.owner.HalamanDaftarPemeriksaan;
import ui.owner.HalamanProsesPembayaran;
import ui.owner.HalamanRiwayatPemeriksaan;
import ui.umum.HalamanLogin;
import ui.umum.HalamanRegistrasi;

/**
 * Jendela utama. Main tidak berisi isi halaman, hanya "pembungkusnya":
 *   - baris judul di atas (setelah login),
 *   - menu di sisi kiri (isinya tergantung role),
 *   - area tengah yang berganti-ganti halaman memakai CardLayout.
 *
 * CardLayout = tumpukan kartu: semua halaman ditumpuk, tapi hanya satu yang terlihat.
 * Untuk pindah halaman cukup panggil bukaHalaman("nama kartu").
 */
public class Main extends JFrame {
    private final CardLayout navigasi = new CardLayout();
    private final JPanel halaman = new JPanel(navigasi);     // tumpukan halaman
    private User user;                                       // user yang sedang login (null = belum login)

    private final JPanel barisAtas = new JPanel(new BorderLayout());
    private final JLabel lblSapaan = new JLabel();
    private final JPanel menuSamping = new JPanel();
    private final Map<String, JButton> tombolMenu = new LinkedHashMap<>();

    private final HalamanLogin halamanLogin = new HalamanLogin(this);
    private final HalamanRegistrasi halamanRegistrasi = new HalamanRegistrasi(this);

    public Main() {
        super("Petnic - Klinik Hewan");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1100, 740);
        setMinimumSize(new Dimension(960, 620));
        setLocationRelativeTo(null);

        // ----- baris atas (hijau) -----
        barisAtas.setBackground(Tema.UTAMA);
        barisAtas.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 16));
        JLabel judul = new JLabel("Petnic  |  Klinik Hewan");
        judul.setFont(judul.getFont().deriveFont(Font.BOLD, 17f));
        judul.setForeground(Color.WHITE);
        lblSapaan.setForeground(Color.WHITE);
        JButton btnKeluar = Tema.tombolPutih("Keluar");
        btnKeluar.addActionListener(e -> keluar());
        JPanel kanan = Tema.panelPolos(new FlowLayout(FlowLayout.RIGHT, 14, 0));
        kanan.add(lblSapaan);
        kanan.add(btnKeluar);
        barisAtas.add(judul, BorderLayout.WEST);
        barisAtas.add(kanan, BorderLayout.EAST);

        // ----- menu samping -----
        menuSamping.setLayout(new BoxLayout(menuSamping, BoxLayout.Y_AXIS));
        menuSamping.setBackground(Color.WHITE);
        menuSamping.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, Tema.GARIS));
        menuSamping.setPreferredSize(new Dimension(210, 0));

        barisAtas.setVisible(false);
        menuSamping.setVisible(false);

        halaman.add(halamanLogin, "login");
        halaman.add(halamanRegistrasi, "registrasi");

        setLayout(new BorderLayout());
        add(barisAtas, BorderLayout.NORTH);
        add(menuSamping, BorderLayout.WEST);
        add(halaman, BorderLayout.CENTER);
    }

    /** Pindah ke halaman dengan nama tertentu dan menandai tombol menunya. */
    public void bukaHalaman(String nama) {
        navigasi.show(halaman, nama);
        for (Map.Entry<String, JButton> e : tombolMenu.entrySet()) {
            e.getValue().putClientProperty("aktif", e.getKey().equals(nama));
            e.getValue().repaint();
        }
    }

    /**
     * Dipanggil HalamanLogin setelah login berhasil.
     * Di sini halaman milik role-nya dibuat, lalu menu disusun.
     */
    public void masuk(User u) {
        this.user = u;
        String halamanAwal;

        if (u instanceof Owner) {
            Owner owner = (Owner) u;
            halaman.add(new HalamanDaftarPemeriksaan(this, owner), "daftar");
            halaman.add(new HalamanProsesPembayaran(this, owner), "pembayaran");
            halaman.add(new HalamanRiwayatPemeriksaan(this, owner), "riwayat");
            halamanAwal = "daftar";
        } else if (u instanceof Dokter) {
            Dokter dokter = (Dokter) u;
            HalamanPemeriksaan pemeriksaan = new HalamanPemeriksaan(this, dokter);
            halaman.add(pemeriksaan, "pemeriksaan");
            halaman.add(new HalamanLihatAntrean(this, dokter, pemeriksaan), "antrean");
            halamanAwal = "antrean";
        } else {
            Admin admin = (Admin) u;
            halaman.add(new HalamanPantauAntrean(this, admin), "pantau");
            halaman.add(new HalamanKelolaDataOwner(this, admin), "owner");
            halaman.add(new HalamanKelolaDataDokter(this, admin), "dokter");
            halaman.add(new HalamanKelolaDataHewan(this, admin), "hewan");
            halaman.add(new HalamanKelolaDataObat(this, admin), "obat");
            halaman.add(new HalamanKelolaDataPerawatan(this, admin), "perawatan");
            halaman.add(new HalamanLaporan(this, admin), "laporan");
            halamanAwal = "pantau";
        }

        lblSapaan.setText(u.getNama() + "  (" + u.getRole() + ")");
        buatMenu();
        barisAtas.setVisible(true);
        menuSamping.setVisible(true);
        bukaHalaman(halamanAwal);
        revalidate();
    }

    /** Menyusun tombol menu sesuai role user yang sedang login. */
    public void buatMenu() {
        menuSamping.removeAll();
        tombolMenu.clear();

        menuSamping.add(Box.createVerticalStrut(12));
        if (user instanceof Owner) {
            tambahMenu("Daftar Pemeriksaan", "daftar");
            tambahMenu("Pembayaran", "pembayaran");
            tambahMenu("Riwayat Pemeriksaan", "riwayat");
        } else if (user instanceof Dokter) {
            tambahMenu("Antrean Pasien", "antrean");
            tambahMenu("Pemeriksaan", "pemeriksaan");
        } else if (user instanceof Admin) {
            tambahMenu("Pantau Antrean", "pantau");
            tambahMenu("Data Owner", "owner");
            tambahMenu("Data Dokter", "dokter");
            tambahMenu("Data Hewan", "hewan");
            tambahMenu("Data Obat", "obat");
            tambahMenu("Data Perawatan", "perawatan");
            tambahMenu("Laporan", "laporan");
        }
        menuSamping.revalidate();
        menuSamping.repaint();
    }

    private void tambahMenu(String teks, String namaHalaman) {
        JButton b = Tema.tombolMenu(teks);
        b.addActionListener(e -> bukaHalaman(namaHalaman));
        tombolMenu.put(namaHalaman, b);
        menuSamping.add(b);
    }

    /** Keluar dari akun: halaman milik role dibuang, kembali ke halaman login. */
    public void keluar() {
        if (user != null) user.logout();
        user = null;
        halaman.removeAll();
        halamanLogin.bersihkan();
        halaman.add(halamanLogin, "login");
        halaman.add(halamanRegistrasi, "registrasi");
        barisAtas.setVisible(false);
        menuSamping.setVisible(false);
        bukaHalaman("login");
        revalidate();
        repaint();
    }

    public static void main(String[] args) {
        Tema.terapkan();
        // Swing harus dijalankan di "thread" khusus tampilan, itulah gunanya invokeLater.
        SwingUtilities.invokeLater(() -> new Main().setVisible(true));
    }
}
