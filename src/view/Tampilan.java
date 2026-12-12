
package view;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.NumberFormat;
import java.util.Locale;

public class Tampilan {

    public static final Color NAVY =
            new Color(30, 41, 59);

    public static final Color HIJAU =
            new Color(21, 128, 61);

    public static final Color MERAH =
            new Color(185, 28, 28);

    public static final Color BIRU =
            new Color(37, 99, 235);

    public static final Color BACKGROUND =
            new Color(241, 245, 249);

    public static final Color TEKS =
            new Color(30, 41, 59);

    public static final Font FONT =
            new Font("SansSerif", Font.PLAIN, 14);

    public static final Font FONT_BOLD =
            new Font("SansSerif", Font.BOLD, 14);

    public static JButton tombol(String teks, Color warna) {

        JButton button = new JButton(teks);

        button.setFont(FONT_BOLD);
        button.setBackground(warna);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);

        button.setCursor(
                new Cursor(Cursor.HAND_CURSOR));

        button.setBorder(
                BorderFactory.createEmptyBorder(
                        10, 16, 10, 16));

        return button;
    }

    public static JLabel judul(String teks) {

        JLabel label = new JLabel(teks);

        label.setFont(new Font(
                "SansSerif", Font.BOLD, 24));

        label.setForeground(TEKS);

        return label;
    }

    public static JTextField input() {

        JTextField field = new JTextField();

        field.setFont(FONT);

        field.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                new Color(203, 213, 225)),
                        BorderFactory.createEmptyBorder(
                                8, 10, 8, 10)));

        return field;
    }

    public static DefaultTableModel modelTabel(
            String... kolom) {

        return new DefaultTableModel(kolom, 0) {

            @Override
            public boolean isCellEditable(
                    int row, int column) {

                return false;
            }
        };
    }

    public static JTable tabel(DefaultTableModel model) {

        JTable table = new JTable(model);

        table.setFont(FONT);
        table.setRowHeight(30);
        table.setFillsViewportHeight(true);

        table.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION);

        table.getTableHeader().setFont(FONT_BOLD);
        table.getTableHeader().setBackground(NAVY);
        table.getTableHeader().setForeground(Color.WHITE);

        table.getTableHeader()
                .setReorderingAllowed(false);

        return table;
    }

    public static String rupiah(double nominal) {

        NumberFormat format =
                NumberFormat.getCurrencyInstance(
                        new Locale("id", "ID"));

        format.setMaximumFractionDigits(0);
        format.setMinimumFractionDigits(0);

        return format.format(nominal);
    }

    public static void pesan(
            Component parent, String teks) {

        JOptionPane.showMessageDialog(
                parent, teks, "Informasi",
                JOptionPane.INFORMATION_MESSAGE);
    }

    public static void error(
            Component parent, String teks) {

        JOptionPane.showMessageDialog(
                parent, teks, "Kesalahan",
                JOptionPane.ERROR_MESSAGE);
    }
}
