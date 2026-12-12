
package view;

import dao.AnalisisPenjualanDAO;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class MenuTerlarisPanel extends JPanel {

    private final AnalisisPenjualanDAO dao =
            new AnalisisPenjualanDAO();

    private final JTextField txtAwal = Tampilan.input();
    private final JTextField txtAkhir = Tampilan.input();

    private final JLabel lblTerlaris = new JLabel("-");

    private final DefaultTableModel model =
            Tampilan.modelTabel(
                    "Peringkat",
                    "ID Menu",
                    "Nama Menu",
                    "Jumlah Terjual",
                    "Total Penjualan");

    private final JTable tabel = Tampilan.tabel(model);

    public MenuTerlarisPanel() {

        setLayout(new BorderLayout(10, 15));
        setBackground(Tampilan.BACKGROUND);

        txtAwal.setText(
                LocalDate.now().minusDays(29).toString());

        txtAkhir.setText(LocalDate.now().toString());

        JPanel atas = new JPanel();

        atas.setOpaque(false);
        atas.setLayout(
                new BoxLayout(atas, BoxLayout.Y_AXIS));

        JLabel judul = Tampilan.judul("Menu Terlaris");

        judul.setAlignmentX(Component.LEFT_ALIGNMENT);

        atas.add(judul);
        atas.add(Box.createVerticalStrut(15));

        JPanel filter = new JPanel(
                new GridLayout(2, 3, 10, 5));

        filter.setOpaque(false);
        filter.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton btnTampilkan = Tampilan.tombol(
                "Tampilkan", Tampilan.BIRU);

        filter.add(new JLabel("Tanggal Awal (yyyy-MM-dd)"));
        filter.add(new JLabel("Tanggal Akhir (yyyy-MM-dd)"));
        filter.add(new JLabel(""));

        filter.add(txtAwal);
        filter.add(txtAkhir);
        filter.add(btnTampilkan);

        atas.add(filter);
        atas.add(Box.createVerticalStrut(15));

        JPanel kartu = new JPanel(
                new BorderLayout(5, 10));

        kartu.setBackground(Color.WHITE);

        kartu.setBorder(
                BorderFactory.createEmptyBorder(
                        15, 20, 15, 20));

        kartu.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel label = new JLabel("Menu Paling Laris");

        label.setForeground(Color.GRAY);

        lblTerlaris.setFont(
                new Font("SansSerif", Font.BOLD, 24));

        lblTerlaris.setForeground(Tampilan.HIJAU);

        kartu.add(label, BorderLayout.NORTH);
        kartu.add(lblTerlaris, BorderLayout.CENTER);

        atas.add(kartu);

        add(atas, BorderLayout.NORTH);

        add(new JScrollPane(tabel), BorderLayout.CENTER);

        btnTampilkan.addActionListener(e -> muatData());

        muatData();
    }

    private void muatData() {

        try {

            LocalDate awal =
                    LocalDate.parse(txtAwal.getText().trim());

            LocalDate akhir =
                    LocalDate.parse(txtAkhir.getText().trim());

            java.util.List<Object[]> data =
                    dao.getMenuTerlaris(awal, akhir);

            model.setRowCount(0);

            int peringkat = 1;

            for (Object[] baris : data) {

                model.addRow(new Object[]{
                        peringkat++,
                        baris[0],
                        baris[1],
                        baris[2],
                        Tampilan.rupiah(
                                ((Number) baris[3]).doubleValue())
                });
            }

            if (data.isEmpty()) {

                lblTerlaris.setText("Belum ada penjualan");

            } else {

                Object[] pertama = data.get(0);

                lblTerlaris.setText(
                        pertama[1] + " - " +
                                pertama[2] + " terjual");
            }

        } catch (DateTimeParseException e) {

            Tampilan.error(this,
                    "Gunakan format tanggal yyyy-MM-dd");

        } catch (IllegalArgumentException | SQLException e) {

            Tampilan.error(this, e.getMessage());
        }
    }
}
