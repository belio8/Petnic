package ui;

import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Enumeration;
import java.util.Locale;
import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.plaf.FontUIResource;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;

/**
 * Kumpulan warna dan "alat bantu" tampilan supaya semua halaman terlihat seragam.
 * (Class ini tambahan di luar class diagram, karena hanya membantu urusan tampilan.)
 * Isinya: warna, pembuat tombol, pembuat kartu, perapi tabel, dan kotak dialog singkat.
 */
public final class Tema {
    private Tema() {
    }

    // ---------------------------------------------------------------- warna
    public static final Color UTAMA = new Color(0x2F8F83);
    public static final Color UTAMA_GELAP = new Color(0x236F66);
    public static final Color UTAMA_MUDA = new Color(0xE0F1EE);
    public static final Color LATAR = new Color(0xF3F6F5);
    public static final Color GARIS = new Color(0xD3DDDA);
    public static final Color TEKS = new Color(0x25312E);
    public static final Color TEKS_PUDAR = new Color(0x6B7A76);
    public static final Color MERAH = new Color(0xC0392B);
    public static final Color ORANYE = new Color(0xD9822B);
    public static final Color HIJAU = new Color(0x2E8B57);

    private static final NumberFormat FORMAT_RUPIAH = NumberFormat.getIntegerInstance(new Locale("id", "ID"));

    /** Contoh: 150000 -> "Rp 150.000" */
    public static String rupiah(double angka) {
        return "Rp " + FORMAT_RUPIAH.format(Math.round(angka));
    }

    /** Contoh: tanggal -> "20-12-2026" */
    public static String tanggal(Date d) {
        return d == null ? "-" : new SimpleDateFormat("dd-MM-yyyy").format(d);
    }

    // ---------------------------------------------------------------- pengaturan umum
    /** Dipanggil sekali di awal program: tampilan dasar, huruf, dan warna latar. */
    public static void terapkan() {
        UIManager.put("swing.boldMetal", Boolean.FALSE);   // matikan huruf tebal bawaan Metal
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception e) {
            // kalau gagal, pakai tampilan bawaan saja
        }

        // samakan semua huruf: SansSerif ukuran 13
        Enumeration<Object> kunci = UIManager.getDefaults().keys();
        while (kunci.hasMoreElements()) {
            Object k = kunci.nextElement();
            if (k.toString().endsWith(".font")) {
                UIManager.put(k, new FontUIResource(new Font("SansSerif", Font.PLAIN, 13)));
            }
        }

        UIManager.put("control", LATAR);
        UIManager.put("Panel.background", LATAR);
        UIManager.put("OptionPane.background", LATAR);
        UIManager.put("Label.foreground", TEKS);
        UIManager.put("TextField.border", kotakIsian());
        UIManager.put("PasswordField.border", kotakIsian());
        UIManager.put("TextField.selectionBackground", UTAMA_MUDA);
        UIManager.put("TextField.selectionForeground", TEKS);
        UIManager.put("ComboBox.background", Color.WHITE);
    }

    private static Border kotakIsian() {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(GARIS),
                BorderFactory.createEmptyBorder(4, 6, 4, 6));
    }

    // ---------------------------------------------------------------- tombol
    public static JButton tombol(String teks) {
        return new TombolWarna(teks, UTAMA, Color.WHITE, false);
    }

    public static JButton tombolSekunder(String teks) {
        return new TombolWarna(teks, UTAMA, UTAMA, true);
    }

    public static JButton tombolBahaya(String teks) {
        return new TombolWarna(teks, MERAH, Color.WHITE, false);
    }

    public static JButton tombolPutih(String teks) {
        return new TombolWarna(teks, Color.WHITE, UTAMA_GELAP, false);
    }

    /** Tombol datar berwarna dengan sudut membulat (digambar sendiri supaya sama di semua komputer). */
    private static class TombolWarna extends JButton {
        private final Color warna;
        private final boolean garisSaja;

        TombolWarna(String teks, Color warna, Color warnaTeks, boolean garisSaja) {
            super(teks);
            this.warna = warna;
            this.garisSaja = garisSaja;
            setForeground(warnaTeks);
            setFont(getFont().deriveFont(Font.BOLD));
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setRolloverEnabled(true);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(BorderFactory.createEmptyBorder(8, 18, 8, 18));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth() - 1;
            int h = getHeight() - 1;
            if (!isEnabled()) {
                g2.setColor(new Color(0xC9D2CF));
                g2.fillRoundRect(0, 0, w, h, 10, 10);
            } else if (garisSaja) {
                g2.setColor(getModel().isRollover() ? UTAMA_MUDA : Color.WHITE);
                g2.fillRoundRect(0, 0, w, h, 10, 10);
                g2.setColor(warna);
                g2.drawRoundRect(0, 0, w, h, 10, 10);
            } else {
                Color isi = warna;
                if (getModel().isPressed()) isi = warna.darker().darker();
                else if (getModel().isRollover()) isi = warna.darker();
                g2.setColor(isi);
                g2.fillRoundRect(0, 0, w, h, 10, 10);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /** Tombol untuk menu samping. Yang sedang dibuka ditandai dengan putClientProperty("aktif", true). */
    public static JButton tombolMenu(String teks) {
        JButton b = new JButton(teks) {
            @Override
            protected void paintComponent(Graphics g) {
                boolean aktif = Boolean.TRUE.equals(getClientProperty("aktif"));
                if (aktif || getModel().isRollover()) {
                    g.setColor(aktif ? UTAMA_MUDA : new Color(0xEEF5F3));
                    g.fillRect(0, 0, getWidth(), getHeight());
                }
                if (aktif) {                       // garis tebal di sisi kiri
                    g.setColor(UTAMA);
                    g.fillRect(0, 0, 4, getHeight());
                }
                setForeground(aktif ? UTAMA_GELAP : TEKS);
                setFont(getFont().deriveFont(aktif ? Font.BOLD : Font.PLAIN));
                super.paintComponent(g);
            }
        };
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setOpaque(false);
        b.setRolloverEnabled(true);
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setBorder(BorderFactory.createEmptyBorder(10, 18, 10, 12));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        return b;
    }

    // ---------------------------------------------------------------- panel dan kartu
    /** Kartu putih bergaris tipis dengan judul kecil di atas. Isi ditaruh di BorderLayout.CENTER. */
    public static JPanel kartu(String judul) {
        JPanel p = new JPanel(new BorderLayout(0, 8)) {
            @Override
            public Dimension getMaximumSize() {          // tinggi kartu tidak ikut melar di BoxLayout
                Dimension d = super.getMaximumSize();
                d.height = getPreferredSize().height;
                return d;
            }
        };
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(GARIS),
                BorderFactory.createEmptyBorder(12, 16, 14, 16)));
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        if (judul != null) {
            JLabel l = new JLabel(judul);
            l.setFont(l.getFont().deriveFont(Font.BOLD, 14f));
            l.setForeground(UTAMA_GELAP);
            p.add(l, BorderLayout.NORTH);
        }
        return p;
    }

    /** Panel transparan (supaya warna putih kartu terlihat di belakang checkbox, label, dll). */
    public static JPanel panelPolos(LayoutManager layout) {
        JPanel p = new JPanel(layout);
        p.setOpaque(false);
        return p;
    }

    public static JCheckBox cek(String teks) {
        JCheckBox c = new JCheckBox(teks);
        c.setOpaque(false);
        c.setFocusPainted(false);
        return c;
    }

    public static JRadioButton radio(String teks) {
        JRadioButton r = new JRadioButton(teks);
        r.setOpaque(false);
        r.setFocusPainted(false);
        return r;
    }

    /** Label kecil berwarna abu-abu untuk keterangan. */
    public static JLabel keterangan(String teks) {
        JLabel l = new JLabel(teks);
        l.setForeground(TEKS_PUDAR);
        return l;
    }

    /** Membungkus isi halaman dengan judul besar + keterangan di atasnya. */
    public static JPanel halaman(String judul, String keterangan, JComponent isi) {
        JPanel p = new JPanel(new BorderLayout(0, 14));
        p.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
        JLabel l = new JLabel(judul);
        l.setFont(l.getFont().deriveFont(Font.BOLD, 21f));
        l.setForeground(TEKS);
        JPanel atas = new JPanel(new GridLayout(0, 1, 0, 2));
        atas.setOpaque(false);
        atas.add(l);
        if (keterangan != null) atas.add(keterangan(keterangan));
        p.add(atas, BorderLayout.NORTH);
        p.add(isi, BorderLayout.CENTER);
        return p;
    }

    /** Panel yang lebarnya selalu mengikuti jendela (dipakai untuk isi yang bisa di-scroll). */
    public static class PanelGulir extends JPanel implements Scrollable {
        public PanelGulir() {
            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
            setOpaque(false);
        }

        @Override public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
        @Override public int getScrollableUnitIncrement(Rectangle r, int o, int d) { return 16; }
        @Override public int getScrollableBlockIncrement(Rectangle r, int o, int d) { return 80; }
        @Override public boolean getScrollableTracksViewportWidth() { return true; }
        @Override public boolean getScrollableTracksViewportHeight() { return false; }
    }

    /** Membuat JScrollPane tanpa garis tepi dan dengan latar sama seperti halaman. */
    public static JScrollPane gulir(JComponent isi) {
        JScrollPane sp = new JScrollPane(isi);
        sp.setBorder(null);
        sp.setOpaque(false);
        sp.getViewport().setOpaque(false);
        sp.getVerticalScrollBar().setUnitIncrement(16);
        return sp;
    }

    /** Menjalankan sesuatu (biasanya muatData) setiap kali halaman ini dibuka lewat menu. */
    public static void saatDitampilkan(JComponent c, Runnable aksi) {
        c.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {
                aksi.run();
            }
        });
    }

    /** Menambah satu baris "label : isian" ke panel ber-GridBagLayout. */
    public static void barisForm(JPanel form, int baris, String label, JComponent isian) {
        GridBagConstraints g = new GridBagConstraints();
        g.gridy = baris;
        g.insets = new Insets(4, 0, 4, 12);
        g.anchor = GridBagConstraints.WEST;
        g.gridx = 0;
        form.add(new JLabel(label), g);
        g.gridx = 1;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(4, 0, 4, 0);
        form.add(isian, g);
    }

    // ---------------------------------------------------------------- tabel
    /** Membuat tabel yang sudah dirapikan, lengkap dengan kotak scroll-nya. */
    public static JScrollPane gulirTabel(JTable t) {
        rapikanTabel(t);
        JScrollPane sp = new JScrollPane(t);
        sp.setBorder(BorderFactory.createLineBorder(GARIS));
        sp.getViewport().setBackground(Color.WHITE);
        return sp;
    }

    public static void rapikanTabel(JTable t) {
        t.setRowHeight(28);
        t.setShowGrid(false);
        t.setIntercellSpacing(new Dimension(0, 0));
        t.setFillsViewportHeight(true);
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.setDefaultRenderer(Object.class, new SelRenderer(null));

        JTableHeader h = t.getTableHeader();
        h.setReorderingAllowed(false);
        h.setDefaultRenderer(new TableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tb, Object v, boolean s,
                                                           boolean f, int r, int c) {
                JLabel l = new JLabel(v == null ? "" : v.toString());
                l.setOpaque(true);
                l.setBackground(UTAMA_MUDA);
                l.setForeground(UTAMA_GELAP);
                l.setFont(l.getFont().deriveFont(Font.BOLD));
                l.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 0, GARIS),
                        BorderFactory.createEmptyBorder(6, 8, 6, 8)));
                return l;
            }
        });
    }

    /** Memberi warna pada kolom prioritas: merah = darurat, oranye = sedang, hijau = biasa. */
    public static void warnaiPrioritas(JTable t, int kolom) {
        t.getColumnModel().getColumn(kolom).setCellRenderer(new SelRenderer("prioritas"));
    }

    /** Renderer isi sel: baris selang-seling dan jarak di kiri kanan. */
    private static class SelRenderer extends DefaultTableCellRenderer {
        private final String mode;

        SelRenderer(String mode) {
            this.mode = mode;
        }

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel,
                                                       boolean fokus, int baris, int kolom) {
            super.getTableCellRendererComponent(t, v, sel, false, baris, kolom);
            setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
            setForeground(TEKS);
            setFont(t.getFont());
            setBackground(sel ? new Color(0xCBE6E1) : (baris % 2 == 0 ? Color.WHITE : new Color(0xF7FAF9)));
            if ("prioritas".equals(mode) && v != null) {
                setFont(t.getFont().deriveFont(Font.BOLD));
                String s = v.toString();
                if (s.equals("DARURAT")) setForeground(MERAH);
                else if (s.equals("SEDANG")) setForeground(ORANYE);
                else setForeground(HIJAU);
            }
            return this;
        }
    }

    // ---------------------------------------------------------------- kotak dialog
    public static void info(Component induk, String pesan) {
        JOptionPane.showMessageDialog(induk, pesan, "Informasi", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void peringatan(Component induk, String pesan) {
        JOptionPane.showMessageDialog(induk, pesan, "Perhatian", JOptionPane.WARNING_MESSAGE);
    }

    public static void kesalahan(Component induk, String pesan, Exception e) {
        JOptionPane.showMessageDialog(induk, pesan + "\n\nRincian: " + e.getMessage(),
                "Terjadi kesalahan", JOptionPane.ERROR_MESSAGE);
    }

    public static boolean konfirmasi(Component induk, String pesan) {
        return JOptionPane.showConfirmDialog(induk, pesan, "Konfirmasi",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION;
    }
}
