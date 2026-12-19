package main;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import dao.PembayaranDAO;
import program.ItemTagihan;
import program.Owner;
import program.Pembayaran;

import java.awt.*;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Tab Pembayaran milik Owner: daftar tagihan, rincian biaya, dan tombol bayar. */
public class PanelPembayaran extends JPanel {
    private Owner owner;
    private final PembayaranDAO dao = new PembayaranDAO();
    private final NumberFormat rupiah = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID"));
    private final SimpleDateFormat tgl = new SimpleDateFormat("dd-MM-yyyy");
    private List<Pembayaran> daftar = new ArrayList<>();

    private final DefaultTableModel modelTagihan = new DefaultTableModel(
            new Object[]{"Tanggal", "Hewan", "Total Tagihan", "Status", "Metode", "Tanggal Bayar"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable tblTagihan = new JTable(modelTagihan);

    private final DefaultTableModel modelRincian = new DefaultTableModel(
            new Object[]{"Jenis", "Nama", "Harga", "Jumlah", "Subtotal"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable tblRincian = new JTable(modelRincian);

    private final JLabel lblRingkasan = new JLabel(" ");
    private final JLabel lblTotal = new JLabel("Total tagihan: -");
    private final JLabel lblCatatan = new JLabel(" ");
    private final JComboBox<String> cbMetode = new JComboBox<>(new String[]{"Tunai", "Transfer", "QRIS"});
    private final JButton btnBayar = new JButton("Bayar Sekarang");
    private final JButton btnMuat = new JButton("Muat Ulang");

    public PanelPembayaran() {
        setLayout(new BorderLayout(0, 8));
        setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));

        // atas: ringkasan
        lblRingkasan.setFont(lblRingkasan.getFont().deriveFont(Font.BOLD, 14f));
        JPanel atas = new JPanel(new BorderLayout());
        atas.add(lblRingkasan, BorderLayout.CENTER);
        atas.add(btnMuat, BorderLayout.EAST);
        add(atas, BorderLayout.NORTH);

        // tengah: tabel tagihan + rincian
        tblTagihan.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblTagihan.setRowHeight(24);
        JScrollPane spTagihan = new JScrollPane(tblTagihan);
        spTagihan.setBorder(BorderFactory.createTitledBorder("Tagihan"));

        tblRincian.setRowHeight(22);
        JScrollPane spRincian = new JScrollPane(tblRincian);

        JPanel bayar = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bayar.add(new JLabel("Metode pembayaran:"));
        bayar.add(cbMetode);
        bayar.add(btnBayar);

        lblTotal.setFont(lblTotal.getFont().deriveFont(Font.BOLD, 15f));
        JPanel total = new JPanel(new BorderLayout());
        total.add(lblTotal, BorderLayout.WEST);
        total.add(bayar, BorderLayout.EAST);
        total.add(lblCatatan, BorderLayout.SOUTH);

        JPanel detail = new JPanel(new BorderLayout(0, 6));
        detail.setBorder(BorderFactory.createTitledBorder("Rincian biaya"));
        detail.add(spRincian, BorderLayout.CENTER);
        detail.add(total, BorderLayout.SOUTH);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, spTagihan, detail);
        split.setResizeWeight(0.45);
        split.setBorder(null);
        add(split, BorderLayout.CENTER);

        tblTagihan.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) tampilkanDetail(terpilih());
        });
        btnMuat.addActionListener(e -> muat());
        btnBayar.addActionListener(e -> bayar());
        tampilkanDetail(null);
    }

    /** Dipanggil HalamanOwner setelah login. */
    void setOwner(Owner o) {
        this.owner = o;
        muat();
    }

    void muat() { muat(-1); }

    private void muat(int pilihIdPembayaran) {
        if (owner == null) return;
        modelTagihan.setRowCount(0);
        try {
            daftar = dao.cariByOwner(owner.getIdUser());
        } catch (SQLException e) {
            daftar = new ArrayList<>();
            FormUtil.kesalahan(this, "Gagal memuat tagihan.", e);
        }

        double belum = 0;
        int jumlahBelum = 0;
        int pilih = -1;
        for (int i = 0; i < daftar.size(); i++) {
            Pembayaran p = daftar.get(i);
            modelTagihan.addRow(new Object[]{
                    tgl.format(p.getTanggalPemeriksaan()),
                    p.getNamaHewan(),
                    rupiah.format(p.getTotalBiaya()),
                    p.getStatusText(),
                    p.getMetodeBayar() == null ? "-" : p.getMetodeBayar(),
                    p.getTanggalBayar() == null ? "-" : tgl.format(p.getTanggalBayar())});
            if (!p.isLunas()) { belum += p.getTotalBiaya(); jumlahBelum++; }
            if (p.getIdPembayaran() == pilihIdPembayaran) pilih = i;
        }

        if (daftar.isEmpty()) {
            lblRingkasan.setText("Belum ada tagihan. Tagihan muncul setelah dokter menyelesaikan layanan.");
        } else if (jumlahBelum == 0) {
            lblRingkasan.setText("Semua tagihan sudah lunas.");
        } else {
            lblRingkasan.setText(jumlahBelum + " tagihan belum dibayar, total " + rupiah.format(belum));
        }

        if (pilih >= 0) tblTagihan.setRowSelectionInterval(pilih, pilih);
        else if (!daftar.isEmpty()) tblTagihan.setRowSelectionInterval(0, 0); // yang belum lunas ada di atas
        else tampilkanDetail(null);
    }

    private Pembayaran terpilih() {
        int row = tblTagihan.getSelectedRow();
        return (row >= 0 && row < daftar.size()) ? daftar.get(row) : null;
    }

    private void tampilkanDetail(Pembayaran p) {
        modelRincian.setRowCount(0);
        if (p == null) {
            lblTotal.setText("Total tagihan: -");
            lblCatatan.setText(" ");
            btnBayar.setEnabled(false);
            cbMetode.setEnabled(false);
            return;
        }

        double jumlah = 0;
        try {
            for (ItemTagihan it : dao.ambilRincian(p.getIdPemeriksaan())) {
                modelRincian.addRow(new Object[]{it.getJenis(), it.getNama(),
                        rupiah.format(it.getHarga()), it.getJumlah(), rupiah.format(it.getSubtotal())});
                jumlah += it.getSubtotal();
            }
        } catch (SQLException e) {
            FormUtil.kesalahan(this, "Gagal memuat rincian biaya.", e);
        }

        lblTotal.setText("Total tagihan: " + rupiah.format(p.getTotalBiaya()));
        if (p.isLunas()) {
            lblCatatan.setText("Sudah lunas pada " + tgl.format(p.getTanggalBayar()) + " (" + p.getMetodeBayar() + ").");
        } else if (Math.abs(jumlah - p.getTotalBiaya()) > 0.005) {
            lblCatatan.setText("Catatan: harga katalog berubah sejak tagihan dibuat. "
                    + "Total yang berlaku adalah total tagihan di atas.");
        } else {
            lblCatatan.setText(" ");
        }
        boolean bisaBayar = !p.isLunas();
        btnBayar.setEnabled(bisaBayar);
        cbMetode.setEnabled(bisaBayar);
    }

    private void bayar() {
        Pembayaran p = terpilih();
        if (owner == null || p == null) {
            FormUtil.peringatan(this, "Pilih tagihan terlebih dahulu.");
            return;
        }
        if (p.isLunas()) {
            FormUtil.info(this, "Tagihan ini sudah lunas.");
            return;
        }
        String metode = String.valueOf(cbMetode.getSelectedItem());
        int ya = JOptionPane.showConfirmDialog(this,
                "Bayar tagihan " + rupiah.format(p.getTotalBiaya()) + " untuk " + p.getNamaHewan()
                        + "\ndengan metode " + metode + "?",
                "Konfirmasi pembayaran", JOptionPane.YES_NO_OPTION);
        if (ya != JOptionPane.YES_OPTION) return;

        try {
            if (dao.bayar(p.getIdPembayaran(), owner.getIdUser(), metode)) {
                FormUtil.info(this, "Pembayaran berhasil.\n\n"
                        + "Hewan   : " + p.getNamaHewan() + "\n"
                        + "Total   : " + rupiah.format(p.getTotalBiaya()) + "\n"
                        + "Metode  : " + metode + "\n"
                        + "Tanggal : " + tgl.format(new java.util.Date()));
            } else {
                FormUtil.peringatan(this, "Tagihan tidak dapat dibayar (mungkin sudah lunas). Data dimuat ulang.");
            }
            muat(p.getIdPembayaran());
        } catch (SQLException e) {
            FormUtil.kesalahan(this, "Pembayaran gagal diproses. Tidak ada data yang berubah.", e);
        }
    }
}
