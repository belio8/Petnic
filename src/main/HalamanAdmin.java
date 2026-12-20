package main;

import dao.AdminDAO;
import dao.ObatDAO;
import dao.PerawatanDAO;
import dao.UserDAO;
import program.Admin;
import program.Obat;
import program.Owner;
import program.Perawatan;
import program.User;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class HalamanAdmin extends JPanel {
    private final Main frame;
    private Admin admin;
    private final JLabel lblInfoAdmin = new JLabel("Admin");
    private final NumberFormat rupiah = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));

    // --- Tab Obat ---
    private final DefaultTableModel modelObat = new DefaultTableModel(
            new Object[]{"ID", "Nama Obat", "Harga"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable tblObat = new JTable(modelObat);
    private final JTextField txtNamaObat = new JTextField(20);
    private final JTextField txtHargaObat = new JTextField(12);
    private Integer idObatTerpilih = null;

    // --- Tab Perawatan ---
    private final DefaultTableModel modelPerawatan = new DefaultTableModel(
            new Object[]{"ID", "Nama Perawatan", "Harga"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable tblPerawatan = new JTable(modelPerawatan);
    private final JTextField txtNamaPerawatan = new JTextField(20);
    private final JTextField txtHargaPerawatan = new JTextField(12);
    private Integer idPerawatanTerpilih = null;

    // --- Tab User ---
    private final DefaultTableModel modelUser = new DefaultTableModel(
            new Object[]{"ID", "Username", "Nama", "No. Telepon", "Role", "Alamat"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable tblUser = new JTable(modelUser);
    private final JTextField txtUsername = new JTextField(15);
    private final JPasswordField txtPassword = new JPasswordField(15);
    private final JTextField txtNamaUser = new JTextField(15);
    private final JTextField txtNoTelp = new JTextField(15);
    private final JComboBox<String> cmbRole = new JComboBox<>(new String[]{"OWNER", "DOKTER", "ADMIN"});
    private final JTextField txtAlamat = new JTextField(20);
    private Integer idUserTerpilih = null;

    // --- Tab Antrean & Pembayaran ---
    private final DefaultTableModel modelAntrean = new DefaultTableModel(
            new Object[]{"ID", "Tanggal", "No. Antrean", "Prioritas", "Status", "Hewan", "Owner", "Total Biaya", "Pembayaran"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable tblAntrean = new JTable(modelAntrean);

    // --- Tab Laporan ---
    private final JLabel lblTotalPemasukan = new JLabel("Total Pemasukan: Rp0");
    private final DefaultTableModel modelLaporan = new DefaultTableModel(
            new Object[]{"Tanggal Bayar", "Jumlah Transaksi", "Total Pemasukan"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable tblLaporan = new JTable(modelLaporan);

    public HalamanAdmin(Main frame) {
        this.frame = frame;
        setLayout(new BorderLayout());

        // Header
        JPanel header = new JPanel(new BorderLayout());
        lblInfoAdmin.setFont(lblInfoAdmin.getFont().deriveFont(Font.BOLD, 16f));
        header.setBorder(FormUtil.garisBawah());
        JButton btnLogout = new JButton("Keluar");
        btnLogout.addActionListener(e -> frame.keluar());
        header.add(lblInfoAdmin, BorderLayout.CENTER);
        header.add(btnLogout, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        // Tabs
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Kelola Obat", buatTabObat());
        tabs.addTab("Kelola Perawatan", buatTabPerawatan());
        tabs.addTab("Kelola User", buatTabUser());
        tabs.addTab("Antrean & Pembayaran", buatTabAntrean());
        tabs.addTab("Laporan", buatTabLaporan());
        JPanel isi = new JPanel(new BorderLayout());
        isi.setBorder(BorderFactory.createEmptyBorder(10, 12, 12, 12));
        isi.add(tabs, BorderLayout.CENTER);
        add(isi, BorderLayout.CENTER);
    }

    public void setAdmin(Admin admin) {
        this.admin = admin;
        lblInfoAdmin.setText("Dashboard Admin — " + admin.getNama());
        muatSemua();
    }

    private void muatSemua() {
        muatObat();
        muatPerawatan();
        muatUser();
        muatAntrean();
        muatLaporan();
    }

    // ==================== TAB OBAT ====================
    private JPanel buatTabObat() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        tblObat.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblObat.getSelectionModel().addListSelectionListener(e -> {
            int row = tblObat.getSelectedRow();
            if (row >= 0) {
                idObatTerpilih = (Integer) modelObat.getValueAt(row, 0);
                txtNamaObat.setText(String.valueOf(modelObat.getValueAt(row, 1)));
                txtHargaObat.setText(String.valueOf(modelObat.getValueAt(row, 2)));
            }
        });
        panel.add(new JScrollPane(tblObat), BorderLayout.CENTER);

        JPanel form = FormUtil.panelForm();
        FormUtil.baris(form, 0, "Nama Obat", txtNamaObat);
        FormUtil.baris(form, 1, "Harga (Rp)", txtHargaObat);

        JButton btnTambah = new JButton("Tambah");
        JButton btnUbah = new JButton("Ubah");
        JButton btnHapus = new JButton("Hapus");
        JButton btnReset = new JButton("Bersihkan");
        JButton btnRefresh = new JButton("Muat Ulang");

        btnTambah.addActionListener(e -> tambahObat());
        btnUbah.addActionListener(e -> ubahObat());
        btnHapus.addActionListener(e -> hapusObat());
        btnReset.addActionListener(e -> bersihkanObat());
        btnRefresh.addActionListener(e -> muatObat());

        JPanel aksi = new JPanel(new FlowLayout(FlowLayout.LEFT));
        aksi.add(btnTambah); aksi.add(btnUbah); aksi.add(btnHapus); aksi.add(btnReset); aksi.add(btnRefresh);

        JPanel bawah = new JPanel(new BorderLayout());
        bawah.add(form, BorderLayout.CENTER);
        bawah.add(aksi, BorderLayout.SOUTH);
        panel.add(bawah, BorderLayout.SOUTH);
        return panel;
    }

    private void muatObat() {
        modelObat.setRowCount(0);
        try {
            for (Obat o : new ObatDAO().ambilSemua()) {
                modelObat.addRow(new Object[]{o.getIdObat(), o.getNamaObat(), o.getHarga()});
            }
        } catch (SQLException e) {
            FormUtil.kesalahan(this, "Gagal memuat data obat.", e);
        }
    }

    private void bersihkanObat() {
        idObatTerpilih = null;
        txtNamaObat.setText("");
        txtHargaObat.setText("");
        tblObat.clearSelection();
    }

    private void tambahObat() {
        String nama = txtNamaObat.getText().trim();
        if (nama.isEmpty()) { FormUtil.peringatan(this, "Nama obat wajib diisi."); return; }
        double harga;
        try {
            harga = Double.parseDouble(txtHargaObat.getText().trim());
            if (harga < 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            FormUtil.peringatan(this, "Harga harus berupa angka >= 0.");
            return;
        }
        try {
            new ObatDAO().simpan(new Obat(0, nama, harga));
            FormUtil.info(this, "Obat berhasil ditambahkan.");
            bersihkanObat();
            muatObat();
        } catch (SQLException e) {
            FormUtil.kesalahan(this, "Gagal menambah obat.", e);
        }
    }

    private void ubahObat() {
        if (idObatTerpilih == null) { FormUtil.peringatan(this, "Pilih obat dari tabel terlebih dahulu."); return; }
        String nama = txtNamaObat.getText().trim();
        if (nama.isEmpty()) { FormUtil.peringatan(this, "Nama obat wajib diisi."); return; }
        double harga;
        try {
            harga = Double.parseDouble(txtHargaObat.getText().trim());
            if (harga < 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            FormUtil.peringatan(this, "Harga harus berupa angka >= 0.");
            return;
        }
        try {
            new ObatDAO().ubah(new Obat(idObatTerpilih, nama, harga));
            FormUtil.info(this, "Data obat berhasil diperbarui.");
            bersihkanObat();
            muatObat();
        } catch (SQLException e) {
            FormUtil.kesalahan(this, "Gagal mengubah obat.", e);
        }
    }

    private void hapusObat() {
        if (idObatTerpilih == null) { FormUtil.peringatan(this, "Pilih obat dari tabel terlebih dahulu."); return; }
        int konfirm = JOptionPane.showConfirmDialog(this, "Hapus obat terpilih?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (konfirm != JOptionPane.YES_OPTION) return;
        try {
            new ObatDAO().hapus(idObatTerpilih);
            FormUtil.info(this, "Obat berhasil dihapus.");
            bersihkanObat();
            muatObat();
        } catch (SQLException e) {
            FormUtil.kesalahan(this, "Gagal menghapus obat (mungkin sedang dipakai di resep).", e);
        }
    }

    // ==================== TAB PERAWATAN ====================
    private JPanel buatTabPerawatan() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        tblPerawatan.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblPerawatan.getSelectionModel().addListSelectionListener(e -> {
            int row = tblPerawatan.getSelectedRow();
            if (row >= 0) {
                idPerawatanTerpilih = (Integer) modelPerawatan.getValueAt(row, 0);
                txtNamaPerawatan.setText(String.valueOf(modelPerawatan.getValueAt(row, 1)));
                txtHargaPerawatan.setText(String.valueOf(modelPerawatan.getValueAt(row, 2)));
            }
        });
        panel.add(new JScrollPane(tblPerawatan), BorderLayout.CENTER);

        JPanel form = FormUtil.panelForm();
        FormUtil.baris(form, 0, "Nama Perawatan", txtNamaPerawatan);
        FormUtil.baris(form, 1, "Harga (Rp)", txtHargaPerawatan);

        JButton btnTambah = new JButton("Tambah");
        JButton btnUbah = new JButton("Ubah");
        JButton btnHapus = new JButton("Hapus");
        JButton btnReset = new JButton("Bersihkan");
        JButton btnRefresh = new JButton("Muat Ulang");

        btnTambah.addActionListener(e -> tambahPerawatan());
        btnUbah.addActionListener(e -> ubahPerawatan());
        btnHapus.addActionListener(e -> hapusPerawatan());
        btnReset.addActionListener(e -> bersihkanPerawatan());
        btnRefresh.addActionListener(e -> muatPerawatan());

        JPanel aksi = new JPanel(new FlowLayout(FlowLayout.LEFT));
        aksi.add(btnTambah); aksi.add(btnUbah); aksi.add(btnHapus); aksi.add(btnReset); aksi.add(btnRefresh);

        JPanel bawah = new JPanel(new BorderLayout());
        bawah.add(form, BorderLayout.CENTER);
        bawah.add(aksi, BorderLayout.SOUTH);
        panel.add(bawah, BorderLayout.SOUTH);
        return panel;
    }

    private void muatPerawatan() {
        modelPerawatan.setRowCount(0);
        try {
            for (Perawatan p : new PerawatanDAO().ambilSemua()) {
                modelPerawatan.addRow(new Object[]{p.getIdPerawatan(), p.getNamaPerawatan(), p.getHarga()});
            }
        } catch (SQLException e) {
            FormUtil.kesalahan(this, "Gagal memuat data perawatan.", e);
        }
    }

    private void bersihkanPerawatan() {
        idPerawatanTerpilih = null;
        txtNamaPerawatan.setText("");
        txtHargaPerawatan.setText("");
        tblPerawatan.clearSelection();
    }

    private void tambahPerawatan() {
        String nama = txtNamaPerawatan.getText().trim();
        if (nama.isEmpty()) { FormUtil.peringatan(this, "Nama perawatan wajib diisi."); return; }
        double harga;
        try {
            harga = Double.parseDouble(txtHargaPerawatan.getText().trim());
            if (harga < 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            FormUtil.peringatan(this, "Harga harus berupa angka >= 0.");
            return;
        }
        try {
            new PerawatanDAO().simpan(new Perawatan(0, nama, harga));
            FormUtil.info(this, "Perawatan berhasil ditambahkan.");
            bersihkanPerawatan();
            muatPerawatan();
        } catch (SQLException e) {
            FormUtil.kesalahan(this, "Gagal menambah perawatan.", e);
        }
    }

    private void ubahPerawatan() {
        if (idPerawatanTerpilih == null) { FormUtil.peringatan(this, "Pilih perawatan dari tabel terlebih dahulu."); return; }
        String nama = txtNamaPerawatan.getText().trim();
        if (nama.isEmpty()) { FormUtil.peringatan(this, "Nama perawatan wajib diisi."); return; }
        double harga;
        try {
            harga = Double.parseDouble(txtHargaPerawatan.getText().trim());
            if (harga < 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            FormUtil.peringatan(this, "Harga harus berupa angka >= 0.");
            return;
        }
        try {
            new PerawatanDAO().ubah(new Perawatan(idPerawatanTerpilih, nama, harga));
            FormUtil.info(this, "Data perawatan berhasil diperbarui.");
            bersihkanPerawatan();
            muatPerawatan();
        } catch (SQLException e) {
            FormUtil.kesalahan(this, "Gagal mengubah perawatan.", e);
        }
    }

    private void hapusPerawatan() {
        if (idPerawatanTerpilih == null) { FormUtil.peringatan(this, "Pilih perawatan dari tabel terlebih dahulu."); return; }
        int konfirm = JOptionPane.showConfirmDialog(this, "Hapus perawatan terpilih?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (konfirm != JOptionPane.YES_OPTION) return;
        try {
            new PerawatanDAO().hapus(idPerawatanTerpilih);
            FormUtil.info(this, "Perawatan berhasil dihapus.");
            bersihkanPerawatan();
            muatPerawatan();
        } catch (SQLException e) {
            FormUtil.kesalahan(this, "Gagal menghapus perawatan (mungkin sedang dipakai di pemeriksaan).", e);
        }
    }

    // ==================== TAB USER ====================
    private JPanel buatTabUser() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        tblUser.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblUser.getSelectionModel().addListSelectionListener(e -> {
            int row = tblUser.getSelectedRow();
            if (row >= 0) {
                idUserTerpilih = (Integer) modelUser.getValueAt(row, 0);
                txtUsername.setText(String.valueOf(modelUser.getValueAt(row, 1)));
                txtPassword.setText("");
                txtNamaUser.setText(String.valueOf(modelUser.getValueAt(row, 2)));
                txtNoTelp.setText(modelUser.getValueAt(row, 3) == null ? "" : String.valueOf(modelUser.getValueAt(row, 3)));
                cmbRole.setSelectedItem(String.valueOf(modelUser.getValueAt(row, 4)));
                cmbRole.setEnabled(false);
                txtAlamat.setText(modelUser.getValueAt(row, 5) == null ? "" : String.valueOf(modelUser.getValueAt(row, 5)));
            }
        });
        panel.add(new JScrollPane(tblUser), BorderLayout.CENTER);

        JPanel form = FormUtil.panelForm();
        FormUtil.baris(form, 0, "Username", txtUsername);
        FormUtil.baris(form, 1, "Password (kosongkan jika tak diubah)", txtPassword);
        FormUtil.baris(form, 2, "Nama Lengkap", txtNamaUser);
        FormUtil.baris(form, 3, "No. Telepon", txtNoTelp);
        FormUtil.baris(form, 4, "Role", cmbRole);
        FormUtil.baris(form, 5, "Alamat (khusus Owner)", txtAlamat);

        JButton btnTambah = new JButton("Tambah");
        JButton btnUbah = new JButton("Ubah");
        JButton btnHapus = new JButton("Hapus");
        JButton btnReset = new JButton("Bersihkan");
        JButton btnRefresh = new JButton("Muat Ulang");

        btnTambah.addActionListener(e -> tambahUser());
        btnUbah.addActionListener(e -> ubahUser());
        btnHapus.addActionListener(e -> hapusUser());
        btnReset.addActionListener(e -> bersihkanUser());
        btnRefresh.addActionListener(e -> muatUser());

        JPanel aksi = new JPanel(new FlowLayout(FlowLayout.LEFT));
        aksi.add(btnTambah); aksi.add(btnUbah); aksi.add(btnHapus); aksi.add(btnReset); aksi.add(btnRefresh);

        JPanel bawah = new JPanel(new BorderLayout());
        bawah.add(form, BorderLayout.CENTER);
        bawah.add(aksi, BorderLayout.SOUTH);
        panel.add(bawah, BorderLayout.SOUTH);
        return panel;
    }

    private void muatUser() {
        modelUser.setRowCount(0);
        try {
            List<User> daftar = new UserDAO().ambilSemua();
            for (User u : daftar) {
                String alamat = (u instanceof Owner) ? ((Owner) u).getAlamat() : "";
                modelUser.addRow(new Object[]{
                        u.getIdUser(), u.getUsername(), u.getNama(),
                        u.getNoTelepon(), u.getRole(), alamat
                });
            }
        } catch (SQLException e) {
            FormUtil.kesalahan(this, "Gagal memuat data user.", e);
        }
    }

    private void bersihkanUser() {
        idUserTerpilih = null;
        txtUsername.setText("");
        txtPassword.setText("");
        txtNamaUser.setText("");
        txtNoTelp.setText("");
        cmbRole.setSelectedIndex(0);
        cmbRole.setEnabled(true);
        txtAlamat.setText("");
        tblUser.clearSelection();
    }

    private void tambahUser() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());
        String nama = txtNamaUser.getText().trim();
        String telp = txtNoTelp.getText().trim();
        String role = String.valueOf(cmbRole.getSelectedItem());
        String alamat = txtAlamat.getText().trim();

        if (username.isEmpty() || password.isEmpty() || nama.isEmpty()) {
            FormUtil.peringatan(this, "Username, password, dan nama wajib diisi.");
            return;
        }
        try {
            boolean ok = new UserDAO().tambahUser(username, password, nama, telp, role, alamat);
            if (!ok) {
                FormUtil.peringatan(this, "Username sudah terpakai.");
                return;
            }
            FormUtil.info(this, "User berhasil ditambahkan.");
            bersihkanUser();
            muatUser();
        } catch (SQLException e) {
            FormUtil.kesalahan(this, "Gagal menambah user.", e);
        }
    }

    private void ubahUser() {
        if (idUserTerpilih == null) { FormUtil.peringatan(this, "Pilih user dari tabel terlebih dahulu."); return; }
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());
        String nama = txtNamaUser.getText().trim();
        String telp = txtNoTelp.getText().trim();
        String role = String.valueOf(cmbRole.getSelectedItem());
        String alamat = txtAlamat.getText().trim();

        if (username.isEmpty() || nama.isEmpty()) {
            FormUtil.peringatan(this, "Username dan nama wajib diisi.");
            return;
        }
        try {
            boolean ok = new UserDAO().ubahUser(idUserTerpilih, username, password, nama, telp, role, alamat);
            if (!ok) {
                FormUtil.peringatan(this, "Username sudah terpakai oleh user lain.");
                return;
            }
            FormUtil.info(this, "Data user berhasil diperbarui.");
            bersihkanUser();
            muatUser();
        } catch (SQLException e) {
            FormUtil.kesalahan(this, "Gagal mengubah user.", e);
        }
    }

    private void hapusUser() {
        if (idUserTerpilih == null) { FormUtil.peringatan(this, "Pilih user dari tabel terlebih dahulu."); return; }
        if (admin != null && idUserTerpilih == admin.getIdUser()) {
            FormUtil.peringatan(this, "Tidak dapat menghapus akun admin yang sedang login.");
            return;
        }
        int konfirm = JOptionPane.showConfirmDialog(this, "Hapus user terpilih?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (konfirm != JOptionPane.YES_OPTION) return;
        try {
            new UserDAO().hapus(idUserTerpilih);
            FormUtil.info(this, "User berhasil dihapus.");
            bersihkanUser();
            muatUser();
        } catch (SQLException e) {
            FormUtil.kesalahan(this, "Gagal menghapus user (mungkin masih memiliki data hewan/rekam medis).", e);
        }
    }

    // ==================== TAB ANTREAN & PEMBAYARAN ====================
    private JPanel buatTabAntrean() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        tblAntrean.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        panel.add(new JScrollPane(tblAntrean), BorderLayout.CENTER);

        JButton btnPrioritas = new JButton("Ubah Prioritas");
        JButton btnBayar = new JButton("Proses Pembayaran");
        JButton btnRefresh = new JButton("Muat Ulang");

        btnPrioritas.addActionListener(e -> ubahPrioritas());
        btnBayar.addActionListener(e -> prosesPembayaran());
        btnRefresh.addActionListener(e -> muatAntrean());

        JPanel aksi = new JPanel(new FlowLayout(FlowLayout.LEFT));
        aksi.add(btnPrioritas); aksi.add(btnBayar); aksi.add(btnRefresh);
        panel.add(aksi, BorderLayout.SOUTH);
        return panel;
    }

    private void muatAntrean() {
        modelAntrean.setRowCount(0);
        try {
            for (Object[] row : new AdminDAO().ambilDaftarPemeriksaan()) {
                modelAntrean.addRow(row);
            }
        } catch (SQLException e) {
            FormUtil.kesalahan(this, "Gagal memuat antrean dan pemeriksaan.", e);
        }
    }

    private void ubahPrioritas() {
        int row = tblAntrean.getSelectedRow();
        if (row < 0) { FormUtil.peringatan(this, "Pilih baris pemeriksaan terlebih dahulu."); return; }
        int id = (Integer) modelAntrean.getValueAt(row, 0);
        Object pilihan = JOptionPane.showInputDialog(this, "Pilih prioritas baru:", "Ubah Prioritas",
                JOptionPane.QUESTION_MESSAGE, null, new String[]{"DARURAT", "SEDANG", "BIASA"}, "DARURAT");
        if (pilihan == null) return;
        try {
            new AdminDAO().ubahPrioritas(id, pilihan.toString());
            FormUtil.info(this, "Prioritas berhasil diubah menjadi " + pilihan + ".");
            muatAntrean();
        } catch (SQLException e) {
            FormUtil.kesalahan(this, "Gagal mengubah prioritas.", e);
        }
    }

    private void prosesPembayaran() {
        int row = tblAntrean.getSelectedRow();
        if (row < 0) { FormUtil.peringatan(this, "Pilih baris pemeriksaan terlebih dahulu."); return; }
        int id = (Integer) modelAntrean.getValueAt(row, 0);
        String status = String.valueOf(modelAntrean.getValueAt(row, 4));
        double total = (Double) modelAntrean.getValueAt(row, 7);
        if (!"SELESAI".equals(status)) {
            FormUtil.peringatan(this, "Pemeriksaan harus berstatus SELESAI sebelum dibayar.");
            return;
        }
        Object metode = JOptionPane.showInputDialog(this,
                "Total tagihan: " + rupiah.format(total) + "Pilih metode pembayaran:",
                "Proses Pembayaran", JOptionPane.QUESTION_MESSAGE, null,
                new String[]{"Tunai", "Transfer", "QRIS"}, "Tunai");
        if (metode == null) return;
        try {
            new AdminDAO().prosesPembayaran(id, total, metode.toString());
            FormUtil.info(this, "Pembayaran berhasil dicatat.");
            muatAntrean();
            muatLaporan();
        } catch (SQLException e) {
            FormUtil.kesalahan(this, "Gagal memproses pembayaran.", e);
        }
    }

    // ==================== TAB LAPORAN ====================
    private JPanel buatTabLaporan() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        lblTotalPemasukan.setFont(lblTotalPemasukan.getFont().deriveFont(Font.BOLD, 15f));
        panel.add(lblTotalPemasukan, BorderLayout.NORTH);
        panel.add(new JScrollPane(tblLaporan), BorderLayout.CENTER);

        JButton btnRefresh = new JButton("Muat Ulang");
        btnRefresh.addActionListener(e -> muatLaporan());
        JPanel aksi = new JPanel(new FlowLayout(FlowLayout.LEFT));
        aksi.add(btnRefresh);
        panel.add(aksi, BorderLayout.SOUTH);
        return panel;
    }

    private void muatLaporan() {
        modelLaporan.setRowCount(0);
        try {
            AdminDAO dao = new AdminDAO();
            double total = dao.ambilTotalPemasukan();
            lblTotalPemasukan.setText("Total Pemasukan: " + rupiah.format(total));
            for (Object[] row : dao.ambilLaporanPemasukan()) {
                modelLaporan.addRow(new Object[]{row[0], row[1], rupiah.format((Double) row[2])});
            }
        } catch (SQLException e) {
            FormUtil.kesalahan(this, "Gagal memuat laporan pemasukan.", e);
        }
    }
}
