package ui.owner;

import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import model.Hewan;
import model.Owner;
import model.RekamMedis;
import ui.Main;
import ui.Tema;

/** Halaman Owner untuk melihat riwayat rekam medis hewannya. */
public class HalamanRiwayatPemeriksaan extends JPanel {
    private final Main frame;
    private final Owner owner;

    private final JComboBox<Hewan> cbHewan = new JComboBox<>();
    private final DefaultTableModel modelRiwayat = new DefaultTableModel(
            new String[]{"Tanggal", "Dokter", "Diagnosis", "Tindakan", "Obat"}, 0) {
        @Override
        public boolean isCellEditable(int r, int c) {
            return false;
        }
    };
    private final JTable tabelRiwayat = new JTable(modelRiwayat);
    private final JTextArea txtDetail = new JTextArea(5, 30);
    private List<RekamMedis> daftarRiwayat = new ArrayList<>();
    private boolean sedangMuat = false;

    public HalamanRiwayatPemeriksaan(Main frame, Owner owner) {
        this.frame = frame;
        this.owner = owner;

        JPanel atas = Tema.panelPolos(new FlowLayout(FlowLayout.LEFT, 8, 0));
        atas.add(new JLabel("Pilih hewan"));
        cbHewan.setPreferredSize(new Dimension(240, 30));
        atas.add(cbHewan);

        JPanel kartuTabel = Tema.kartu("Riwayat pemeriksaan");
        kartuTabel.add(Tema.gulirTabel(tabelRiwayat), BorderLayout.CENTER);
        tabelRiwayat.getColumnModel().getColumn(0).setMinWidth(145);   // tanggal dan jam utuh

        txtDetail.setEditable(false);
        txtDetail.setLineWrap(true);
        txtDetail.setWrapStyleWord(true);
        txtDetail.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        JPanel kartuDetail = Tema.kartu("Detail (klik salah satu baris di atas)");
        JScrollPane sp = new JScrollPane(txtDetail);
        sp.setBorder(BorderFactory.createLineBorder(Tema.GARIS));
        kartuDetail.add(sp, BorderLayout.CENTER);

        JPanel isi = Tema.panelPolos(new BorderLayout(0, 12));
        isi.add(atas, BorderLayout.NORTH);
        JPanel tengah = Tema.panelPolos(new GridLayout(2, 1, 0, 12));
        tengah.add(kartuTabel);
        tengah.add(kartuDetail);
        isi.add(tengah, BorderLayout.CENTER);

        setLayout(new BorderLayout());
        add(Tema.halaman("Riwayat Pemeriksaan", "Catatan medis dari kunjungan yang sudah selesai.", isi),
                BorderLayout.CENTER);

        cbHewan.addActionListener(e -> {
            if (!sedangMuat) tampilkanRiwayat();
        });
        tabelRiwayat.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) return;
            int baris = tabelRiwayat.getSelectedRow();
            txtDetail.setText(baris < 0 ? "" : daftarRiwayat.get(baris).getDetail());
        });

        muatData();
        Tema.saatDitampilkan(this, this::muatData);
    }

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
            tampilkanRiwayat();
        } catch (SQLException e) {
            sedangMuat = false;
            Tema.kesalahan(this, "Gagal memuat data hewan.", e);
        }
    }

    private void tampilkanRiwayat() {
        modelRiwayat.setRowCount(0);
        txtDetail.setText("");
        daftarRiwayat = new ArrayList<>();
        Hewan h = (Hewan) cbHewan.getSelectedItem();
        if (h == null) return;
        try {
            daftarRiwayat = owner.lihatRiwayat(h);
            for (RekamMedis r : daftarRiwayat) {
                modelRiwayat.addRow(new Object[]{
                        new java.text.SimpleDateFormat("dd-MM-yyyy HH:mm:ss").format(r.getTanggal()),
                        r.getDokter().getNama(),
                        r.getDiagnosis(),
                        r.getTindakan(),
                        r.getDaftarObatSingkat()});
            }
        } catch (SQLException e) {
            Tema.kesalahan(this, "Gagal memuat riwayat.", e);
        }
    }
}