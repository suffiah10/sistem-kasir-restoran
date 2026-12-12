
package view;

import dao.AnalisisPenjualanDAO;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class LaporanPanel extends JPanel {

    private final AnalisisPenjualanDAO dao =
            new AnalisisPenjualanDAO();

    private final JTextField txtAwal = Tampilan.input();
    private final JTextField txtAkhir = Tampilan.input();

    private final JLabel lblTransaksi = new JLabel("0");
    private final JLabel lblPenjualan = new JLabel("Rp0");

    private final DefaultTableModel model =
            Tampilan.modelTabel(
                    "Tanggal",
                    "Jumlah Transaksi",
                    "Total Penjualan");

    private final JTable tabel = Tampilan.tabel(model);

    public LaporanPanel() {

        setLayout(new BorderLayout(10, 15));
        setBackground(Tampilan.BACKGROUND);

        txtAwal.setText(
                LocalDate.now().withDayOfMonth(1).toString());

        txtAkhir.setText(LocalDate.now().toString());

        JPanel atas = new JPanel();

        atas.setOpaque(false);
        atas.setLayout(
                new BoxLayout(atas, BoxLayout.Y_AXIS));

        JLabel judul = Tampilan.judul("Laporan Penjualan");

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

        JPanel statistik = new JPanel(
                new GridLayout(1, 2, 15, 0));

        statistik.setOpaque(false);
        statistik.setAlignmentX(Component.LEFT_ALIGNMENT);

        statistik.add(kartu(
                "Total Transaksi", lblTransaksi));

        statistik.add(kartu(
                "Total Penjualan", lblPenjualan));

        atas.add(statistik);

        add(atas, BorderLayout.NORTH);
        add(new JScrollPane(tabel), BorderLayout.CENTER);

        JLabel informasi = new JLabel(
                "Laporan berdasarkan transaksi lunas " +
                        "dan tidak dibatalkan.");

        informasi.setForeground(Color.GRAY);

        add(informasi, BorderLayout.SOUTH);

        btnTampilkan.addActionListener(e -> muatData());

        muatData();
    }

    private JPanel kartu(String judul, JLabel nilai) {

        JPanel panel = new JPanel(
                new BorderLayout(5, 10));

        panel.setBackground(Color.WHITE);

        panel.setBorder(
                BorderFactory.createEmptyBorder(
                        15, 20, 15, 20));

        JLabel label = new JLabel(judul);

        label.setForeground(Color.GRAY);

        nilai.setFont(
                new Font("SansSerif", Font.BOLD, 25));

        nilai.setForeground(Tampilan.HIJAU);

        panel.add(label, BorderLayout.NORTH);
        panel.add(nilai, BorderLayout.CENTER);

        return panel;
    }

    private void muatData() {

        try {

            LocalDate awal =
                    LocalDate.parse(txtAwal.getText().trim());

            LocalDate akhir =
                    LocalDate.parse(txtAkhir.getText().trim());

            java.util.List<Object[]> data =
                    dao.getLaporanPenjualan(awal, akhir);

            model.setRowCount(0);

            long totalTransaksi = 0;
            double totalPenjualan = 0;

            for (Object[] baris : data) {

                int jumlah =
                        ((Number) baris[1]).intValue();

                double penjualan =
                        ((Number) baris[2]).doubleValue();

                totalTransaksi += jumlah;
                totalPenjualan += penjualan;

                model.addRow(new Object[]{
                        baris[0],
                        jumlah,
                        Tampilan.rupiah(penjualan)
                });
            }

            lblTransaksi.setText(
                    String.valueOf(totalTransaksi));

            lblPenjualan.setText(
                    Tampilan.rupiah(totalPenjualan));

        } catch (DateTimeParseException e) {

            Tampilan.error(this,
                    "Gunakan format tanggal yyyy-MM-dd");

        } catch (IllegalArgumentException | SQLException e) {

            Tampilan.error(this, e.getMessage());
        }
    }
}
