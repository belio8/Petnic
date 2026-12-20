package main;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import dao.HewanDAO;
import dao.RiwayatDAO;
import program.Hewan;
import program.Owner;
import program.ResepObat;
import program.RiwayatPemeriksaan;

import java.awt.*;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

/** Tab Riwayat Pemeriksaan milik Owner: daftar pemeriksaan per hewan beserta hasil dokter. */
public class PanelRiwayat extends JPanel {
    private static final String SEMUA = "Semua hewan";

    private Owner owner;
    private final RiwayatDAO riwayatDAO = new RiwayatDAO();
    private final HewanDAO hewanDAO = new HewanDAO();
    private final SimpleDateFormat tgl = new SimpleDateFormat("dd-MM-yyyy");
    private List<RiwayatPemeriksaan> daftar = new ArrayList<>();
    private boolean memuatFilter = false;

    private final JComboBox<Object> cbHewan = new JComboBox<>();
    private final JButton btnMuat = new JButton("Muat Ulang");
    private final JLabel lblRingkasan = new JLabel(" ");

    private final DefaultTableModel modelRiwayat = new DefaultTableModel(
            new Object[]{"Tanggal", "Hewan", "No. Antrean", "Status", "Diagnosis", "Dokter"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable tblRiwayat = new JTable(modelRiwayat);
    private final JTextArea txtDetail = new JTextArea();

    public PanelRiwayat() {
        setLayout(new BorderLayout(0, 8));
        setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));

        // atas: filter hewan + ringkasan
        JPanel filter = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filter.add(new JLabel("Hewan:"));
        filter.add(cbHewan);
        filter.add(btnMuat);
        lblRingkasan.setFont(lblRingkasan.getFont().deriveFont(Font.BOLD, 13f));
        JPanel atas = new JPanel(new BorderLayout());
        atas.add(filter, BorderLayout.WEST);
        atas.add(lblRingkasan, BorderLayout.EAST);
        add(atas, BorderLayout.NORTH);

        // tengah: tabel + detail
        tblRiwayat.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblRiwayat.setRowHeight(24);
        JScrollPane spTabel = new JScrollPane(tblRiwayat);
        spTabel.setBorder(BorderFactory.createTitledBorder("Riwayat pemeriksaan (terbaru di atas)"));

        txtDetail.setEditable(false);
        txtDetail.setLineWrap(true);
        txtDetail.setWrapStyleWord(true);
        txtDetail.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        txtDetail.setMargin(new Insets(6, 8, 6, 8));
        JScrollPane spDetail = new JScrollPane(txtDetail);
        spDetail.setBorder(BorderFactory.createTitledBorder("Detail"));

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, spTabel, spDetail);
        split.setResizeWeight(0.4);
        split.setBorder(null);
        add(split, BorderLayout.CENTER);

        tblRiwayat.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) tampilkanDetail(terpilih());
        });
        cbHewan.addActionListener(e -> { if (!memuatFilter) muatData(); });
        btnMuat.addActionListener(e -> muat());
    }

    /** Dipanggil HalamanOwner setelah login. */
    void setOwner(Owner o) {
        this.owner = o;
        muat();
    }

    /** Memuat ulang daftar hewan (untuk filter) dan riwayatnya. */
    void muat() {
        if (owner == null) return;
        int idTerpilih = 0;
        if (cbHewan.getSelectedItem() instanceof Hewan) idTerpilih = ((Hewan) cbHewan.getSelectedItem()).getIdHewan();

        memuatFilter = true;
        try {
            cbHewan.removeAllItems();
            cbHewan.addItem(SEMUA);
            for (Hewan h : hewanDAO.cariByOwner(owner.getIdUser())) {
                cbHewan.addItem(h);
                if (h.getIdHewan() == idTerpilih) cbHewan.setSelectedItem(h);
            }
        } catch (SQLException e) {
            FormUtil.kesalahan(this, "Gagal memuat daftar hewan.", e);
        } finally {
            memuatFilter = false;
        }
        muatData();
    }

    private void muatData() {
        if (owner == null) return;
        int idHewan = cbHewan.getSelectedItem() instanceof Hewan
                ? ((Hewan) cbHewan.getSelectedItem()).getIdHewan() : 0;
        modelRiwayat.setRowCount(0);
        try {
            daftar = riwayatDAO.cariByOwner(owner.getIdUser(), idHewan);
        } catch (SQLException e) {
            daftar = new ArrayList<>();
            FormUtil.kesalahan(this, "Gagal memuat riwayat pemeriksaan.", e);
        }

        for (RiwayatPemeriksaan r : daftar) {
            modelRiwayat.addRow(new Object[]{
                    tgl.format(r.tanggal),
                    r.namaHewan,
                    r.nomorAntrean > 0 ? r.nomorAntrean : "-",
                    r.status,
                    kosong(r.diagnosis),
                    kosong(r.namaDokter)});
        }
        lblRingkasan.setText(daftar.isEmpty() ? "Belum ada riwayat pemeriksaan." : daftar.size() + " pemeriksaan");

        if (!daftar.isEmpty()) tblRiwayat.setRowSelectionInterval(0, 0);
        else tampilkanDetail(null);
    }

    private RiwayatPemeriksaan terpilih() {
        int row = tblRiwayat.getSelectedRow();
        return (row >= 0 && row < daftar.size()) ? daftar.get(row) : null;
    }

    private void tampilkanDetail(RiwayatPemeriksaan r) {
        if (r == null) {
            txtDetail.setText("Pilih salah satu pemeriksaan di atas untuk melihat detailnya.");
            return;
        }
        if (!r.lengkap) {
            try {
                riwayatDAO.lengkapi(r);
            } catch (SQLException e) {
                FormUtil.kesalahan(this, "Gagal memuat detail pemeriksaan.", e);
                return;
            }
        }

        StringBuilder sb = new StringBuilder();
        sb.append("Tanggal      : ").append(tgl.format(r.tanggal)).append('\n');
        sb.append("Hewan        : ").append(r.namaHewan).append(" (").append(r.getNamaJenis())
          .append("), berat saat datang ").append(r.beratBadan).append(" kg\n");
        sb.append("No. antrean  : ")
          .append(r.nomorAntrean > 0 ? r.nomorAntrean + (r.prioritas != null ? " (" + r.prioritas + ")" : "") : "-")
          .append('\n');
        sb.append("Status       : ").append(r.status).append("\n\n");

        sb.append("Gejala       : ").append(gabung(r.gejala)).append('\n');
        sb.append("Perawatan    : ").append(gabung(r.perawatan)).append('\n');
        sb.append("Keluhan lain : ").append(kosong(r.keluhanLain)).append("\n\n");

        sb.append("--- Hasil pemeriksaan dokter ---\n");
        if (!r.adaRekamMedis) {
            sb.append("Belum tersedia (status: ").append(r.status).append(").\n");
        } else {
            sb.append("Dokter       : ").append(kosong(r.namaDokter)).append('\n');
            sb.append("Hasil        : ").append(kosong(r.hasilPemeriksaan)).append('\n');
            sb.append("Diagnosis    : ").append(kosong(r.diagnosis)).append('\n');
            sb.append("Tindakan     : ").append(kosong(r.tindakan)).append('\n');
            sb.append("Resep obat   : ");
            if (r.resep.isEmpty()) {
                sb.append("-\n");
            } else {
                sb.append('\n');
                for (ResepObat ro : r.resep) {
                    sb.append("  - ").append(ro.getObat().getNamaObat()).append(" x ").append(ro.getJumlah()).append('\n');
                }
            }
        }
        txtDetail.setText(sb.toString());
        txtDetail.setCaretPosition(0);
    }

    private static String kosong(String s) {
        return (s == null || s.trim().isEmpty()) ? "-" : s;
    }

    private static String gabung(List<String> l) {
        return l.isEmpty() ? "-" : String.join(", ", l);
    }
}
