package ui.owner;

import java.awt.*;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

import javax.swing.*;

import dao.HewanDAO;
import dao.PerawatanDAO;
import model.Gejala;
import model.Hewan;
import model.Owner;
import model.Pemeriksaan;
import model.Perawatan;
import model.PrioritasAntrean;
import ui.Main;
import ui.Tema;

/**
 * Halaman Owner untuk mendaftarkan pemeriksaan. Urutan isiannya:
 *   1. pilih hewan (yang sudah ada, atau tambah hewan baru)
 *   2. centang kondisi/gejala  -> prioritas antrean tampil otomatis
 *   3. perawatan (opsional)    -> pilihan jenis perawatan baru muncul setelah dicentang
 *   4. keluhan lain
 * Setelah tombol "Daftarkan" ditekan, owner langsung mendapat nomor antrean.
 */
public class HalamanDaftarPemeriksaan extends JPanel {
    private final Main frame;
    private final Owner owner;
    private final JLabel lblJam = new JLabel(" ", SwingConstants.RIGHT);
    private final PerawatanDAO perawatanDAO = new PerawatanDAO();

    // ----- 1. pilih hewan -----
    private final JRadioButton rbLama = Tema.radio("Hewan terdaftar");
    private final JRadioButton rbBaru = Tema.radio("Hewan baru");
    private final CardLayout kartuPilih = new CardLayout();
    private final JPanel panelPilih = Tema.panelPolos(kartuPilih);
    private final JComboBox<Hewan> cbHewan = new JComboBox<>();
    private final JLabel lblDetailHewan = Tema.keterangan(" ");
    private final JTextField txtNamaBaru = new JTextField(18);
    private final JComboBox<String> cbJenis =
            new JComboBox<>(new String[]{"Anjing", "Kucing", "Hewan eksotis"});
    private final JTextField txtInfoKhusus = new JTextField(18);
    private final JTextField txtBerat = new JTextField(8);

    // ----- 2. kondisi -----
    private final JCheckBox[] cbGejala = new JCheckBox[Gejala.values().length];
    private final JLabel lblPrioritas = new JLabel("BIASA");

    // ----- 3. perawatan -----
    private final JCheckBox chkPerawatan = Tema.cek("Perlu perawatan");
    private final JPanel panelPerawatan = Tema.panelPolos(new GridLayout(0, 2, 12, 2));
    private final List<JCheckBox> cbPerawatan = new ArrayList<>();
    private List<Perawatan> daftarPerawatan = new ArrayList<>();

    // ----- 4. keluhan lain -----
    private final JTextArea txtKeluhanLain = new JTextArea(4, 30);

    private final Tema.PanelGulir isi = new Tema.PanelGulir();
    private boolean sedangMuat = false;          // true saat combo diisi ulang (supaya listener diam)

    public HalamanDaftarPemeriksaan(Main frame, Owner owner) {
        this.frame = frame;
        this.owner = owner;

        isi.add(buatKartuHewan());
        isi.add(Box.createVerticalStrut(12));
        isi.add(buatKartuKondisi());
        isi.add(Box.createVerticalStrut(12));
        isi.add(buatKartuPerawatan());
        isi.add(Box.createVerticalStrut(12));
        isi.add(buatKartuKeluhan());
        isi.add(Box.createVerticalStrut(14));

        JButton btnDaftar = Tema.tombol("Daftarkan Pemeriksaan");
        btnDaftar.addActionListener(e -> isiKeluhan());
        JPanel panelTombol = Tema.panelPolos(new FlowLayout(FlowLayout.LEFT, 0, 0));
        panelTombol.add(btnDaftar);
        panelTombol.setAlignmentX(Component.LEFT_ALIGNMENT);
        panelTombol.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        isi.add(panelTombol);

        setLayout(new BorderLayout());
        lblJam.setBorder(BorderFactory.createEmptyBorder(10, 24, 0, 24));
        add(lblJam, BorderLayout.NORTH);
        add(Tema.halaman("Daftar Pemeriksaan",
                "Isi data hewan dan keluhannya. Nomor antrean langsung didapat setelah mendaftar.",
                Tema.gulir(isi)), BorderLayout.CENTER);

        muatData();
        Tema.saatDitampilkan(this, this::muatData);
    }

    // ================================================================ jam

    /** Saat halaman dipasang, jalankan thread jam. Thread berhenti sendiri setelah logout. */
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

    // ================================================================ membangun tampilan

    private JPanel buatKartuHewan() {
        JPanel kartu = Tema.kartu("1. Pilih hewan");

        // pilihan: hewan lama / hewan baru
        ButtonGroup grup = new ButtonGroup();
        grup.add(rbLama);
        grup.add(rbBaru);
        rbLama.setSelected(true);
        JPanel pilihan = Tema.panelPolos(new FlowLayout(FlowLayout.LEFT, 12, 0));
        pilihan.add(rbLama);
        pilihan.add(rbBaru);

        // kartu "lama": combo hewan + keterangan
        JPanel lama = Tema.panelPolos(new BorderLayout(0, 6));
        lblDetailHewan.setVerticalAlignment(SwingConstants.TOP);
        lama.add(cbHewan, BorderLayout.NORTH);
        lama.add(lblDetailHewan, BorderLayout.CENTER);

        // kartu "baru": form hewan baru
        JPanel baru = Tema.panelPolos(new GridBagLayout());
        Tema.barisForm(baru, 0, "Nama hewan", txtNamaBaru);
        Tema.barisForm(baru, 1, "Jenis", cbJenis);
        Tema.barisForm(baru, 2, "Ras / habitat", txtInfoKhusus);
        // label ras berubah mengikuti jenis (baris 2 memakai label sendiri)
        JButton btnSimpan = Tema.tombolSekunder("Simpan Hewan Baru");
        btnSimpan.addActionListener(e -> tambahHewan());
        JPanel barisSimpan = Tema.panelPolos(new FlowLayout(FlowLayout.LEFT, 0, 4));
        barisSimpan.add(btnSimpan);
        barisSimpan.add(Box.createHorizontalStrut(10));
        barisSimpan.add(Tema.keterangan("Isi juga berat badan di bawah, lalu simpan."));
        GridBagConstraints g = new GridBagConstraints();
        g.gridy = 3;
        g.gridx = 1;
        g.anchor = GridBagConstraints.WEST;
        baru.add(barisSimpan, g);

        panelPilih.add(lama, "lama");
        panelPilih.add(baru, "baru");

        // berat badan dipakai untuk hewan lama maupun baru
        JPanel barisBerat = Tema.panelPolos(new FlowLayout(FlowLayout.LEFT, 8, 0));
        barisBerat.add(new JLabel("Berat badan saat ini (kg)"));
        barisBerat.add(txtBerat);

        JPanel tengah = Tema.panelPolos(new BorderLayout(0, 10));
        tengah.add(pilihan, BorderLayout.NORTH);
        tengah.add(panelPilih, BorderLayout.CENTER);
        tengah.add(barisBerat, BorderLayout.SOUTH);
        kartu.add(tengah, BorderLayout.CENTER);

        // ----- aksi -----
        rbLama.addActionListener(e -> {
            kartuPilih.show(panelPilih, "lama");
            pilihHewan();
        });
        rbBaru.addActionListener(e -> {
            kartuPilih.show(panelPilih, "baru");
            txtBerat.setText("");
        });
        cbHewan.addActionListener(e -> {
            if (!sedangMuat) pilihHewan();
        });
        cbJenis.addActionListener(e -> {
            // tampilan label ras: cukup beri petunjuk lewat tooltip
            int i = cbJenis.getSelectedIndex();
            txtInfoKhusus.setToolTipText(i == 2 ? "Jenis habitat, misalnya terarium" : "Ras hewan, boleh dikosongkan");
        });
        return kartu;
    }

    private JPanel buatKartuKondisi() {
        JPanel kartu = Tema.kartu("2. Kondisi hewan (centang yang sesuai)");
        JPanel grid = Tema.panelPolos(new GridLayout(0, 2, 12, 4));
        Gejala[] semua = Gejala.values();
        for (int i = 0; i < semua.length; i++) {
            cbGejala[i] = Tema.cek(semua[i].getLabel());
            cbGejala[i].addActionListener(e -> perbaruiPrioritas());   // hitung ulang tiap dicentang
            grid.add(cbGejala[i]);
        }

        JPanel barisPrioritas = Tema.panelPolos(new FlowLayout(FlowLayout.LEFT, 6, 0));
        barisPrioritas.add(new JLabel("Prioritas antrean:"));
        lblPrioritas.setFont(lblPrioritas.getFont().deriveFont(Font.BOLD));
        barisPrioritas.add(lblPrioritas);
        barisPrioritas.add(Tema.keterangan("  (ditentukan dari kondisi yang paling gawat)"));

        JPanel tengah = Tema.panelPolos(new BorderLayout(0, 8));
        tengah.add(grid, BorderLayout.CENTER);
        tengah.add(barisPrioritas, BorderLayout.SOUTH);
        kartu.add(tengah, BorderLayout.CENTER);
        perbaruiPrioritas();
        return kartu;
    }

    private JPanel buatKartuPerawatan() {
        JPanel kartu = Tema.kartu("3. Perawatan (opsional)");
        panelPerawatan.setBorder(BorderFactory.createEmptyBorder(4, 26, 0, 0));
        panelPerawatan.setVisible(false);                  // disembunyikan sampai dicentang

        JPanel tengah = Tema.panelPolos(new BorderLayout());
        tengah.add(chkPerawatan, BorderLayout.NORTH);
        tengah.add(panelPerawatan, BorderLayout.CENTER);
        kartu.add(tengah, BorderLayout.CENTER);

        chkPerawatan.addActionListener(e -> {
            boolean aktif = chkPerawatan.isSelected();
            if (!aktif) {
                for (JCheckBox c : cbPerawatan) c.setSelected(false);   // batal centang = kosongkan pilihan
            }
            panelPerawatan.setVisible(aktif);
            isi.revalidate();
            isi.repaint();
        });
        return kartu;
    }

    private JPanel buatKartuKeluhan() {
        JPanel kartu = Tema.kartu("4. Keluhan lain (boleh dikosongkan)");
        txtKeluhanLain.setLineWrap(true);
        txtKeluhanLain.setWrapStyleWord(true);
        txtKeluhanLain.setBorder(BorderFactory.createEmptyBorder(4, 6, 4, 6));
        JScrollPane sp = new JScrollPane(txtKeluhanLain);
        sp.setBorder(BorderFactory.createLineBorder(Tema.GARIS));
        kartu.add(sp, BorderLayout.CENTER);
        return kartu;
    }

    // ================================================================ data

    /** Mengisi ulang daftar hewan dan daftar perawatan dari database. */
    public void muatData() {
        try {
            owner.muatDaftarHewan();
            Hewan terpilih = (Hewan) cbHewan.getSelectedItem();

            sedangMuat = true;
            cbHewan.removeAllItems();
            for (Hewan h : owner.getDaftarHewan()) {
                cbHewan.addItem(h);
                if (terpilih != null && h.getIdHewan() == terpilih.getIdHewan()) cbHewan.setSelectedItem(h);
            }
            sedangMuat = false;

            if (cbHewan.getItemCount() == 0) {
                // owner belum punya hewan: langsung arahkan ke form hewan baru
                rbBaru.setSelected(true);
                kartuPilih.show(panelPilih, "baru");
            }
            if (rbLama.isSelected()) pilihHewan();

            // jangan menimpa pilihan perawatan yang sedang dicentang
            if (!chkPerawatan.isSelected()) {
                daftarPerawatan = perawatanDAO.ambilSemua();
                panelPerawatan.removeAll();
                cbPerawatan.clear();
                for (Perawatan p : daftarPerawatan) {
                    JCheckBox c = Tema.cek(p.getNamaPerawatan() + "  (" + Tema.rupiah(p.getHarga()) + ")");
                    cbPerawatan.add(c);
                    panelPerawatan.add(c);
                }
                if (daftarPerawatan.isEmpty()) panelPerawatan.add(Tema.keterangan("Belum ada jenis perawatan."));
            }
        } catch (SQLException e) {
            sedangMuat = false;
            Tema.kesalahan(this, "Gagal memuat data.", e);
        }
    }

    // ================================================================ aksi

    /** Dipanggil saat owner memilih hewan di combo: tampilkan detail dan isi berat badannya. */
    private void pilihHewan() {
        Hewan h = (Hewan) cbHewan.getSelectedItem();
        if (h == null) {
            lblDetailHewan.setText("Belum ada hewan. Pilih \"Hewan baru\" untuk menambah.");
            txtBerat.setText("");
            return;
        }
        lblDetailHewan.setText(h.getDetail());
        txtBerat.setText(String.valueOf(h.getBeratBadan()));
    }

    /** Menyimpan hewan baru ke database, lalu langsung dipilih di daftar. */
    private void tambahHewan() {
        String nama = txtNamaBaru.getText().trim();
        if (nama.isEmpty()) {
            Tema.peringatan(this, "Nama hewan harus diisi.");
            return;
        }
        Double berat = bacaBerat();
        if (berat == null) return;

        String[] kodeJenis = {"CANINE", "FELINE", "EXOTIC"};
        String info = txtInfoKhusus.getText().trim();
        Hewan baru = HewanDAO.buatHewan(kodeJenis[cbJenis.getSelectedIndex()], 0,
                owner.getIdUser(), nama, berat, info);
        try {
            owner.tambahHewan(baru);
            txtNamaBaru.setText("");
            txtInfoKhusus.setText("");
            muatData();
            for (int i = 0; i < cbHewan.getItemCount(); i++) {      // pilih hewan yang baru dibuat
                if (cbHewan.getItemAt(i).getIdHewan() == baru.getIdHewan()) cbHewan.setSelectedIndex(i);
            }
            rbLama.setSelected(true);
            kartuPilih.show(panelPilih, "lama");
            pilihHewan();
            Tema.info(this, "Hewan \"" + nama + "\" berhasil ditambahkan.");
        } catch (SQLException e) {
            Tema.kesalahan(this, "Gagal menyimpan hewan.", e);
        }
    }

    /** Menghitung prioritas dari gejala yang dicentang lalu menampilkannya dengan warna. */
    private void perbaruiPrioritas() {
        Pemeriksaan sementara = new Pemeriksaan();     // objek sementara, hanya untuk menghitung
        sementara.setGejala(gejalaTerpilih());
        PrioritasAntrean p = sementara.tentukanPrioritas();

        lblPrioritas.setText(p.name());
        if (p == PrioritasAntrean.DARURAT) lblPrioritas.setForeground(Tema.MERAH);
        else if (p == PrioritasAntrean.SEDANG) lblPrioritas.setForeground(Tema.ORANYE);
        else lblPrioritas.setForeground(Tema.HIJAU);
    }

    private List<Gejala> gejalaTerpilih() {
        List<Gejala> hasil = new ArrayList<>();
        Gejala[] semua = Gejala.values();
        for (int i = 0; i < cbGejala.length; i++) {
            if (cbGejala[i].isSelected()) hasil.add(semua[i]);
        }
        return hasil;
    }

    /** Membaca kolom berat badan. Mengembalikan null (dan menampilkan pesan) kalau tidak valid. */
    private Double bacaBerat() {
        try {
            double berat = Double.parseDouble(txtBerat.getText().trim().replace(',', '.'));
            if (berat <= 0 || berat > 500) throw new NumberFormatException();
            return berat;
        } catch (NumberFormatException e) {
            Tema.peringatan(this, "Berat badan harus berupa angka antara 0 dan 500 kg.");
            return null;
        }
    }

    /**
     * Dipanggil tombol "Daftarkan Pemeriksaan": memeriksa semua isian keluhan,
     * lalu meminta Owner mendaftarkannya.
     */
    private void isiKeluhan() {
        // cek paling awal: tagihan lama harus lunas dulu
        try {
            if (owner.punyaTagihanBelumLunas()) {
                if (Tema.konfirmasi(this, "Kamu masih punya tagihan yang belum dilunasi, "
                        + "jadi belum bisa mendaftarkan pemeriksaan baru.\n\n"
                        + "Buka menu Pembayaran sekarang?")) {
                    frame.bukaHalaman("pembayaran");
                }
                return;
            }
        } catch (SQLException e) {
            Tema.kesalahan(this, "Gagal memeriksa tagihan.", e);
            return;
        }

        if (rbBaru.isSelected()) {
            Tema.peringatan(this, "Simpan dulu hewan barunya (tombol \"Simpan Hewan Baru\").");
            return;
        }
        Hewan hewan = (Hewan) cbHewan.getSelectedItem();
        if (hewan == null) {
            Tema.peringatan(this, "Pilih hewan terlebih dahulu.");
            return;
        }
        try {
            if (owner.hewanSedangAktif(hewan)) {
                Tema.peringatan(this, hewan.getNama() + " masih dalam antrean atau sedang diperiksa,\n"
                        + "jadi belum bisa didaftarkan lagi.");
                return;
            }
        } catch (SQLException e) {
            Tema.kesalahan(this, "Gagal memeriksa status hewan.", e);
            return;
        }
        Double berat = bacaBerat();
        if (berat == null) return;

        // perawatan hanya dihitung kalau kotak "Perlu perawatan" dicentang
        List<Perawatan> perawatan = new ArrayList<>();
        if (chkPerawatan.isSelected()) {
            for (int i = 0; i < cbPerawatan.size(); i++) {
                if (cbPerawatan.get(i).isSelected()) perawatan.add(daftarPerawatan.get(i));
            }
            if (perawatan.isEmpty()) {
                Tema.peringatan(this, "Pilih minimal satu jenis perawatan, atau hilangkan centang \"Perlu perawatan\".");
                return;
            }
        }

        List<Gejala> gejala = gejalaTerpilih();
        String keluhan = txtKeluhanLain.getText().trim();
        if (gejala.isEmpty() && perawatan.isEmpty() && keluhan.isEmpty()) {
            Tema.peringatan(this, "Isi minimal satu: kondisi, perawatan, atau keluhan lain.");
            return;
        }

        try {
            Pemeriksaan p = owner.daftarPemeriksaan(hewan, gejala, perawatan, berat, keluhan);
            Tema.info(this, "Pemeriksaan berhasil didaftarkan.\n\n"
                    + "Nomor antrean : " + p.getNomorAntrean() + "\n"
                    + "Hewan         : " + hewan.getNama() + "\n"
                    + "Prioritas     : " + p.getPrioritas() + "\n\n"
                    + "Silakan menunggu sampai dipanggil dokter.");
            bersihkanForm();
        } catch (IllegalStateException e) {
            Tema.peringatan(this, e.getMessage());           // pengaman kalau aturan di model menolak
        } catch (SQLException e) {
            Tema.kesalahan(this, "Pendaftaran gagal.", e);
        }
    }

    private void bersihkanForm() {
        for (JCheckBox c : cbGejala) c.setSelected(false);
        for (JCheckBox c : cbPerawatan) c.setSelected(false);
        chkPerawatan.setSelected(false);
        panelPerawatan.setVisible(false);
        txtKeluhanLain.setText("");
        perbaruiPrioritas();
        muatData();
        isi.revalidate();
        isi.repaint();
    }
}