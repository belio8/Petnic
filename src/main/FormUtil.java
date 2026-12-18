package main;
import javax.swing.*;
import java.awt.*;
final class FormUtil {
    private FormUtil() {}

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
