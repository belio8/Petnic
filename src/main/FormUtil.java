package main;
import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.plaf.FontUIResource;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.util.Enumeration;
final class FormUtil {
    private FormUtil() {}

    private static final Color GARIS = new Color(0xD0D0D0);

    /** Ukuran huruf seragam dan jarak tombol; dipanggil sekali di Main sebelum jendela dibuat. */
    static void tema() {
        Enumeration<Object> kunci = UIManager.getDefaults().keys();
        while (kunci.hasMoreElements()) {
            Object k = kunci.nextElement();
            Object v = UIManager.get(k);
            if (k.toString().endsWith(".font") && v instanceof Font) {
                Font f = (Font) v;
                UIManager.put(k, new FontUIResource(f.deriveFont(f.getStyle(), 13f)));
            }
        }
        UIManager.put("Button.margin", new Insets(4, 14, 4, 14));
    }

    /** Border header halaman: jarak di sekeliling dan garis tipis di bawah. */
    static Border garisBawah() {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, GARIS),
                BorderFactory.createEmptyBorder(12, 16, 10, 16));
    }

    /** Merapikan semua JTable di dalam container: tinggi baris, header tebal, garis tipis, isi sel tidak mepet. */
    static void rapikanTabel(Container induk) {
        for (Component c : induk.getComponents()) {
            if (c instanceof JTable) rapikan((JTable) c);
            if (c instanceof Container) rapikanTabel((Container) c);
        }
    }

    private static void rapikan(JTable t) {
        t.setRowHeight(24);
        t.setShowVerticalLines(false);
        t.setGridColor(new Color(0xE0E0E0));
        t.setFillsViewportHeight(true);
        JTableHeader h = t.getTableHeader();
        if (h != null) h.setFont(h.getFont().deriveFont(Font.BOLD));
        DefaultTableCellRenderer r = new DefaultTableCellRenderer();
        r.setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 6));
        t.setDefaultRenderer(Object.class, r);
    }

    static JPanel panelForm() {
        return new JPanel(new GridBagLayout());
    }

    static void baris(JPanel p, int row, String label, JComponent field) {
        GridBagConstraints l = new GridBagConstraints();
        l.gridx = 0; l.gridy = row; l.anchor = GridBagConstraints.NORTHWEST;
        l.insets = new Insets(4, 4, 4, 10);
        p.add(new JLabel(label), l);

        GridBagConstraints f = new GridBagConstraints();
        f.gridx = 1; f.gridy = row; f.weightx = 1;
        f.fill = GridBagConstraints.HORIZONTAL;
        f.insets = new Insets(4, 0, 4, 4);
        p.add(field, f);
    }

    static void peringatan(Component parent, String pesan) {
        JOptionPane.showMessageDialog(parent, pesan, "Periksa input", JOptionPane.WARNING_MESSAGE);
    }

    static void kesalahan(Component parent, String pesan, Exception e) {
        JOptionPane.showMessageDialog(parent, pesan + "\n\nDetail: " + e.getMessage(),
                "Terjadi kesalahan", JOptionPane.ERROR_MESSAGE);
    }

    static void info(Component parent, String pesan) {
        JOptionPane.showMessageDialog(parent, pesan, "Informasi", JOptionPane.INFORMATION_MESSAGE);
    }
}
