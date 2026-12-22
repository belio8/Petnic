package ui.dokter;

import java.awt.*;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;
import java.util.Date;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import dao.PemeriksaanDAO;
import model.Dokter;
import model.Gejala;
import model.Pemeriksaan;
import model.Perawatan;
import model.StatusKunjungan;
import ui.Main;
import ui.Tema;

/**
 * Halaman Dokter: daftar antrean hari ini. Urutannya darurat -> sedang -> biasa,
 * lalu nomor antrean. Dari sini dokter memanggil pasien dan pindah ke halaman Pemeriksaan.
 */
public class HalamanLihatAntrean extends JPanel {
    private final Main frame;
    private final Dokter dokter;
    private final JLabel lblJam = new JLabel(" ", SwingConstants.RIGHT);
    private final HalamanPemeriksaan halamanPemeriksaan;      // tujuan setelah pasien dipanggil
    private final PemeriksaanDAO pemeriksaanDAO = new PemeriksaanDAO();

    private List<Pemeriksaan> daftarAntrean = new ArrayList<>();

    private final DefaultTableModel modelAntrean = new DefaultTableModel(
            new String[]{"No. Urutan", "Prioritas", "Status", "Hewan", "Jenis", "Pemilik", "Tanggal Daftar"}, 0) {
        @Override
        public boolean isCellEditable(int r, int c) {
            return false;
        }
    };
    private final JTable tabelAntrean = new JTable(modelAntrean);
    private final JTextArea txtDetail = new JTextArea(6, 30);

    public HalamanLihatAntrean(Main frame, Dokter dokter, HalamanPemeriksaan halamanPemeriksaan) {
        this.frame = frame;
        this.dokter = dokter;
        this.halamanPemeriksaan = halamanPemeriksaan;

        Tema.warnaiPrioritas(tabelAntrean, 1);
        JPanel kartuTabel = Tema.kartu("Antrean hari ini");
        kartuTabel.add(Tema.gulirTabel(tabelAntrean), BorderLayout.CENTER);
        Tema.warnaiPrioritas(tabelAntrean, 1);       // dipasang lagi setelah tabel dirapikan
        // lebar kolom: No. Urutan, Prioritas, Status, Hewan, Jenis, Pemilik, Tanggal Daftar
        int[] lebar = {60, 85, 125, 70, 70, 115, 145};
        for (int i = 0; i < lebar.length; i++) {
            tabelAntrean.getColumnModel().getColumn(i).setPreferredWidth(lebar[i]);
        }
        tabelAntrean.getColumnModel().getColumn(0).setMaxWidth(45);    // kolom "No. Urutan" tetap kecil

        txtDetail.setEditable(false);
        txtDetail.setLineWrap(true);
        txtDetail.setWrapStyleWord(true);
        txtDetail.setBorder(BorderFactory.createEmptyBorder(4, 6, 4, 6));
        JPanel kartuDetail = Tema.kartu("Detail pasien (klik salah satu baris)");
        JScrollPane sp = new JScrollPane(txtDetail);
        sp.setBorder(BorderFactory.createLineBorder(Tema.GARIS));
        kartuDetail.add(sp, BorderLayout.CENTER);

        JButton btnMuat = Tema.tombolSekunder("Muat Ulang");
        btnMuat.addActionListener(e -> lihatAntrean());
        JButton btnPanggil = Tema.tombol("Panggil Pasien Berikutnya");
        btnPanggil.addActionListener(e -> panggilPasien());
        JButton btnLanjut = Tema.tombolSekunder("Lanjutkan Pemeriksaan");
        btnLanjut.addActionListener(e -> lanjutkanPemeriksaan());

        JPanel tombol = Tema.panelPolos(new FlowLayout(FlowLayout.LEFT, 10, 0));
        tombol.add(btnPanggil);
        tombol.add(btnLanjut);
        tombol.add(btnMuat);

        JPanel tengah = Tema.panelPolos(new GridLayout(2, 1, 0, 12));
        tengah.add(kartuTabel);
        tengah.add(kartuDetail);
        JPanel isi = Tema.panelPolos(new BorderLayout(0, 12));
        isi.add(tengah, BorderLayout.CENTER);
        isi.add(tombol, BorderLayout.SOUTH);

        setLayout(new BorderLayout());
        lblJam.setBorder(BorderFactory.createEmptyBorder(10, 24, 0, 24));
        add(lblJam, BorderLayout.NORTH);
        add(Tema.halaman("Antrean Pasien", "Pasien darurat otomatis berada paling atas.", isi),
                BorderLayout.CENTER);

        tabelAntrean.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) tampilkanDetail();
        });

        lihatAntrean();
        Tema.saatDitampilkan(this, this::lihatAntrean);
    }

    @Override
    public void addNotify() {
        super.addNotify();
        new Thread(() -> {
            SimpleDateFormat hari = new SimpleDateFormat("EEEE", new Locale("id", "ID"));
            SimpleDateFormat waktu = new SimpleDateFormat("dd MMM yyyy HH:mm:ss 'WITA'", Locale.ENGLISH);
            hari.setTimeZone(TimeZone.getTimeZone("Asia/Makassar"));
            waktu.setTimeZone(TimeZone.getTimeZone("Asia/Makassar"));
            while (isDisplayable()) {
                Date sekarang = new Date();
                String jam = hari.format(sekarang) + ", " + waktu.format(sekarang);
                SwingUtilities.invokeLater(() -> lblJam.setText(jam));
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    return;
                }
            }
        }).start();
    }

    /** Memuat antrean dari database ke tabel. */
    public void lihatAntrean() {
        try {
            daftarAntrean = dokter.lihatAntrean();
            modelAntrean.setRowCount(0);
            for (Pemeriksaan p : daftarAntrean) {
                modelAntrean.addRow(new Object[]{
                        p.getNomorAntrean(),
                        p.getPrioritas().name(),
                        p.getStatus() == StatusKunjungan.DIPERIKSA ? "Sedang diperiksa" : "Menunggu",
                        p.getHewan().getNama(),
                        p.getHewan().getNamaJenis(),
                        p.getNamaOwner(),
                        new java.text.SimpleDateFormat("dd-MM-yyyy HH:mm:ss").format(p.getTanggal())});
            }
            txtDetail.setText(daftarAntrean.isEmpty() ? "Tidak ada pasien dalam antrean." : "");
        } catch (SQLException e) {
            Tema.kesalahan(this, "Gagal memuat antrean.", e);
        }
    }

    /** Menampilkan gejala, perawatan, dan keluhan dari pasien yang dipilih. */
    private void tampilkanDetail() {
        int baris = tabelAntrean.getSelectedRow();
        if (baris < 0) return;
        Pemeriksaan p = daftarAntrean.get(baris);
        try {
            pemeriksaanDAO.lengkapi(p);
            StringBuilder sb = new StringBuilder();
            sb.append("Hewan         : ").append(p.getHewan().getDetail()).append("\n");
            sb.append("Berat saat ini: ").append(p.getBeratBadanTerbaru()).append(" kg\n");
            sb.append("Kondisi       : ");
            if (p.getGejala().isEmpty()) sb.append("-");
            for (int i = 0; i < p.getGejala().size(); i++) {
                Gejala g = p.getGejala().get(i);
                sb.append(i > 0 ? ", " : "").append(g.getLabel());
            }
            sb.append("\nPerawatan     : ");
            if (p.getPerawatan().isEmpty()) sb.append("-");
            for (int i = 0; i < p.getPerawatan().size(); i++) {
                Perawatan pr = p.getPerawatan().get(i);
                sb.append(i > 0 ? ", " : "").append(pr.getNamaPerawatan());
            }
            String keluhan = p.getKeluhanLain();
            sb.append("\nKeluhan lain  : ").append(keluhan == null || keluhan.isEmpty() ? "-" : keluhan);
            txtDetail.setText(sb.toString());
        } catch (SQLException e) {
            Tema.kesalahan(this, "Gagal memuat detail pasien.", e);
        }
    }

    /** Memanggil pasien berikutnya (yang pertama berstatus MENUNGGU) lalu membuka halaman pemeriksaan. */
    private void panggilPasien() {
        Pemeriksaan berikutnya = null;
        for (Pemeriksaan p : daftarAntrean) {
            if (p.getStatus() == StatusKunjungan.MENUNGGU) {
                berikutnya = p;
                break;
            }
        }
        if (berikutnya == null) {
            Tema.info(this, "Tidak ada pasien yang menunggu.");
            return;
        }
        try {
            dokter.panggilPasien(berikutnya);
            halamanPemeriksaan.mulai(berikutnya);
            frame.bukaHalaman("pemeriksaan");
        } catch (SQLException e) {
            Tema.kesalahan(this, "Gagal memanggil pasien.", e);
        }
    }

    /** Melanjutkan pasien yang statusnya sudah DIPERIKSA (misalnya setelah aplikasi ditutup). */
    private void lanjutkanPemeriksaan() {
        int baris = tabelAntrean.getSelectedRow();
        Pemeriksaan tujuan = null;
        if (baris >= 0 && daftarAntrean.get(baris).getStatus() == StatusKunjungan.DIPERIKSA) {
            tujuan = daftarAntrean.get(baris);
        } else {
            for (Pemeriksaan p : daftarAntrean) {
                if (p.getStatus() == StatusKunjungan.DIPERIKSA) {
                    tujuan = p;
                    break;
                }
            }
        }
        if (tujuan == null) {
            Tema.info(this, "Tidak ada pasien yang sedang diperiksa.");
            return;
        }
        halamanPemeriksaan.mulai(tujuan);
        frame.bukaHalaman("pemeriksaan");
    }
}