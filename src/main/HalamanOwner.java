package main;
import javax.swing.*;

import dao.HewanDAO;
import dao.PemeriksaanDAO;
import dao.PerawatanDAO;
import program.Canine;
import program.ExoticPet;
import program.Feline;
import program.Gejala;
import program.Hewan;
import program.Owner;
import program.Pemeriksaan;
import program.Perawatan;
import program.PrioritasAntrean;

import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.text.NumberFormat;
import java.util.Locale;

public class HalamanOwner extends JPanel {
    private final Main frame;
    private Owner owner;

    private final HewanDAO hewanDAO = new HewanDAO();
    private final PerawatanDAO perawatanDAO = new PerawatanDAO();
    private final PemeriksaanDAO pemeriksaanDAO = new PemeriksaanDAO();
    private final NumberFormat rupiah = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID"));

    private final JLabel lblSapaan = new JLabel(" ");

    // --- hewan ---
    private final JRadioButton rbLama = new JRadioButton("Hewan lama", true);
    private final JRadioButton rbBaru = new JRadioButton("Hewan baru");
    private final CardLayout cardHewan = new CardLayout();
    private final JPanel panelHewan = new JPanel(cardHewan);
    private final JComboBox<Hewan> cbHewan = new JComboBox<>();
    private final JLabel lblDetailHewan = new JLabel(" ");
    private final JTextField txtNamaHewan = new JTextField(20);
    private final JComboBox<String> cbJenis =
            new JComboBox<>(new String[]{"Anjing (Canine)", "Kucing (Feline)", "Hewan eksotis (ExoticPet)"});
    private final JLabel lblKhusus = new JLabel("Ras anjing");
    private final JTextField txtKhusus = new JTextField(20);
    private final JTextField txtBerat = new JTextField(8);
    private boolean memuatHewan = false;

    // --- gejala, perawatan, keluhan ---
    private final JCheckBox[] cbGejala = new JCheckBox[Gejala.values().length];
    private JCheckBox[] cbPerawatan = new JCheckBox[0];
    private List<Perawatan> daftarPerawatan = new ArrayList<>();
    private final JPanel panelPerawatan = new JPanel(new GridLayout(0, 2, 8, 4));
    private final JTextArea txtKeluhanLain = new JTextArea(4, 30);
    private final JCheckBox chkPerawatan = new JCheckBox("Perlu perawatan tambahan");
    private final JLabel lblPrioritas = new JLabel("BIASA");

    private final JButton btnDaftar = new JButton("Daftarkan Pemeriksaan");
    private final JButton btnKeluar = new JButton("Keluar");

    private final JTabbedPane tabs = new JTabbedPane();
    private final PanelPembayaran panelPembayaran = new PanelPembayaran();
    private final PanelRiwayat panelRiwayat = new PanelRiwayat();

    public HalamanOwner(Main frame) {
        this.frame = frame;
        setLayout(new BorderLayout());

        // header
        JPanel header = new JPanel(new BorderLayout());
        header.setBorder(FormUtil.garisBawah());
        lblSapaan.setFont(lblSapaan.getFont().deriveFont(Font.BOLD, 16f));
        header.add(lblSapaan, BorderLayout.CENTER);
        header.add(btnKeluar, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        // isi
        JPanel isi = new JPanel();
        isi.setLayout(new BoxLayout(isi, BoxLayout.Y_AXIS));
        isi.setBorder(BorderFactory.createEmptyBorder(0, 16, 8, 16));
        isi.add(buatPanelHewan());
        isi.add(buatPanelGejala());
        isi.add(buatPanelPerawatan());
        isi.add(buatPanelKeluhan());
        JScrollPane scroll = new JScrollPane(isi);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        // tombol bawah (hanya untuk tab Daftar Pemeriksaan)
        JPanel bawah = new JPanel();
        bawah.setBorder(BorderFactory.createEmptyBorder(6, 0, 12, 0));
        bawah.add(btnDaftar);

        JPanel tabDaftar = new JPanel(new BorderLayout());
        tabDaftar.add(scroll, BorderLayout.CENTER);
        tabDaftar.add(bawah, BorderLayout.SOUTH);

        // tab: Daftar Pemeriksaan | Pembayaran | Riwayat Pemeriksaan
        tabs.addTab("Daftar Pemeriksaan", tabDaftar);
        tabs.addTab("Pembayaran", panelPembayaran);
        tabs.addTab("Riwayat Pemeriksaan", panelRiwayat);
        tabs.addChangeListener(e -> {
            if (tabs.getSelectedComponent() == panelPembayaran) panelPembayaran.muat(); // selalu data terbaru
            if (tabs.getSelectedComponent() == panelRiwayat) panelRiwayat.setOwner(owner);
        });
        add(tabs, BorderLayout.CENTER);

        btnKeluar.addActionListener(e -> frame.keluar());
        btnDaftar.addActionListener(e -> daftarPemeriksaan());
    }

    // ---------------------------------------------------------------- UI
    private JPanel kotak(String judul) {
        JPanel p = new JPanel(new BorderLayout(0, 6));
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(judul),
                BorderFactory.createEmptyBorder(4, 8, 8, 8)));
        return p;
    }

    private JPanel buatPanelHewan() {
        JPanel p = kotak("1. Pilih hewan");

        ButtonGroup grup = new ButtonGroup();
        grup.add(rbLama);
        grup.add(rbBaru);
        JPanel radio = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT));
        radio.add(rbLama);
        radio.add(rbBaru);

        JPanel lama = new JPanel(new BorderLayout(0, 4));
        lama.add(cbHewan, BorderLayout.NORTH);
        lama.add(lblDetailHewan, BorderLayout.CENTER);

        JPanel baru = FormUtil.panelForm();
        FormUtil.baris(baru, 0, "Nama hewan", txtNamaHewan);
        FormUtil.baris(baru, 1, "Jenis", cbJenis);
        // baris khusus (label berubah sesuai jenis)
        JPanel khusus = new JPanel(new BorderLayout(10, 0));
        khusus.add(lblKhusus, BorderLayout.WEST);
        khusus.add(txtKhusus, BorderLayout.CENTER);
        FormUtil.baris(baru, 2, "Data khusus", khusus);

        panelHewan.add(lama, "lama");
        panelHewan.add(baru, "baru");

        JPanel berat = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT));
        berat.add(new JLabel("Berat badan saat ini (kg):"));
        berat.add(txtBerat);

        JPanel atas = new JPanel(new BorderLayout());
        atas.add(radio, BorderLayout.NORTH);
        atas.add(panelHewan, BorderLayout.CENTER);
        p.add(atas, BorderLayout.CENTER);
        p.add(berat, BorderLayout.SOUTH);

        rbLama.addActionListener(e -> cardHewan.show(panelHewan, "lama"));
        rbBaru.addActionListener(e -> cardHewan.show(panelHewan, "baru"));
        cbHewan.addActionListener(e -> hewanTerpilihBerubah());
        cbJenis.addActionListener(e -> {
            int i = cbJenis.getSelectedIndex();
            lblKhusus.setText(i == 0 ? "Ras anjing" : i == 1 ? "Ras kucing" : "Jenis habitat");
        });
        return p;
    }

    private JPanel buatPanelGejala() {
        JPanel p = kotak("2. Kondisi hewan (centang yang sesuai)");
        JPanel grid = new JPanel(new GridLayout(0, 2, 8, 4));
        Gejala[] semua = Gejala.values();
        for (int i = 0; i < semua.length; i++) {
            cbGejala[i] = new JCheckBox(semua[i].getLabel());
            cbGejala[i].addActionListener(e -> perbaruiPrioritas());
            grid.add(cbGejala[i]);
        }
        p.add(grid, BorderLayout.CENTER);

        JPanel info = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 2));
        info.add(new JLabel("Prioritas antrean:"));
        lblPrioritas.setFont(lblPrioritas.getFont().deriveFont(Font.BOLD));
        info.add(lblPrioritas);
        p.add(info, BorderLayout.SOUTH);
        return p;
    }

    /** Menghitung prioritas dari gejala yang dicentang, dengan aturan yang sama seperti saat disimpan. */
    private PrioritasAntrean hitungPrioritas() {
        Pemeriksaan sementara = new Pemeriksaan();
        sementara.setGejala(gejalaTerpilih());
        return sementara.tentukanPrioritas();
    }

    private void perbaruiPrioritas() {
        PrioritasAntrean pr = hitungPrioritas();
        lblPrioritas.setText(pr.name());
        switch (pr) {
            case DARURAT: lblPrioritas.setForeground(new Color(0xC62828)); break;
            case SEDANG:  lblPrioritas.setForeground(new Color(0xE65100)); break;
            default:      lblPrioritas.setForeground(new Color(0x2E7D32));
        }
    }

    private List<Gejala> gejalaTerpilih() {
        List<Gejala> hasil = new ArrayList<>();
        Gejala[] semua = Gejala.values();
        for (int i = 0; i < cbGejala.length; i++) {
            if (cbGejala[i].isSelected()) hasil.add(semua[i]);
        }
        return hasil;
    }

    private JPanel buatPanelPerawatan() {
        JPanel p = kotak("3. Perawatan (opsional)");
        p.add(chkPerawatan, BorderLayout.NORTH);
        panelPerawatan.setBorder(BorderFactory.createEmptyBorder(0, 24, 0, 0));
        panelPerawatan.setVisible(false);
        p.add(panelPerawatan, BorderLayout.CENTER);

        chkPerawatan.addActionListener(e -> {
            boolean aktif = chkPerawatan.isSelected();
            if (!aktif) for (JCheckBox c : cbPerawatan) c.setSelected(false);
            panelPerawatan.setVisible(aktif);
            isiHalaman().revalidate();
            isiHalaman().repaint();
        });
        return p;
    }

    private Container isiHalaman() {
        return panelPerawatan.getParent().getParent();
    }

    private JPanel buatPanelKeluhan() {
        JPanel p = kotak("4. Keluhan lain (tulis sendiri)");
        txtKeluhanLain.setLineWrap(true);
        txtKeluhanLain.setWrapStyleWord(true);
        p.add(new JScrollPane(txtKeluhanLain), BorderLayout.CENTER);
        return p;
    }

    // ---------------------------------------------------------------- data
    /** Dipanggil Main setelah login berhasil. */
    void setOwner(Owner o) {
        this.owner = o;
        lblSapaan.setText("Halo, " + o.getNama());
        tabs.setSelectedIndex(0);
        panelPembayaran.setOwner(o);
        panelRiwayat.setOwner(o);
        bersihkanForm();
        muatHewan();
        muatPerawatan();
    }

    private void muatHewan() {
        memuatHewan = true;
        try {
            List<Hewan> daftar = hewanDAO.cariByOwner(owner.getIdUser());
            cbHewan.removeAllItems();
            for (Hewan h : daftar) cbHewan.addItem(h);
            if (daftar.isEmpty()) {
                rbLama.setEnabled(false);
                rbBaru.setSelected(true);
                cardHewan.show(panelHewan, "baru");
                lblDetailHewan.setText(" ");
            } else {
                rbLama.setEnabled(true);
                rbLama.setSelected(true);
                cardHewan.show(panelHewan, "lama");
                cbHewan.setSelectedIndex(0);
            }
        } catch (SQLException e) {
            FormUtil.kesalahan(this, "Gagal memuat data hewan.", e);
        } finally {
            memuatHewan = false;
        }
        hewanTerpilihBerubah();
    }

    private void hewanTerpilihBerubah() {
        if (memuatHewan) return;
        Hewan h = (Hewan) cbHewan.getSelectedItem();
        if (h == null) {
            lblDetailHewan.setText(" ");
            return;
        }
        lblDetailHewan.setText(h.getDetail());
        txtBerat.setText(String.valueOf(h.getBeratBadan()));
    }

    private void muatPerawatan() {
        panelPerawatan.removeAll();
        try {
            daftarPerawatan = perawatanDAO.ambilSemua();
        } catch (SQLException e) {
            daftarPerawatan = new ArrayList<>();
            FormUtil.kesalahan(this, "Gagal memuat data perawatan.", e);
        }
        cbPerawatan = new JCheckBox[daftarPerawatan.size()];
        for (int i = 0; i < cbPerawatan.length; i++) {
            Perawatan pr = daftarPerawatan.get(i);
            cbPerawatan[i] = new JCheckBox(pr.getNamaPerawatan() + " (" + rupiah.format(pr.getHarga()) + ")");
            panelPerawatan.add(cbPerawatan[i]);
        }
        if (cbPerawatan.length == 0) panelPerawatan.add(new JLabel("Belum ada data perawatan."));
        panelPerawatan.revalidate();
        panelPerawatan.repaint();
    }

    private void bersihkanForm() {
        for (JCheckBox c : cbGejala) c.setSelected(false);
        for (JCheckBox c : cbPerawatan) c.setSelected(false);
        chkPerawatan.setSelected(false);
        panelPerawatan.setVisible(false);
        perbaruiPrioritas();
        txtKeluhanLain.setText("");
        txtNamaHewan.setText("");
        txtKhusus.setText("");
        cbJenis.setSelectedIndex(0);
        txtBerat.setText("");
    }

    // ---------------------------------------------------------------- aksi
    private void daftarPemeriksaan() {
        if (owner == null) return;

        // berat badan
        double berat;
        try {
            berat = Double.parseDouble(txtBerat.getText().trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            FormUtil.peringatan(this, "Berat badan harus berupa angka, contoh 4.5");
            txtBerat.requestFocus();
            return;
        }
        if (berat <= 0 || berat > 500) {
            FormUtil.peringatan(this, "Berat badan harus lebih dari 0 dan wajar (maksimal 500 kg).");
            txtBerat.requestFocus();
            return;
        }

        // hewan
        Hewan hewan;
        if (rbLama.isSelected()) {
            hewan = (Hewan) cbHewan.getSelectedItem();
            if (hewan == null) {
                FormUtil.peringatan(this, "Pilih hewan terlebih dahulu.");
                return;
            }
        } else {
            String nama = txtNamaHewan.getText().trim();
            if (nama.isEmpty()) {
                FormUtil.peringatan(this, "Nama hewan baru wajib diisi.");
                txtNamaHewan.requestFocus();
                return;
            }
            String khusus = txtKhusus.getText().trim();
            if (khusus.isEmpty()) khusus = null;
            int idOwner = owner.getIdUser();
            switch (cbJenis.getSelectedIndex()) {
                case 0:  hewan = new Canine(0, idOwner, nama, berat, khusus); break;
                case 1:  hewan = new Feline(0, idOwner, nama, berat, khusus); break;
                default: hewan = new ExoticPet(0, idOwner, nama, berat, khusus);
            }
        }

        // gejala, perawatan, keluhan lain
        List<Gejala> gejala = gejalaTerpilih();
        List<Perawatan> perawatan = new ArrayList<>();
        if (chkPerawatan.isSelected()) {
            for (int i = 0; i < cbPerawatan.length; i++) {
                if (cbPerawatan[i].isSelected()) perawatan.add(daftarPerawatan.get(i));
            }
            if (perawatan.isEmpty()) {
                FormUtil.peringatan(this, "Pilih minimal satu jenis perawatan, atau hilangkan centang perawatan.");
                return;
            }
        }
        String keluhanLain = txtKeluhanLain.getText().trim();
        if (keluhanLain.isEmpty()) keluhanLain = null;

        if (gejala.isEmpty() && perawatan.isEmpty() && keluhanLain == null) {
            FormUtil.peringatan(this, "Pilih minimal satu gejala atau perawatan, atau tulis keluhan lain.");
            return;
        }

        // simpan
        Pemeriksaan p = owner.daftarPemeriksaan(hewan, gejala, perawatan, berat, keluhanLain);
        try {
            pemeriksaanDAO.simpan(p);
            bersihkanForm();
            muatHewan();
            FormUtil.info(this, "Pemeriksaan berhasil didaftarkan.\n\n"
                    + "Nomor antrean : " + p.getNomorAntrean() + "\n"
                    + "Hewan         : " + hewan.getNama() + "\n"
                    + "Prioritas     : " + p.getPrioritas() + "\n\n"
                    + "Silakan menunggu sampai dipanggil dokter.");
        } catch (SQLException e) {
            FormUtil.kesalahan(this, "Pemeriksaan gagal disimpan. Tidak ada data yang tersimpan.", e);
        }
    }
}
