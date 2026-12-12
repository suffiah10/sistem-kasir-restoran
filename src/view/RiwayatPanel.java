
package view;

import dao.AnalisisPenjualanDAO;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import java.awt.*;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class RiwayatPanel extends JPanel {

    private final AnalisisPenjualanDAO dao =
            new AnalisisPenjualanDAO();

    private final JTextField txtAwal = Tampilan.input();
    private final JTextField txtAkhir = Tampilan.input();
    private final JTextField txtCari = Tampilan.input();

    private final DefaultTableModel model =
            Tampilan.modelTabel(
                    "Kode Transaksi",
                    "Antrean",
                    "Waktu",
                    "Kasir",
                    "Total",
                    "Bayar",
                    "Kembalian",
                    "Pembayaran",
                    "Pesanan");

    private final JTable tabel = Tampilan.tabel(model);

    private final DateTimeFormatter format =
            DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

    public RiwayatPanel() {

        setLayout(new BorderLayout(10, 15));
        setBackground(Tampilan.BACKGROUND);

        JPanel atas = new JPanel();

        atas.setOpaque(false);
        atas.setLayout(
                new BoxLayout(atas, BoxLayout.Y_AXIS));

        JLabel judul =
                Tampilan.judul("Riwayat Transaksi");

        judul.setAlignmentX(Component.LEFT_ALIGNMENT);

        atas.add(judul);
        atas.add(Box.createVerticalStrut(15));

        JPanel filter = new JPanel(
                new GridLayout(2, 3, 10, 5));

        filter.setOpaque(false);
        filter.setAlignmentX(Component.LEFT_ALIGNMENT);

        filter.add(new JLabel("Tanggal Awal (yyyy-MM-dd)"));
        filter.add(new JLabel("Tanggal Akhir (yyyy-MM-dd)"));
        filter.add(new JLabel("Cari Kode / Kasir"));

        filter.add(txtAwal);
        filter.add(txtAkhir);
        filter.add(txtCari);

        atas.add(filter);
        atas.add(Box.createVerticalStrut(10));

        JPanel aksi = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 8, 0));

        aksi.setOpaque(false);
        aksi.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton btnFilter = Tampilan.tombol(
                "Filter", Tampilan.BIRU);

        JButton btnReset = Tampilan.tombol(
                "Tampilkan Semua", Tampilan.NAVY);

        JButton btnDetail = Tampilan.tombol(
                "Lihat Detail", Tampilan.HIJAU);

        aksi.add(btnFilter);
        aksi.add(btnReset);
        aksi.add(btnDetail);

        atas.add(aksi);

        add(atas, BorderLayout.NORTH);
        add(new JScrollPane(tabel), BorderLayout.CENTER);

        btnFilter.addActionListener(e -> muatData());

        txtCari.addActionListener(e -> muatData());

        btnReset.addActionListener(e -> {

            txtAwal.setText("");
            txtAkhir.setText("");
            txtCari.setText("");

            muatData();
        });

        btnDetail.addActionListener(e -> lihatDetail());

        muatData();
    }

    private void muatData() {

        try {

            LocalDate awal = txtAwal.getText().trim().isEmpty()
                    ? null
                    : LocalDate.parse(txtAwal.getText().trim());

            LocalDate akhir = txtAkhir.getText().trim().isEmpty()
                    ? null
                    : LocalDate.parse(txtAkhir.getText().trim());

            if (awal != null && akhir != null
                    && awal.isAfter(akhir)) {

                Tampilan.error(this,
                        "Rentang tanggal tidak valid");

                return;
            }

            String cari = txtCari.getText()
                    .trim().toLowerCase(java.util.Locale.ROOT);

            java.util.List<Object[]> data =
                    dao.getRiwayatTransaksi();

            model.setRowCount(0);

            for (Object[] baris : data) {

                Timestamp waktu = (Timestamp) baris[2];

                LocalDate tanggal = waktu
                        .toLocalDateTime().toLocalDate();

                if (awal != null && tanggal.isBefore(awal)) {
                    continue;
                }

                if (akhir != null && tanggal.isAfter(akhir)) {
                    continue;
                }

                String kode = baris[0].toString()
                        .toLowerCase(java.util.Locale.ROOT);

                String kasir = baris[3].toString()
                        .toLowerCase(java.util.Locale.ROOT);

                if (!kode.contains(cari)
                        && !kasir.contains(cari)) {
                    continue;
                }

                model.addRow(new Object[]{
                        baris[0],
                        baris[1],
                        waktu.toLocalDateTime().format(format),
                        baris[3],
                        Tampilan.rupiah(
                                ((Number) baris[4]).doubleValue()),
                        Tampilan.rupiah(
                                ((Number) baris[5]).doubleValue()),
                        Tampilan.rupiah(
                                ((Number) baris[6]).doubleValue()),
                        baris[7],
                        baris[8]
                });
            }

        } catch (java.time.format.DateTimeParseException e) {

            Tampilan.error(this,
                    "Gunakan format tanggal yyyy-MM-dd");

        } catch (SQLException e) {

            Tampilan.error(this,
                    "Gagal memuat riwayat:\n" + e.getMessage());
        }
    }

    private void lihatDetail() {

        int baris = tabel.getSelectedRow();

        if (baris == -1) {

            Tampilan.error(this,
                    "Pilih transaksi terlebih dahulu");

            return;
        }

        int index = tabel.convertRowIndexToModel(baris);

        String kode = model.getValueAt(index, 0).toString();

        try {

            DefaultTableModel detailModel =
                    Tampilan.modelTabel(
                            "ID Menu",
                            "Nama Menu",
                            "Jumlah",
                            "Harga Satuan",
                            "Subtotal");

            for (Object[] detail : dao.getDetailRiwayat(kode)) {

                detailModel.addRow(new Object[]{
                        detail[0],
                        detail[1],
                        detail[2],
                        Tampilan.rupiah(
                                ((Number) detail[3]).doubleValue()),
                        Tampilan.rupiah(
                                ((Number) detail[4]).doubleValue())
                });
            }

            JPanel panel = new JPanel(
                    new BorderLayout(10, 10));

            panel.add(new JLabel("Kode Transaksi: " + kode),
                    BorderLayout.NORTH);

            JScrollPane scroll = new JScrollPane(
                    Tampilan.tabel(detailModel));

            scroll.setPreferredSize(new Dimension(650, 250));

            panel.add(scroll, BorderLayout.CENTER);

            panel.add(new JLabel(
                            "Total: " + model.getValueAt(index, 4)),
                    BorderLayout.SOUTH);

            JOptionPane.showMessageDialog(
                    this,
                    panel,
                    "Detail Transaksi",
                    JOptionPane.INFORMATION_MESSAGE);

        } catch (SQLException e) {

            Tampilan.error(this, e.getMessage());
        }
    }
}
