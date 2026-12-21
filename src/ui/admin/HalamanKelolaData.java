package ui.admin;

import java.awt.*;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import model.Admin;
import ui.Main;
import ui.Tema;

/**
 * KERANGKA halaman "kelola data" (tabel + form + tombol Tambah/Ubah/Hapus) untuk admin.
 *
 * Bagian yang SAMA untuk semua data (tabel, form, tombol, pesan error) ditulis sekali di sini.
 * Bagian yang BEDA (kolom apa saja, data dari mana, cara menyimpan) ditulis oleh anak-anaknya
 * lewat method abstract di bawah. Jadi untuk membuat halaman kelola data baru,
 * anak cukup menjawab 5 pertanyaan: kolom(), ambilData(), labelForm(), simpan(), hapus().
 *
 * PENTING: anak harus memanggil bangun() di baris terakhir konstruktornya.
 */
public abstract class HalamanKelolaData extends JPanel {
    protected final Main frame;
    protected final Admin admin;
    private final String judul;

    protected JTable tabel;
    private DefaultTableModel model;
    private JComponent[] isian;          // satu kolom isian per label form
    private int idTerpilih = 0;          // 0 = tidak ada baris yang dipilih (mode tambah)

    protected HalamanKelolaData(Main frame, Admin admin, String judul) {
        this.frame = frame;
        this.admin = admin;
        this.judul = judul;
    }

    // ================================================================ yang WAJIB diisi anak

    /** Nama kolom tabel. Kolom pertama harus "ID". */
    protected abstract String[] kolom();

    /** Isi tabel. Tiap baris = satu Object[]; elemen pertama harus id (Integer). */
    protected abstract List<Object[]> ambilData() throws SQLException;

    /** Label isian pada form. */
    protected abstract String[] labelForm();

    /** Menyimpan data. id = 0 berarti data baru, selain itu berarti mengubah data dengan id tersebut. */
    protected abstract void simpan(int id, String[] nilai) throws SQLException;

    protected abstract void hapus(int id) throws SQLException;

    // ================================================================ yang BOLEH diubah anak

    /** Kalau isian ke-i berupa pilihan (combo), kembalikan daftar pilihannya. Kalau isian biasa: null. */
    protected String[] pilihan(int indeks) {
        return null;
    }

    /** Teks konfirmasi sebelum menghapus. Anak boleh menggantinya dengan peringatan yang lebih khusus. */
    protected String pesanHapus() {
        return "Yakin ingin menghapus data ini?";
    }

    /** Apakah isian ke-i wajib diisi? */
    protected boolean wajib(int indeks) {
        return true;
    }

    // ================================================================ membangun tampilan

    protected void bangun() {
        model = new DefaultTableModel(kolom(), 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        tabel = new JTable(model);

        // ----- form -----
        String[] label = labelForm();
        isian = new JComponent[label.length];
        JPanel form = Tema.panelPolos(new GridBagLayout());
        for (int i = 0; i < label.length; i++) {
            isian[i] = (pilihan(i) != null) ? new JComboBox<String>() : new JTextField(18);
            GridBagConstraints g = new GridBagConstraints();
            g.gridy = i / 2;                                   // dua isian per baris
            g.anchor = GridBagConstraints.WEST;
            g.insets = new Insets(4, (i % 2) * 24, 4, 8);
            g.gridx = (i % 2) * 2;
            form.add(new JLabel(label[i] + (wajib(i) ? " *" : "")), g);
            g.gridx = (i % 2) * 2 + 1;
            g.weightx = 1;
            g.fill = GridBagConstraints.HORIZONTAL;
            g.insets = new Insets(4, 0, 4, 0);
            form.add(isian[i], g);
        }

        JButton btnTambah = Tema.tombol("Tambah Baru");
        btnTambah.addActionListener(e -> tambahData());
        JButton btnUbah = Tema.tombolSekunder("Simpan Perubahan");
        btnUbah.addActionListener(e -> editData());
        JButton btnHapus = Tema.tombolBahaya("Hapus");
        btnHapus.addActionListener(e -> hapusData());
        JButton btnKosong = Tema.tombolSekunder("Kosongkan Form");
        btnKosong.addActionListener(e -> bersihkanForm());
        JPanel tombol = Tema.panelPolos(new FlowLayout(FlowLayout.LEFT, 8, 0));
        tombol.add(btnTambah);
        tombol.add(btnUbah);
        tombol.add(btnHapus);
        tombol.add(btnKosong);

        JPanel kartuForm = Tema.kartu("Form data  (klik baris di tabel untuk mengubah atau menghapus)");
        JPanel isiForm = Tema.panelPolos(new BorderLayout(0, 8));
        isiForm.add(form, BorderLayout.CENTER);
        isiForm.add(tombol, BorderLayout.SOUTH);
        kartuForm.add(isiForm, BorderLayout.CENTER);

        JPanel kartuTabel = Tema.kartu("Daftar data");
        kartuTabel.add(Tema.gulirTabel(tabel), BorderLayout.CENTER);

        JPanel isi = Tema.panelPolos(new BorderLayout(0, 12));
        isi.add(kartuTabel, BorderLayout.CENTER);
        isi.add(kartuForm, BorderLayout.SOUTH);

        setLayout(new BorderLayout());
        add(Tema.halaman(judul, null, isi), BorderLayout.CENTER);

        // klik baris -> isi form
        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) return;
            int baris = tabel.getSelectedRow();
            if (baris >= 0) isiForm(baris);
        });

        muatData();
        Tema.saatDitampilkan(this, this::muatData);
    }

    // ================================================================ aksi

    /** Mengisi ulang tabel (dan pilihan combo) dari database. */
    public void muatData() {
        try {
            List<Object[]> data = ambilData();
            segarkanPilihan();
            model.setRowCount(0);
            for (Object[] baris : data) model.addRow(baris);
            bersihkanForm();
        } catch (SQLException e) {
            Tema.kesalahan(this, "Gagal memuat data.", e);
        }
    }

    protected void tambahData() {
        String[] nilai = bacaForm();
        if (!lengkap(nilai)) return;
        try {
            simpan(0, nilai);
            Tema.info(this, "Data berhasil ditambahkan.");
            muatData();
        } catch (IllegalArgumentException e) {
            Tema.peringatan(this, e.getMessage());
        } catch (SQLIntegrityConstraintViolationException e) {
            Tema.peringatan(this, "Data bentrok dengan data lain (misalnya username sudah dipakai).");
        } catch (SQLException e) {
            Tema.kesalahan(this, "Gagal menyimpan data.", e);
        }
    }

    protected void editData() {
        if (idTerpilih == 0) {
            Tema.peringatan(this, "Klik dulu salah satu baris di tabel yang ingin diubah.");
            return;
        }
        String[] nilai = bacaForm();
        if (!lengkap(nilai)) return;
        try {
            simpan(idTerpilih, nilai);
            Tema.info(this, "Perubahan berhasil disimpan.");
            muatData();
        } catch (IllegalArgumentException e) {
            Tema.peringatan(this, e.getMessage());
        } catch (SQLIntegrityConstraintViolationException e) {
            Tema.peringatan(this, "Data bentrok dengan data lain (misalnya username sudah dipakai).");
        } catch (SQLException e) {
            Tema.kesalahan(this, "Gagal menyimpan perubahan.", e);
        }
    }

    protected void hapusData() {
        if (idTerpilih == 0) {
            Tema.peringatan(this, "Klik dulu salah satu baris di tabel yang ingin dihapus.");
            return;
        }
        if (!Tema.konfirmasi(this, pesanHapus())) return;
        try {
            hapus(idTerpilih);
            Tema.info(this, "Data berhasil dihapus.");
            muatData();
        } catch (IllegalStateException e) {
            Tema.peringatan(this, e.getMessage());           // misalnya: hewan masih di antrean
        } catch (SQLIntegrityConstraintViolationException e) {
            Tema.peringatan(this, "Data ini masih dipakai oleh data lain, jadi tidak bisa dihapus.");
        } catch (SQLException e) {
            Tema.kesalahan(this, "Gagal menghapus data.", e);
        }
    }

    // ================================================================ bantuan form

    /** Isian wajib tidak boleh kosong. */
    private boolean lengkap(String[] nilai) {
        for (int i = 0; i < nilai.length; i++) {
            if (wajib(i) && nilai[i].isEmpty()) {
                Tema.peringatan(this, "Isian \"" + labelForm()[i] + "\" harus diisi.");
                return false;
            }
        }
        return true;
    }

    private String[] bacaForm() {
        String[] nilai = new String[isian.length];
        for (int i = 0; i < isian.length; i++) {
            if (isian[i] instanceof JComboBox) {
                Object dipilih = ((JComboBox<?>) isian[i]).getSelectedItem();
                nilai[i] = dipilih == null ? "" : dipilih.toString();
            } else {
                nilai[i] = ((JTextField) isian[i]).getText().trim();
            }
        }
        return nilai;
    }

    /** Memindahkan isi baris tabel ke form. Kolom 0 adalah ID, jadi isian ke-i memakai kolom i+1. */
    private void isiForm(int baris) {
        idTerpilih = (Integer) model.getValueAt(baris, 0);
        for (int i = 0; i < isian.length; i++) {
            String nilai = (i + 1 < model.getColumnCount()) ? String.valueOf(model.getValueAt(baris, i + 1)) : "";
            if (nilai.equals("null")) nilai = "";
            aturIsian(i, nilai);
        }
    }

    private void aturIsian(int i, String nilai) {
        if (isian[i] instanceof JComboBox) {
            ((JComboBox<?>) isian[i]).setSelectedItem(nilai);
        } else {
            ((JTextField) isian[i]).setText(nilai);
        }
    }

    protected void bersihkanForm() {
        idTerpilih = 0;
        if (tabel != null) tabel.clearSelection();
        for (int i = 0; i < isian.length; i++) {
            if (!(isian[i] instanceof JComboBox)) aturIsian(i, "");
        }
    }

    /** Mengisi ulang isi combo (misalnya daftar pemilik) setiap data dimuat. */
    @SuppressWarnings("unchecked")
    private void segarkanPilihan() {
        for (int i = 0; i < isian.length; i++) {
            if (isian[i] instanceof JComboBox) {
                JComboBox<String> combo = (JComboBox<String>) isian[i];
                combo.removeAllItems();
                String[] daftar = pilihan(i);
                if (daftar != null) for (String s : daftar) combo.addItem(s);
            }
        }
    }
}
