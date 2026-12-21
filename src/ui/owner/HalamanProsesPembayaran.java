package ui.owner;

import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import dao.PemeriksaanDAO;
import model.Owner;
import model.Pembayaran;
import model.Pemeriksaan;
import model.Perawatan;
import model.ResepObat;
import ui.Main;
import ui.Tema;

/**
 * Halaman Owner untuk membayar tagihan. Tagihan dibuat otomatis saat dokter menyelesaikan layanan.
 * Atas: daftar tagihan. Bawah: rincian tagihan yang dipilih + tombol bayar.
 */
public class HalamanProsesPembayaran extends JPanel {
    private final Main frame;
    private final Owner owner;
    private final PemeriksaanDAO pemeriksaanDAO = new PemeriksaanDAO();

    private List<Pembayaran> daftarTagihan = new ArrayList<>();

    private final DefaultTableModel modelTagihan = modelBaca("Tanggal", "Hewan", "Total", "Status", "Metode");
    private final JTable tabelTagihan = new JTable(modelTagihan);
    private final DefaultTableModel modelRincian = modelBaca("Keterangan", "Harga", "Jumlah", "Subtotal");
    private final JTable tabelRincian = new JTable(modelRincian);

    private final JLabel lblTotal = new JLabel("Total: -");
    private final JComboBox<String> cbMetode = new JComboBox<>(new String[]{"Tunai", "Transfer", "QRIS"});
    private final JButton btnBayar = Tema.tombol("Bayar Sekarang");

    public HalamanProsesPembayaran(Main frame, Owner owner) {
        this.frame = frame;
        this.owner = owner;

        // ----- daftar tagihan -----
        JPanel kartuTagihan = Tema.kartu("Daftar tagihan");
        JScrollPane spTagihan = Tema.gulirTabel(tabelTagihan);
        spTagihan.setPreferredSize(new Dimension(100, 170));
        kartuTagihan.add(spTagihan, BorderLayout.CENTER);
        tabelTagihan.getColumnModel().getColumn(0).setMinWidth(145);   // tanggal dan jam utuh

        // ----- rincian + bayar -----
        JPanel kartuRincian = Tema.kartu("Rincian tagihan");
        JScrollPane spRincian = Tema.gulirTabel(tabelRincian);
        spRincian.setPreferredSize(new Dimension(100, 150));
        lblTotal.setFont(lblTotal.getFont().deriveFont(Font.BOLD, 16f));
        btnBayar.addActionListener(e -> prosesPembayaran());
        btnBayar.setEnabled(false);

        JPanel bawah = Tema.panelPolos(new BorderLayout(10, 0));
        bawah.add(lblTotal, BorderLayout.WEST);
        JPanel kanan = Tema.panelPolos(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        kanan.add(new JLabel("Metode bayar"));
        kanan.add(cbMetode);
        kanan.add(btnBayar);
        bawah.add(kanan, BorderLayout.EAST);

        kartuRincian.add(spRincian, BorderLayout.CENTER);
        kartuRincian.add(bawah, BorderLayout.SOUTH);

        JPanel isi = Tema.panelPolos(new GridLayout(2, 1, 0, 12));
        isi.add(kartuTagihan);
        isi.add(kartuRincian);

        setLayout(new BorderLayout());
        add(Tema.halaman("Pembayaran", "Pilih tagihan untuk melihat rinciannya, lalu bayar.", isi),
                BorderLayout.CENTER);

        tabelTagihan.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) tampilkanRincian();
        });
        muatData();
        Tema.saatDitampilkan(this, this::muatData);
    }

    private static DefaultTableModel modelBaca(String... kolom) {
        return new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;                       // tabel hanya untuk dibaca
            }
        };
    }

    public void muatData() {
        try {
            daftarTagihan = owner.lihatTagihan();
            modelTagihan.setRowCount(0);
            for (Pembayaran b : daftarTagihan) {
                Pemeriksaan p = b.getPemeriksaan();
                modelTagihan.addRow(new Object[]{
                        new java.text.SimpleDateFormat("dd-MM-yyyy HH:mm:ss").format(p.getTanggal()),
                        p.getHewan().getNama(),
                        Tema.rupiah(b.getTotalBiaya()),
                        b.isStatusLunas() ? "LUNAS" : "BELUM LUNAS",
                        b.getMetodeBayar() == null ? "-" : b.getMetodeBayar()});
            }
            tampilkanRincian();
        } catch (SQLException e) {
            Tema.kesalahan(this, "Gagal memuat tagihan.", e);
        }
    }

    private Pembayaran tagihanTerpilih() {
        int baris = tabelTagihan.getSelectedRow();
        return baris < 0 ? null : daftarTagihan.get(baris);
    }

    /** Mengisi tabel rincian: biaya hewan, perawatan, dan obat dari tagihan yang dipilih. */
    private void tampilkanRincian() {
        modelRincian.setRowCount(0);
        Pembayaran b = tagihanTerpilih();
        if (b == null) {
            lblTotal.setText("Total: -");
            btnBayar.setEnabled(false);
            return;
        }
        try {
            Pemeriksaan p = b.getPemeriksaan();
            pemeriksaanDAO.lengkapi(p);          // ambil perawatan + resep obat dari database

            modelRincian.addRow(new Object[]{"Pemeriksaan " + p.getHewan().getNamaJenis(),
                    Tema.rupiah(p.getHewan().hitungBiayaHewan()), 1,
                    Tema.rupiah(p.getHewan().hitungBiayaHewan())});
            for (Perawatan pr : p.getPerawatan()) {
                modelRincian.addRow(new Object[]{"Perawatan: " + pr.getNamaPerawatan(),
                        Tema.rupiah(pr.getHarga()), 1, Tema.rupiah(pr.getHarga())});
            }
            if (p.getRekamMedis() != null) {
                for (ResepObat r : p.getRekamMedis().getResep()) {
                    modelRincian.addRow(new Object[]{"Obat: " + r.getObat().getNamaObat(),
                            Tema.rupiah(r.getObat().getHarga()), r.getJumlah(),
                            Tema.rupiah(r.hitungSubtotal())});
                }
            }
            lblTotal.setText("Total: " + Tema.rupiah(b.getTotalBiaya()));
            btnBayar.setEnabled(!b.isStatusLunas());
        } catch (SQLException e) {
            Tema.kesalahan(this, "Gagal memuat rincian.", e);
        }
    }

    /** Membayar tagihan yang dipilih. */
    private void prosesPembayaran() {
        Pembayaran dipilih = tagihanTerpilih();
        if (dipilih == null) return;

        String metode = (String) cbMetode.getSelectedItem();
        if (!Tema.konfirmasi(this, "Bayar " + Tema.rupiah(dipilih.getTotalBiaya())
                + " dengan " + metode + "?")) return;
        try {
            Pembayaran b = owner.prosesPembayaran(dipilih.getPemeriksaan());
            b.setMetodeBayar(metode);
            if (b.prosesBayar()) {
                Tema.info(this, "Pembayaran berhasil. Terima kasih!");
            } else {
                Tema.peringatan(this, "Tagihan ini sudah lunas.");
            }
            muatData();
        } catch (SQLException e) {
            Tema.kesalahan(this, "Pembayaran gagal.", e);
        }
    }
}