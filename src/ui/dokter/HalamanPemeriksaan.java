package ui.dokter;

import java.awt.*;
import java.sql.SQLException;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import dao.ObatDAO;
import dao.PemeriksaanDAO;
import model.Dokter;
import model.Gejala;
import model.Obat;
import model.Pemeriksaan;
import model.Perawatan;
import model.RekamMedis;
import model.ResepObat;
import ui.Main;
import ui.Tema;

/**
 * Halaman Dokter untuk memeriksa satu pasien:
 * mengisi hasil/diagnosis/tindakan, memilih obat, menyimpan rekam medis, lalu menyelesaikan layanan.
 * Pasien dikirim dari HalamanLihatAntrean lewat method mulai().
 */
public class HalamanPemeriksaan extends JPanel {
    private final Main frame;
    private final Dokter dokter;
    private final ObatDAO obatDAO = new ObatDAO();
    private final PemeriksaanDAO pemeriksaanDAO = new PemeriksaanDAO();

    private Pemeriksaan pasien;            // pasien yang sedang diperiksa (null = belum ada)
    private RekamMedis rekam;              // rekam medis pasien tersebut

    // dua "kartu": satu untuk kondisi kosong, satu untuk form pemeriksaan
    private final CardLayout kartuHalaman = new CardLayout();
    private final JPanel panelUtama = new JPanel(kartuHalaman);

    private final JTextArea txtInfoPasien = new JTextArea(6, 30);
    private final JTextArea txtHasil = new JTextArea(3, 30);
    private final JTextArea txtDiagnosis = new JTextArea(2, 30);
    private final JTextArea txtTindakan = new JTextArea(2, 30);

    private final JComboBox<Obat> cbObat = new JComboBox<>();
    private final JSpinner spJumlah = new JSpinner(new SpinnerNumberModel(1, 1, 99, 1));
    private final DefaultTableModel modelResep = new DefaultTableModel(
            new String[]{"Obat", "Harga", "Jumlah", "Subtotal"}, 0) {
        @Override
        public boolean isCellEditable(int r, int c) {
            return false;
        }
    };
    private final JTable tabelResep = new JTable(modelResep);
    private final JLabel lblBiaya = new JLabel(" ");

    public HalamanPemeriksaan(Main frame, Dokter dokter) {
        this.frame = frame;
        this.dokter = dokter;

        // ----- tampilan kalau belum ada pasien -----
        JLabel kosong = new JLabel("Belum ada pasien yang sedang diperiksa. Panggil pasien dari menu Antrean Pasien.",
                SwingConstants.CENTER);
        kosong.setForeground(Tema.TEKS_PUDAR);

        panelUtama.setOpaque(false);
        panelUtama.add(kosong, "kosong");
        panelUtama.add(Tema.gulir(buatIsi()), "isi");

        setLayout(new BorderLayout());
        add(Tema.halaman("Pemeriksaan", "Isi rekam medis pasien yang sedang diperiksa.", panelUtama),
                BorderLayout.CENTER);
        kartuHalaman.show(panelUtama, "kosong");
    }

    private JComponent buatIsi() {
        Tema.PanelGulir isi = new Tema.PanelGulir();

        // ----- data pasien -----
        JPanel kartuPasien = Tema.kartu("Data pasien");
        txtInfoPasien.setEditable(false);
        txtInfoPasien.setOpaque(false);
        txtInfoPasien.setLineWrap(true);
        txtInfoPasien.setWrapStyleWord(true);
        kartuPasien.add(txtInfoPasien, BorderLayout.CENTER);

        // ----- rekam medis -----
        JPanel kartuRekam = Tema.kartu("Rekam medis");
        JPanel form = Tema.panelPolos(new GridBagLayout());
        Tema.barisForm(form, 0, "Hasil pemeriksaan", kotakTeks(txtHasil));
        Tema.barisForm(form, 1, "Diagnosis *", kotakTeks(txtDiagnosis));
        Tema.barisForm(form, 2, "Tindakan", kotakTeks(txtTindakan));
        kartuRekam.add(form, BorderLayout.CENTER);

        // ----- obat -----
        JPanel kartuObat = Tema.kartu("Resep obat");
        JButton btnTambah = Tema.tombolSekunder("Tambah Obat");
        btnTambah.addActionListener(e -> pilihObat());
        JButton btnHapus = Tema.tombolSekunder("Hapus Obat Terpilih");
        btnHapus.addActionListener(e -> hapusObat());
        cbObat.setPreferredSize(new Dimension(260, 30));
        JPanel barisObat = Tema.panelPolos(new FlowLayout(FlowLayout.LEFT, 8, 0));
        barisObat.add(new JLabel("Obat"));
        barisObat.add(cbObat);
        barisObat.add(new JLabel("Jumlah"));
        barisObat.add(spJumlah);
        // tombol dipisah ke baris sendiri supaya tidak terpotong saat jendela sempit
        JPanel barisTombolObat = Tema.panelPolos(new FlowLayout(FlowLayout.LEFT, 8, 0));
        barisTombolObat.add(btnTambah);
        barisTombolObat.add(btnHapus);
        JPanel atasObat = Tema.panelPolos(new BorderLayout(0, 8));
        atasObat.add(barisObat, BorderLayout.NORTH);
        atasObat.add(barisTombolObat, BorderLayout.SOUTH);
        JScrollPane spResep = Tema.gulirTabel(tabelResep);
        spResep.setPreferredSize(new Dimension(100, 120));
        // NORTH sudah dipakai judul kartu, jadi baris obat + tabel digabung di CENTER
        JPanel isiObat = Tema.panelPolos(new BorderLayout(0, 8));
        isiObat.add(atasObat, BorderLayout.NORTH);
        isiObat.add(spResep, BorderLayout.CENTER);
        kartuObat.add(isiObat, BorderLayout.CENTER);

        // ----- biaya + tombol -----
        JPanel kartuBiaya = Tema.kartu("Perkiraan biaya");
        lblBiaya.setFont(lblBiaya.getFont().deriveFont(Font.BOLD, 14f));
        kartuBiaya.add(lblBiaya, BorderLayout.CENTER);

        JButton btnSimpan = Tema.tombolSekunder("Simpan Rekam Medis");
        btnSimpan.addActionListener(e -> simpanRekamMedis());
        JButton btnSelesai = Tema.tombol("Selesaikan Layanan");
        btnSelesai.addActionListener(e -> selesaikanLayanan());
        JButton btnKembali = Tema.tombolSekunder("Kembali ke Antrean");
        btnKembali.addActionListener(e -> frame.bukaHalaman("antrean"));
        JPanel tombol = Tema.panelPolos(new FlowLayout(FlowLayout.LEFT, 10, 0));
        tombol.add(btnKembali);
        tombol.add(btnSimpan);
        tombol.add(btnSelesai);
        tombol.setAlignmentX(Component.LEFT_ALIGNMENT);
        tombol.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));

        isi.add(kartuPasien);
        isi.add(Box.createVerticalStrut(12));
        isi.add(kartuRekam);
        isi.add(Box.createVerticalStrut(12));
        isi.add(kartuObat);
        isi.add(Box.createVerticalStrut(12));
        isi.add(kartuBiaya);
        isi.add(Box.createVerticalStrut(14));
        isi.add(tombol);
        return isi;
    }

    private JScrollPane kotakTeks(JTextArea area) {
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setBorder(BorderFactory.createEmptyBorder(3, 6, 3, 6));
        JScrollPane sp = new JScrollPane(area);
        sp.setBorder(BorderFactory.createLineBorder(Tema.GARIS));
        return sp;
    }

    // ================================================================ alur pemeriksaan

    /** Dipanggil HalamanLihatAntrean: mulai memeriksa pasien p. */
    public void mulai(Pemeriksaan p) {
        try {
            pemeriksaanDAO.lengkapi(p);        // gejala, perawatan, dan rekam medis lama (kalau ada)
            pasien = p;
            // kalau rekam medis sudah pernah disimpan, lanjutkan; kalau belum, buat yang baru
            rekam = (p.getRekamMedis() != null) ? p.getRekamMedis() : dokter.inputPemeriksaan(p);

            // daftar obat
            cbObat.removeAllItems();
            for (Obat o : obatDAO.ambilSemua()) cbObat.addItem(o);

            tampilkanData();
            kartuHalaman.show(panelUtama, "isi");
        } catch (SQLException e) {
            Tema.kesalahan(this, "Gagal membuka pemeriksaan.", e);
        }
    }

    /** Mengisi semua tampilan dari data pasien dan rekam medis. */
    private void tampilkanData() {
        StringBuilder sb = new StringBuilder();
        sb.append("Antrean ").append(pasien.getKodeAntrean())
          .append("  |  Prioritas ").append(pasien.getPrioritas()).append("\n");
        sb.append("Hewan   : ").append(pasien.getHewan().getDetail()).append("\n");
        sb.append("Pemilik : ").append(pasien.getNamaOwner()).append("\n");
        sb.append("Berat   : ").append(pasien.getBeratBadanTerbaru()).append(" kg\n");
        sb.append("Kondisi : ");
        if (pasien.getGejala().isEmpty()) sb.append("-");
        for (int i = 0; i < pasien.getGejala().size(); i++) {
            Gejala g = pasien.getGejala().get(i);
            sb.append(i > 0 ? ", " : "").append(g.getLabel());
        }
        sb.append("\nPerawatan: ");
        if (pasien.getPerawatan().isEmpty()) sb.append("-");
        for (int i = 0; i < pasien.getPerawatan().size(); i++) {
            Perawatan pr = pasien.getPerawatan().get(i);
            sb.append(i > 0 ? ", " : "").append(pr.getNamaPerawatan());
        }
        String keluhan = pasien.getKeluhanLain();
        sb.append("\nKeluhan lain: ").append(keluhan == null || keluhan.isEmpty() ? "-" : keluhan);
        txtInfoPasien.setText(sb.toString());

        txtHasil.setText(rekam.getHasilPemeriksaan());
        txtDiagnosis.setText(rekam.getDiagnosis());
        txtTindakan.setText(rekam.getTindakan());
        tampilkanResep();
    }

    /** Mengambil isian form dan memasukkannya ke objek rekam medis. */
    private void inputPemeriksaan() {
        rekam.setHasilPemeriksaan(txtHasil.getText().trim());
        rekam.setDiagnosis(txtDiagnosis.getText().trim());
        rekam.setTindakan(txtTindakan.getText().trim());
    }

    /** Menambahkan obat yang dipilih ke resep. */
    private void pilihObat() {
        Obat obat = (Obat) cbObat.getSelectedItem();
        if (obat == null) {
            Tema.peringatan(this, "Belum ada data obat. Minta admin menambahkannya.");
            return;
        }
        int jumlah = (Integer) spJumlah.getValue();
        dokter.pilihObat(rekam, obat, jumlah);
        spJumlah.setValue(1);
        tampilkanResep();
    }

    private void hapusObat() {
        int baris = tabelResep.getSelectedRow();
        if (baris < 0) {
            Tema.peringatan(this, "Klik dulu obat yang ingin dihapus dari tabel.");
            return;
        }
        rekam.getResep().remove(baris);
        tampilkanResep();
    }

    /** Menyegarkan tabel resep dan perkiraan biaya. */
    private void tampilkanResep() {
        modelResep.setRowCount(0);
        List<ResepObat> resep = rekam.getResep();
        for (ResepObat r : resep) {
            modelResep.addRow(new Object[]{r.getObat().getNamaObat(), Tema.rupiah(r.getObat().getHarga()),
                    r.getJumlah(), Tema.rupiah(r.hitungSubtotal())});
        }
        double biayaHewan = pasien.getHewan().hitungBiayaHewan();
        double biayaPerawatan = 0;
        for (Perawatan p : pasien.getPerawatan()) biayaPerawatan += p.getHarga();
        lblBiaya.setText("Pemeriksaan " + Tema.rupiah(biayaHewan)
                + "  +  Perawatan " + Tema.rupiah(biayaPerawatan)
                + "  +  Obat " + Tema.rupiah(rekam.hitungBiayaObat())
                + "  =  " + Tema.rupiah(pasien.hitungTotalBiaya()));
    }

    private void simpanRekamMedis() {
        inputPemeriksaan();
        try {
            dokter.simpanRekamMedis(rekam);
            Tema.info(this, "Rekam medis berhasil disimpan.");
        } catch (SQLException e) {
            Tema.kesalahan(this, "Gagal menyimpan rekam medis.", e);
        }
    }

    /** Menyimpan rekam medis lalu menutup pemeriksaan: status SELESAI dan tagihan dibuat. */
    private void selesaikanLayanan() {
        inputPemeriksaan();
        if (rekam.getDiagnosis().isEmpty()) {
            Tema.peringatan(this, "Diagnosis harus diisi sebelum layanan diselesaikan.");
            return;
        }
        if (!Tema.konfirmasi(this, "Selesaikan layanan untuk " + pasien.getHewan().getNama()
                + "?\nTotal tagihan: " + Tema.rupiah(pasien.hitungTotalBiaya()))) return;
        try {
            dokter.simpanRekamMedis(rekam);
            dokter.selesaikanLayanan(pasien);
            Tema.info(this, "Layanan selesai. Tagihan " + Tema.rupiah(pasien.hitungTotalBiaya())
                    + " sudah dikirim ke owner.");
            pasien = null;
            rekam = null;
            kartuHalaman.show(panelUtama, "kosong");
            frame.bukaHalaman("antrean");
        } catch (SQLException e) {
            Tema.kesalahan(this, "Gagal menyelesaikan layanan.", e);
        }
    }
}