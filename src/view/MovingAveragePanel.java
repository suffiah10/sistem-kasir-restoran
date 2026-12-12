
package view;

import dao.AnalisisPenjualanDAO;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;

public class MovingAveragePanel extends JPanel {

    private final AnalisisPenjualanDAO dao =
            new AnalisisPenjualanDAO();

    private final JTextField txtAwal = Tampilan.input();
    private final JTextField txtAkhir = Tampilan.input();

    private final JSpinner spPeriode = new JSpinner(
            new SpinnerNumberModel(3, 1, 365, 1));

    private final GrafikPenjualan grafik =
            new GrafikPenjualan();

    private final JLabel lblInformasi = new JLabel(" ");

    private final DefaultTableModel model =
            Tampilan.modelTabel(
                    "Tanggal",
                    "Penjualan Aktual",
                    "Moving Average");

    private final JTable tabel = Tampilan.tabel(model);

    public MovingAveragePanel() {

        setLayout(new BorderLayout(10, 15));
        setBackground(Tampilan.BACKGROUND);

        txtAwal.setText(
                LocalDate.now().minusDays(6).toString());

        txtAkhir.setText(LocalDate.now().toString());

        JPanel atas = new JPanel();

        atas.setOpaque(false);
        atas.setLayout(
                new BoxLayout(atas, BoxLayout.Y_AXIS));

        JLabel judul = Tampilan.judul(
                "Analisis Moving Average");

        judul.setAlignmentX(Component.LEFT_ALIGNMENT);

        atas.add(judul);
        atas.add(Box.createVerticalStrut(15));

        JPanel filter = new JPanel(
                new GridLayout(2, 4, 10, 5));

        filter.setOpaque(false);
        filter.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton btnHitung = Tampilan.tombol(
                "Hitung", Tampilan.HIJAU);

        filter.add(new JLabel("Tanggal Awal"));
        filter.add(new JLabel("Tanggal Akhir"));
        filter.add(new JLabel("Periode (Hari)"));
        filter.add(new JLabel(""));

        filter.add(txtAwal);
        filter.add(txtAkhir);
        filter.add(spPeriode);
        filter.add(btnHitung);

        atas.add(filter);
        atas.add(Box.createVerticalStrut(10));

        JLabel format = new JLabel(
                "Format tanggal: yyyy-MM-dd");

        format.setForeground(Color.GRAY);
        format.setAlignmentX(Component.LEFT_ALIGNMENT);

        atas.add(format);

        add(atas, BorderLayout.NORTH);

        JScrollPane scrollTabel =
                new JScrollPane(tabel);

        scrollTabel.setMinimumSize(
                new Dimension(100, 100));

        grafik.setMinimumSize(
                new Dimension(100, 150));

        JSplitPane isi = new JSplitPane(
                JSplitPane.VERTICAL_SPLIT,
                grafik,
                scrollTabel);

        isi.setResizeWeight(0.60);
        isi.setDividerSize(6);
        isi.setBorder(null);

        add(isi, BorderLayout.CENTER);

        lblInformasi.setForeground(Color.DARK_GRAY);

        add(lblInformasi, BorderLayout.SOUTH);

        btnHitung.addActionListener(e -> hitungAnalisis());

        hitungAnalisis();
    }

    private void hitungAnalisis() {

        try {

            LocalDate awal =
                    LocalDate.parse(txtAwal.getText().trim());

            LocalDate akhir =
                    LocalDate.parse(txtAkhir.getText().trim());

            int periode = (Integer) spPeriode.getValue();

            if (awal.isAfter(akhir)) {

                Tampilan.error(this,
                        "Rentang tanggal tidak valid");

                return;
            }

            long jumlahHari =
                    ChronoUnit.DAYS.between(awal, akhir) + 1;

            if (jumlahHari > 366) {

                Tampilan.error(this,
                        "Rentang analisis maksimal 366 hari");

                return;
            }

            if (periode > jumlahHari) {

                Tampilan.error(this,
                        "Periode melebihi jumlah hari yang dipilih");

                return;
            }

            java.util.List<Object[]> data =
                    dao.getMovingAverage(
                            awal, akhir, periode);

            model.setRowCount(0);

            Double hasilTerakhir = null;

            for (Object[] baris : data) {

                double aktual =
                        ((Number) baris[1]).doubleValue();

                String hasil = "-";

                if (baris[2] != null) {

                    hasilTerakhir =
                            ((Number) baris[2]).doubleValue();

                    hasil = Tampilan.rupiah(hasilTerakhir);
                }

                model.addRow(new Object[]{
                        baris[0],
                        Tampilan.rupiah(aktual),
                        hasil
                });
            }

            grafik.setData(data);

            if (hasilTerakhir != null) {

                lblInformasi.setText(
                        "Moving Average " + periode +
                                " hari terakhir: " +
                                Tampilan.rupiah(hasilTerakhir));

            } else {

                lblInformasi.setText(
                        "Data belum mencukupi");
            }

        } catch (DateTimeParseException e) {

            Tampilan.error(this,
                    "Gunakan format tanggal yyyy-MM-dd");

        } catch (IllegalArgumentException | SQLException e) {

            Tampilan.error(this, e.getMessage());
        }
    }
}
