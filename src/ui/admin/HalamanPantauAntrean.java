package ui.admin;

import java.awt.*;
import java.sql.SQLException;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import model.Admin;
import model.Pemeriksaan;
import model.StatusKunjungan;
import ui.Main;
import ui.Tema;

/** Admin memantau semua pemeriksaan hari ini (termasuk yang sudah selesai). Hanya untuk dilihat. */
public class HalamanPantauAntrean extends JPanel {
    private final Main frame;
    private final Admin admin;

    private final DefaultTableModel modelAntrean = new DefaultTableModel(
            new String[]{"No. Urutan", "Prioritas", "Status", "Hewan", "Jenis", "Pemilik", "Tanggal Daftar"}, 0) {
        @Override
        public boolean isCellEditable(int r, int c) {
            return false;
        }
    };
    private final JTable tabelAntrean = new JTable(modelAntrean);
    private final JLabel lblRingkasan = new JLabel(" ");

    public HalamanPantauAntrean(Main frame, Admin admin) {
        this.frame = frame;
        this.admin = admin;

        JPanel kartu = Tema.kartu("Pemeriksaan hari ini");
        kartu.add(Tema.gulirTabel(tabelAntrean), BorderLayout.CENTER);
        Tema.warnaiPrioritas(tabelAntrean, 1);
        // lebar kolom: No. Urutan, Prioritas, Status, Hewan, Jenis, Pemilik, Tanggal Daftar
        int[] lebar = {60, 85, 125, 70, 70, 115, 145};
        for (int i = 0; i < lebar.length; i++) {
            tabelAntrean.getColumnModel().getColumn(i).setPreferredWidth(lebar[i]);
        }
        tabelAntrean.getColumnModel().getColumn(0).setMaxWidth(45);    // kolom "No. Urutan" tetap kecil

        lblRingkasan.setFont(lblRingkasan.getFont().deriveFont(Font.BOLD));
        JButton btnMuat = Tema.tombolSekunder("Muat Ulang");
        btnMuat.addActionListener(e -> pantauAntrean());
        JPanel bawah = Tema.panelPolos(new BorderLayout());
        bawah.add(lblRingkasan, BorderLayout.WEST);
        bawah.add(btnMuat, BorderLayout.EAST);

        JPanel isi = Tema.panelPolos(new BorderLayout(0, 12));
        isi.add(kartu, BorderLayout.CENTER);
        isi.add(bawah, BorderLayout.SOUTH);

        setLayout(new BorderLayout());
        add(Tema.halaman("Pantau Antrean", "Gambaran seluruh pasien hari ini.", isi), BorderLayout.CENTER);

        pantauAntrean();
        Tema.saatDitampilkan(this, this::pantauAntrean);
    }

    /** Memuat data antrean hari ini dan menghitung ringkasannya. */
    public void pantauAntrean() {
        try {
            List<Pemeriksaan> daftar = admin.pantauAntrean();
            modelAntrean.setRowCount(0);
            int menunggu = 0, diperiksa = 0, selesai = 0;
            for (Pemeriksaan p : daftar) {
                String status;
                if (p.getStatus() == StatusKunjungan.MENUNGGU) { status = "Menunggu"; menunggu++; }
                else if (p.getStatus() == StatusKunjungan.DIPERIKSA) { status = "Sedang diperiksa"; diperiksa++; }
                else { status = "Selesai"; selesai++; }
                modelAntrean.addRow(new Object[]{p.getNomorAntrean(), p.getPrioritas().name(), status,
                        p.getHewan().getNama(), p.getHewan().getNamaJenis(), p.getNamaOwner(),
                        new java.text.SimpleDateFormat("dd-MM-yyyy HH:mm:ss").format(p.getTanggal())});
            }
            lblRingkasan.setText("Menunggu: " + menunggu + "     Sedang diperiksa: " + diperiksa
                    + "     Selesai: " + selesai);
        } catch (SQLException e) {
            Tema.kesalahan(this, "Gagal memuat antrean.", e);
        }
    }
}