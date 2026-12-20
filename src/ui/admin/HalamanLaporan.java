package ui.admin;

import java.awt.*;
import java.sql.SQLException;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import dao.PembayaranDAO;
import model.Admin;
import model.Pembayaran;
import model.Pemeriksaan;
import ui.Main;
import ui.Tema;

/** Laporan pemasukan klinik: semua pembayaran yang sudah lunas dan jumlah totalnya. */
public class HalamanLaporan extends JPanel {
    private final Main frame;
    private final Admin admin;

    private final DefaultTableModel modelLaporan = new DefaultTableModel(
            new String[]{"Tanggal bayar", "Hewan", "Pemilik", "Metode", "Total"}, 0) {
        @Override
        public boolean isCellEditable(int r, int c) {
            return false;
        }
    };
    private final JTable tabelLaporan = new JTable(modelLaporan);
    private final JLabel lblTotal = new JLabel("Rp 0");

    public HalamanLaporan(Main frame, Admin admin) {
        this.frame = frame;
        this.admin = admin;

        // kartu angka besar di atas
        JPanel kartuTotal = Tema.kartu("Total pemasukan");
        lblTotal.setFont(lblTotal.getFont().deriveFont(Font.BOLD, 28f));
        lblTotal.setForeground(Tema.UTAMA_GELAP);
        kartuTotal.add(lblTotal, BorderLayout.CENTER);

        JPanel kartuTabel = Tema.kartu("Pembayaran lunas");
        kartuTabel.add(Tema.gulirTabel(tabelLaporan), BorderLayout.CENTER);

        JButton btnMuat = Tema.tombolSekunder("Muat Ulang");
        btnMuat.addActionListener(e -> lihatLaporan());
        JPanel bawah = Tema.panelPolos(new FlowLayout(FlowLayout.LEFT, 0, 0));
        bawah.add(btnMuat);

        JPanel isi = Tema.panelPolos(new BorderLayout(0, 12));
        isi.add(kartuTotal, BorderLayout.NORTH);
        isi.add(kartuTabel, BorderLayout.CENTER);
        isi.add(bawah, BorderLayout.SOUTH);

        setLayout(new BorderLayout());
        add(Tema.halaman("Laporan", "Pemasukan dari pembayaran yang sudah lunas.", isi), BorderLayout.CENTER);

        lihatLaporan();
        Tema.saatDitampilkan(this, this::lihatLaporan);
    }

    public void lihatLaporan() {
        try {
            modelLaporan.setRowCount(0);
            for (Pembayaran b : admin.lihatLaporan()) {
                Pemeriksaan p = b.getPemeriksaan();
                modelLaporan.addRow(new Object[]{Tema.tanggal(b.getTanggalBayar()), p.getHewan().getNama(),
                        p.getNamaOwner(), b.getMetodeBayar(), Tema.rupiah(b.getTotalBiaya())});
            }
            lblTotal.setText(Tema.rupiah(new PembayaranDAO().totalPemasukan()));
        } catch (SQLException e) {
            Tema.kesalahan(this, "Gagal memuat laporan.", e);
        }
    }
}
