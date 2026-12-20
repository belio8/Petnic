package main;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

import dao.DokterDAO;
import dao.RekamMedisDAO;
import program.Dokter;
import program.Obat;
import program.PasienAntrean;
import program.RekamMedis;
import program.ResepObat;

import java.awt.*;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class HalamanDokter extends JPanel {
    private final Main frame;
    private Dokter dokter;

    private final DokterDAO dokterDAO = new DokterDAO();
    private final RekamMedisDAO rekamMedisDAO = new RekamMedisDAO();
    private final NumberFormat rupiah = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID"));

    private final CardLayout cardIsi = new CardLayout();
    private final JPanel panelIsi = new JPanel(cardIsi);

    private final JLabel lblSapaan = new JLabel(" ");
    private final JLabel lblSedangDiperiksa = new JLabel(" ");
    private final JButton btnLanjutkan = new JButton("Lanjutkan Pemeriksaan");
    private final DefaultTableModel modelAntrean = new DefaultTableModel(
            new String[]{"No", "Prioritas", "Hewan", "Jenis", "Owner", "Keluhan lain"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable tabelAntrean = new JTable(modelAntrean);
    private final JButton btnPanggil = new JButton("Panggil Pasien Berikutnya");
    private final JButton btnMuatUlang = new JButton("Muat Ulang");
    private final JButton btnKeluar = new JButton("Keluar");
    private List<PasienAntrean> daftarAntrean = new ArrayList<>();
    private PasienAntrean pasienDiperiksa;

    private final JLabel lblJudulPeriksa = new JLabel(" ");
    private final JLabel lblDataPasien = new JLabel(" ");
    private final JTextArea txtHasil = new JTextArea(3, 30);
    private final JTextField txtDiagnosis = new JTextField(30);
    private final JTextField txtTindakan = new JTextField(30);

    private final JTextField txtCariObat = new JTextField(10);
    private final JComboBox<Obat> cbObat = new JComboBox<>();
    private final JSpinner spJumlah = new JSpinner(new SpinnerNumberModel(1, 1, 999, 1));
    private final JButton btnTambahObat = new JButton("+ Tambah");
    private final JButton btnHapusObat = new JButton("Hapus Obat");
    private final JLabel lblHargaObat = new JLabel(" ");
    private final DefaultTableModel modelResep = new DefaultTableModel(
            new String[]{"Obat", "Harga", "Jumlah", "Subtotal"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable tabelResep = new JTable(modelResep);
    private final JLabel lblTotal = new JLabel(" ");

    private final JButton btnSimpan = new JButton("Simpan Rekam Medis");
    private final JButton btnSelesai = new JButton("Selesaikan Layanan");
    private final JButton btnKembali = new JButton("Kembali ke Antrean");

    private List<Obat> semuaObat = new ArrayList<>();
    private final List<ResepObat> resep = new ArrayList<>();
    private double biayaPerawatan = 0;
    private boolean sudahDisimpan = false;

    public HalamanDokter(Main frame) {
        this.frame = frame;
        setLayout(new BorderLayout());

        panelIsi.add(buatTampilanAntrean(), "antrean");
        panelIsi.add(buatTampilanPeriksa(), "periksa");
        add(panelIsi, BorderLayout.CENTER);

        pasangAksi();

        Timer timer = new Timer(5000, e -> {
            if (dokter != null && tabelAntrean.isShowing()) muatAntrean();
        });
        timer.start();
    }

    private JPanel kotak(String judul) {
        JPanel p = new JPanel(new BorderLayout(0, 6));
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(judul),
                BorderFactory.createEmptyBorder(4, 8, 8, 8)));
        return p;
    }

    private JPanel buatTampilanAntrean() {
        JPanel p = new JPanel(new BorderLayout());

        JPanel header = new JPanel(new BorderLayout());
        header.setBorder(FormUtil.garisBawah());
        lblSapaan.setFont(lblSapaan.getFont().deriveFont(Font.BOLD, 16f));
        header.add(lblSapaan, BorderLayout.CENTER);
        header.add(btnKeluar, BorderLayout.EAST);
        p.add(header, BorderLayout.NORTH);

        JPanel isi = new JPanel(new BorderLayout(0, 8));
        isi.setBorder(BorderFactory.createEmptyBorder(0, 16, 8, 16));

        JPanel kotakAktif = kotak("Pasien sedang diperiksa");
        kotakAktif.add(lblSedangDiperiksa, BorderLayout.CENTER);
        kotakAktif.add(btnLanjutkan, BorderLayout.EAST);
        isi.add(kotakAktif, BorderLayout.NORTH);

        JPanel kotakAntrean = kotak("Antrean pasien hari ini (urut prioritas: Darurat, Sedang, Biasa)");
        tabelAntrean.getColumnModel().getColumn(0).setMaxWidth(45);
        kotakAntrean.add(new JScrollPane(tabelAntrean), BorderLayout.CENTER);
        isi.add(kotakAntrean, BorderLayout.CENTER);
        p.add(isi, BorderLayout.CENTER);

        JPanel bawah = new JPanel();
        bawah.setBorder(BorderFactory.createEmptyBorder(6, 0, 12, 0));
        bawah.add(btnMuatUlang);
        bawah.add(btnPanggil);
        p.add(bawah, BorderLayout.SOUTH);
        return p;
    }

    private JPanel buatTampilanPeriksa() {
        JPanel p = new JPanel(new BorderLayout());

        JPanel header = new JPanel(new BorderLayout());
        header.setBorder(FormUtil.garisBawah());
        lblJudulPeriksa.setFont(lblJudulPeriksa.getFont().deriveFont(Font.BOLD, 16f));
        header.add(lblJudulPeriksa, BorderLayout.CENTER);
        header.add(btnKembali, BorderLayout.EAST);
        p.add(header, BorderLayout.NORTH);

        JPanel isi = new JPanel();
        isi.setLayout(new BoxLayout(isi, BoxLayout.Y_AXIS));
        isi.setBorder(BorderFactory.createEmptyBorder(0, 16, 8, 16));

        // 1. data pasien
        JPanel kotakPasien = kotak("1. Data pasien");
        kotakPasien.add(lblDataPasien, BorderLayout.CENTER);
        isi.add(kotakPasien);

        // 2. hasil pemeriksaan
        JPanel kotakHasil = kotak("2. Hasil pemeriksaan");
        JPanel form = FormUtil.panelForm();
        txtHasil.setLineWrap(true);
        txtHasil.setWrapStyleWord(true);
        FormUtil.baris(form, 0, "Hasil pemeriksaan", new JScrollPane(txtHasil));
        FormUtil.baris(form, 1, "Diagnosis *", txtDiagnosis);
        FormUtil.baris(form, 2, "Tindakan", txtTindakan);
        kotakHasil.add(form, BorderLayout.CENTER);
        isi.add(kotakHasil);

        // 3. resep obat
        JPanel kotakResep = kotak("3. Resep obat (ketik nama obat untuk mencari)");
        JPanel pilih = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        pilih.add(new JLabel("Cari:"));
        pilih.add(txtCariObat);
        cbObat.setPreferredSize(new Dimension(200, cbObat.getPreferredSize().height));
        pilih.add(cbObat);
        pilih.add(new JLabel("Jumlah:"));
        pilih.add(spJumlah);
        pilih.add(btnTambahObat);
        JPanel atasResep = new JPanel(new BorderLayout(0, 4));
        atasResep.add(pilih, BorderLayout.NORTH);
        atasResep.add(lblHargaObat, BorderLayout.SOUTH);

        JScrollPane gulirResep = new JScrollPane(tabelResep);
        gulirResep.setPreferredSize(new Dimension(600, 110));
        JPanel bawahResep = new JPanel(new BorderLayout());
        bawahResep.add(btnHapusObat, BorderLayout.WEST);
        lblTotal.setFont(lblTotal.getFont().deriveFont(Font.BOLD, 13f));
        bawahResep.add(lblTotal, BorderLayout.EAST);

        kotakResep.add(atasResep, BorderLayout.NORTH);
        kotakResep.add(gulirResep, BorderLayout.CENTER);
        kotakResep.add(bawahResep, BorderLayout.SOUTH);
        isi.add(kotakResep);

        JScrollPane scroll = new JScrollPane(isi);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        p.add(scroll, BorderLayout.CENTER);

        JPanel bawah = new JPanel();
        bawah.setBorder(BorderFactory.createEmptyBorder(6, 0, 12, 0));
        bawah.add(btnSimpan);
        bawah.add(btnSelesai);
        p.add(bawah, BorderLayout.SOUTH);
        return p;
    }

    private void pasangAksi() {
        btnKeluar.addActionListener(e -> frame.keluar());
        btnMuatUlang.addActionListener(e -> muatAntrean());
        btnPanggil.addActionListener(e -> panggilPasien());
        btnLanjutkan.addActionListener(e -> bukaPemeriksaan(pasienDiperiksa));
        btnKembali.addActionListener(e -> tampilkanAntrean());

        // setiap kali teks pencarian berubah, pilihan obat disaring
        txtCariObat.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { saringObat(); }
            public void removeUpdate(DocumentEvent e) { saringObat(); }
            public void changedUpdate(DocumentEvent e) { saringObat(); }
        });
        // harga obat tampil otomatis saat obat dipilih
        cbObat.addActionListener(e -> tampilkanHargaObat());
        btnTambahObat.addActionListener(e -> tambahObat());
        btnHapusObat.addActionListener(e -> hapusObat());
        btnSimpan.addActionListener(e -> simpanRekamMedis());
        btnSelesai.addActionListener(e -> selesaikanLayanan());
    }

    void setDokter(Dokter d) {
        this.dokter = d;
        lblSapaan.setText("Halo, " + d.getNama());
        tampilkanAntrean();
    }

    private void tampilkanAntrean() {
        muatAntrean();
        cardIsi.show(panelIsi, "antrean");
    }

    private void muatAntrean() {
        try {
            daftarAntrean = dokterDAO.ambilAntrean();
            modelAntrean.setRowCount(0);
            for (PasienAntrean a : daftarAntrean) {
                modelAntrean.addRow(new Object[]{a.nomorAntrean, a.prioritas, a.namaHewan, a.getNamaJenis(),
                        a.namaOwner, a.keluhanLain == null ? "-" : a.keluhanLain});
            }

            // dokter menyelesaikan satu pasien dulu sebelum memanggil pasien berikutnya
            pasienDiperiksa = dokterDAO.ambilPasienDiperiksa();
            if (pasienDiperiksa != null) {
                lblSedangDiperiksa.setText("No " + pasienDiperiksa.nomorAntrean + "  " + pasienDiperiksa.namaHewan
                        + " (" + pasienDiperiksa.getNamaJenis() + "), owner " + pasienDiperiksa.namaOwner);
                btnLanjutkan.setVisible(true);
                btnPanggil.setEnabled(false);
            } else {
                lblSedangDiperiksa.setText("Belum ada pasien yang sedang diperiksa.");
                btnLanjutkan.setVisible(false);
                btnPanggil.setEnabled(!daftarAntrean.isEmpty());
            }
        } catch (SQLException e) {
            FormUtil.kesalahan(this, "Gagal memuat antrean.", e);
        }
    }
//panggil priorotas tinggi
    private void panggilPasien() {
        if (daftarAntrean.isEmpty()) {
            FormUtil.info(this, "Tidak ada pasien yang menunggu.");
            return;
        }
        PasienAntrean p = daftarAntrean.get(0);
        try {
            if (!dokterDAO.panggilPasien(p.idPemeriksaan)) {
                FormUtil.info(this, "Pasien ini sudah dipanggil. Antrean dimuat ulang.");
                muatAntrean();
                return;
            }
            FormUtil.info(this, "Pasien nomor " + p.nomorAntrean + " (" + p.namaHewan + ", milik "
                    + p.namaOwner + ") dipanggil.\nStatus berubah menjadi DIPERIKSA.");
            bukaPemeriksaan(p);
        } catch (SQLException e) {
            FormUtil.kesalahan(this, "Gagal memanggil pasien.", e);
        }
    }

    private void bukaPemeriksaan(PasienAntrean p) {
        if (p == null) return;
        try {
            dokterDAO.lengkapiDataPasien(p);
            semuaObat = dokterDAO.ambilDaftarObat();
            biayaPerawatan = dokterDAO.ambilBiayaPerawatan(p.idPemeriksaan);
            sudahDisimpan = rekamMedisDAO.sudahAda(p.idPemeriksaan);
        } catch (SQLException e) {
            FormUtil.kesalahan(this, "Gagal memuat data pasien.", e);
            return;
        }
        pasienDiperiksa = p;

        lblJudulPeriksa.setText("Pemeriksaan pasien nomor " + p.nomorAntrean);
        lblDataPasien.setText("<html><table>"
                + baris("Hewan", "<b>" + p.namaHewan + "</b> (" + p.getNamaJenis() + "), " + p.infoKhusus)
                + baris("Berat", p.beratBadan + " kg")
                + baris("Owner", p.namaOwner)
                + baris("Prioritas", "<b>" + p.prioritas + "</b>")
                + baris("Gejala", p.gejala)
                + baris("Keluhan lain", p.keluhanLain == null ? "-" : p.keluhanLain)
                + baris("Perawatan", p.perawatan)
                + "</table></html>");

        txtHasil.setText("");
        txtDiagnosis.setText("");
        txtTindakan.setText("");
        txtCariObat.setText("");
        spJumlah.setValue(1);
        resep.clear();
        tampilkanResep();
        saringObat();
        aturKeadaan();
        if (sudahDisimpan) {
            FormUtil.info(this, "Rekam medis pasien ini sudah tersimpan.\nTekan Selesaikan Layanan untuk menyelesaikan.");
        }
        cardIsi.show(panelIsi, "periksa");
    }

    private String baris(String label, String nilai) {
        return "<tr><td width='90'>" + label + "</td><td>" + nilai + "</td></tr>";
    }

    private void aturKeadaan() {
        boolean bisaDiisi = !sudahDisimpan;
        txtHasil.setEnabled(bisaDiisi);
        txtDiagnosis.setEnabled(bisaDiisi);
        txtTindakan.setEnabled(bisaDiisi);
        txtCariObat.setEnabled(bisaDiisi);
        cbObat.setEnabled(bisaDiisi);
        spJumlah.setEnabled(bisaDiisi);
        btnTambahObat.setEnabled(bisaDiisi);
        btnHapusObat.setEnabled(bisaDiisi);
        btnSimpan.setEnabled(bisaDiisi);
        btnSelesai.setEnabled(sudahDisimpan);
    }

    private void saringObat() {
        String kata = txtCariObat.getText().trim().toLowerCase();
        cbObat.removeAllItems();
        for (Obat o : semuaObat) {
            if (o.getNamaObat().toLowerCase().contains(kata)) cbObat.addItem(o);
        }
        tampilkanHargaObat();
    }

    private void tampilkanHargaObat() {
        Obat o = (Obat) cbObat.getSelectedItem();
        lblHargaObat.setText(o == null ? "Obat tidak ditemukan." : "Harga " + o.getNamaObat() + ": " + rupiah.format(o.getHarga()));
    }

    private void tambahObat() {
        Obat o = (Obat) cbObat.getSelectedItem();
        if (o == null) {
            FormUtil.peringatan(this, "Pilih obat terlebih dahulu.");
            return;
        }
        int jumlah = (Integer) spJumlah.getValue();
        // obat yang sama digabung jumlahnya
        for (ResepObat r : resep) {
            if (r.getObat().getIdObat() == o.getIdObat()) {
                r.setJumlah(r.getJumlah() + jumlah);
                tampilkanResep();
                return;
            }
        }
        resep.add(new ResepObat(o, jumlah));
        tampilkanResep();
        txtCariObat.setText("");
        spJumlah.setValue(1);
    }

    private void hapusObat() {
        int baris = tabelResep.getSelectedRow();
        if (baris < 0) {
            FormUtil.peringatan(this, "Pilih obat di tabel yang ingin dihapus.");
            return;
        }
        resep.remove(baris);
        tampilkanResep();
    }

    private void tampilkanResep() {
        modelResep.setRowCount(0);
        double totalObat = 0;
        for (ResepObat r : resep) {
            modelResep.addRow(new Object[]{r.getObat().getNamaObat(), rupiah.format(r.getObat().getHarga()),
                    r.getJumlah(), rupiah.format(r.getSubtotal())});
            totalObat += r.getSubtotal();
        }
        lblTotal.setText("Obat " + rupiah.format(totalObat) + "  +  Perawatan " + rupiah.format(biayaPerawatan)
                + "  =  Total " + rupiah.format(totalObat + biayaPerawatan));
    }

    private void simpanRekamMedis() {
        String diagnosis = txtDiagnosis.getText().trim();
        if (diagnosis.isEmpty()) {
            FormUtil.peringatan(this, "Diagnosis wajib diisi.");
            txtDiagnosis.requestFocus();
            return;
        }
        RekamMedis rm = new RekamMedis(pasienDiperiksa.idPemeriksaan, dokter.getIdUser());
        rm.setHasilPemeriksaan(txtHasil.getText().trim());
        rm.setDiagnosis(diagnosis);
        rm.setTindakan(txtTindakan.getText().trim());
        rm.getResep().addAll(resep);

        int jawab = JOptionPane.showConfirmDialog(this,
                "Simpan rekam medis? Setelah disimpan, data tidak bisa diubah lagi.",
                "Simpan Rekam Medis", JOptionPane.YES_NO_OPTION);
        if (jawab != JOptionPane.YES_OPTION) return;

        try {
            rekamMedisDAO.simpan(rm);
            sudahDisimpan = true;
            aturKeadaan();
            FormUtil.info(this, "Rekam medis berhasil disimpan.\n"
                    + "Total biaya: " + rupiah.format(rm.getTotalObat() + biayaPerawatan)
                    + "\nTekan Selesaikan Layanan untuk mengirim tagihan ke owner.");
        } catch (SQLException e) {
            FormUtil.kesalahan(this, "Rekam medis gagal disimpan. Tidak ada data yang tersimpan.", e);
        }
    }

    private void selesaikanLayanan() {
        int jawab = JOptionPane.showConfirmDialog(this,
                "Selesaikan layanan untuk " + pasienDiperiksa.namaHewan + "?",
                "Selesaikan Layanan", JOptionPane.YES_NO_OPTION);
        if (jawab != JOptionPane.YES_OPTION) return;
        try {
            double total = dokterDAO.selesaikanLayanan(pasienDiperiksa.idPemeriksaan);
            FormUtil.info(this, "Layanan selesai. Tagihan " + rupiah.format(total) + " sudah dibuat untuk owner.");
            pasienDiperiksa = null;
            tampilkanAntrean();
        } catch (SQLException e) {
            FormUtil.kesalahan(this, "Gagal menyelesaikan layanan.", e);
        }
    }
}