
package view;

import dao.TransaksiDAO;

import model.AntreanPesanan;
import model.Transaksi;
import model.DetailTransaksi;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import java.awt.*;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class AntreanPanel extends JPanel {

    private final TransaksiDAO transaksiDAO =
            new TransaksiDAO();

    private final AntreanPesanan antrean =
            new AntreanPesanan();

    private List<Transaksi> daftar =
            new ArrayList<>();

    private final DefaultTableModel model =
            Tampilan.modelTabel(
                    "No. Antrean",
                    "Kode Transaksi",
                    "Waktu",
                    "Total",
                    "Status");

    private final JTable tabel =
            Tampilan.tabel(model);

    private final JLabel lblMenunggu =
            new JLabel("0");

    private final JLabel lblDiproses =
            new JLabel("-");

    private final JButton btnProses =
            Tampilan.tombol(
                    "Proses Berikutnya", Tampilan.BIRU);

    private final JButton btnSelesai =
            Tampilan.tombol(
                    "Selesaikan Pesanan", Tampilan.HIJAU);

    public AntreanPanel() {

        setLayout(new BorderLayout(10, 15));

        setBackground(Tampilan.BACKGROUND);

        JPanel atas = new JPanel();

        atas.setOpaque(false);

        atas.setLayout(
                new BoxLayout(atas, BoxLayout.Y_AXIS));

        JLabel judul =
                Tampilan.judul("Antrean Pesanan");

        judul.setAlignmentX(
                Component.LEFT_ALIGNMENT);

        atas.add(judul);

        atas.add(Box.createVerticalStrut(15));

        JPanel statistik = new JPanel(
                new GridLayout(1, 2, 15, 0));

        statistik.setOpaque(false);

        statistik.setAlignmentX(
                Component.LEFT_ALIGNMENT);

        statistik.add(kartu(
                "Pesanan Menunggu", lblMenunggu));

        statistik.add(kartu(
                "Sedang Diproses", lblDiproses));

        atas.add(statistik);

        atas.add(Box.createVerticalStrut(15));

        JPanel aksi = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 8, 0));

        aksi.setOpaque(false);

        aksi.setAlignmentX(
                Component.LEFT_ALIGNMENT);

        JButton btnDetail = Tampilan.tombol(
                "Lihat Detail", Tampilan.NAVY);

        JButton btnRefresh = Tampilan.tombol(
                "Refresh", Tampilan.NAVY);

        aksi.add(btnProses);
        aksi.add(btnSelesai);
        aksi.add(btnDetail);
        aksi.add(btnRefresh);

        atas.add(aksi);

        add(atas, BorderLayout.NORTH);

        add(new JScrollPane(tabel),
                BorderLayout.CENTER);

        JLabel informasi = new JLabel(
                "FIFO: pesanan yang masuk pertama " +
                        "akan diproses terlebih dahulu.");

        informasi.setForeground(Color.GRAY);

        add(informasi, BorderLayout.SOUTH);

        btnProses.addActionListener(
                e -> prosesBerikutnya());

        btnSelesai.addActionListener(
                e -> selesaikanPesanan());

        btnDetail.addActionListener(
                e -> lihatDetail());

        btnRefresh.addActionListener(
                e -> muatAntrean());

        muatAntrean();
    }

    private JPanel kartu(String judul, JLabel nilai) {

        JPanel panel = new JPanel();

        panel.setBackground(Color.WHITE);

        panel.setBorder(
                BorderFactory.createEmptyBorder(
                        15, 20, 15, 20));

        panel.setLayout(
                new BoxLayout(panel, BoxLayout.Y_AXIS));

        JLabel label = new JLabel(judul);

        label.setFont(Tampilan.FONT);
        label.setForeground(Color.GRAY);

        nilai.setFont(new Font(
                "SansSerif", Font.BOLD, 28));

        nilai.setForeground(Tampilan.TEKS);

        panel.add(label);
        panel.add(Box.createVerticalStrut(10));
        panel.add(nilai);

        return panel;
    }

    private boolean muatAntrean() {

        try {

            daftar = transaksiDAO.getAntreanAktif();

            antrean.muatAntrean(daftar);

            model.setRowCount(0);

            DateTimeFormatter format =
                    DateTimeFormatter.ofPattern(
                            "dd-MM-yyyy HH:mm");

            for (Transaksi transaksi : daftar) {

                model.addRow(new Object[]{
                        String.format("%03d",
                                transaksi.getNomorAntrean()),

                        transaksi.getKodeTransaksi(),

                        transaksi.getWaktuTransaksi()
                                .format(format),

                        Tampilan.rupiah(
                                transaksi.getTotalHarga()),

                        transaksi.getStatusPesanan()
                });
            }

            lblMenunggu.setText(
                    String.valueOf(
                            antrean.getJumlahAntrean()));

            Transaksi aktif =
                    antrean.getPesananDiproses();

            if (aktif == null) {

                lblDiproses.setText("-");

            } else {

                lblDiproses.setText(
                        String.format("%03d",
                                aktif.getNomorAntrean()));
            }

            btnProses.setEnabled(
                    aktif == null && !antrean.isKosong());

            btnSelesai.setEnabled(aktif != null);

            return true;

        } catch (SQLException |
                 IllegalStateException e) {

            btnProses.setEnabled(false);
            btnSelesai.setEnabled(false);

            Tampilan.error(this,
                    "Gagal memuat antrean:\n" +
                            e.getMessage());

            return false;
        }
    }

    private void prosesBerikutnya() {

        if (!muatAntrean()) {
            return;
        }

        if (antrean.getPesananDiproses() != null) {

            Tampilan.error(this,
                    "Selesaikan pesanan sebelumnya");

            return;
        }

        Transaksi berikutnya =
                antrean.lihatPesananBerikutnya();

        if (berikutnya == null) {

            Tampilan.pesan(this, "Antrean kosong");

            return;
        }

        try {

            boolean berhasil =
                    transaksiDAO.ubahStatusPesanan(
                            berikutnya.getIdTransaksi(),
                            "diproses");

            if (berhasil) {

                antrean.ambilAntrean();

                muatAntrean();

                Tampilan.pesan(this,
                        "Pesanan nomor " +
                                berikutnya.getNomorAntrean() +
                                " sedang diproses");

            } else {

                Tampilan.error(this,
                        "Status pesanan gagal diperbarui");

                muatAntrean();
            }

        } catch (SQLException e) {

            Tampilan.error(this, e.getMessage());
        }
    }

    private void selesaikanPesanan() {

        if (!muatAntrean()) {
            return;
        }

        Transaksi aktif =
                antrean.getPesananDiproses();

        if (aktif == null) {

            Tampilan.pesan(this,
                    "Tidak ada pesanan diproses");

            return;
        }

        int pilihan = JOptionPane.showConfirmDialog(
                this,
                "Selesaikan pesanan nomor " +
                        aktif.getNomorAntrean() + "?",
                "Konfirmasi",
                JOptionPane.YES_NO_OPTION);

        if (pilihan != JOptionPane.YES_OPTION) {
            return;
        }

        try {

            boolean berhasil =
                    transaksiDAO.ubahStatusPesanan(
                            aktif.getIdTransaksi(),
                            "selesai");

            if (berhasil) {

                antrean.selesaikanPesanan();

                muatAntrean();

                Tampilan.pesan(this,
                        "Pesanan berhasil diselesaikan");

            } else {

                Tampilan.error(this,
                        "Gagal menyelesaikan pesanan");

                muatAntrean();
            }

        } catch (SQLException e) {

            Tampilan.error(this, e.getMessage());
        }
    }

    private void lihatDetail() {

        int baris = tabel.getSelectedRow();

        if (baris == -1) {

            Tampilan.error(this,
                    "Pilih pesanan terlebih dahulu");

            return;
        }

        Transaksi transaksi = daftar.get(
                tabel.convertRowIndexToModel(baris));

        DefaultTableModel detailModel =
                Tampilan.modelTabel(
                        "Nama Menu",
                        "Jumlah",
                        "Harga",
                        "Subtotal");

        for (DetailTransaksi detail :
                transaksi.getDaftarDetail()) {

            detailModel.addRow(new Object[]{
                    detail.getMenu().getNamaMenu(),
                    detail.getJumlah(),
                    Tampilan.rupiah(
                            detail.getHargaSatuan()),
                    Tampilan.rupiah(
                            detail.getSubtotal())
            });
        }

        JTable detailTable =
                Tampilan.tabel(detailModel);

        JPanel panel = new JPanel(
                new BorderLayout(10, 10));

        panel.add(new JLabel(
                        "Nomor Antrean: " +
                                transaksi.getNomorAntrean()),
                BorderLayout.NORTH);

        JScrollPane scroll =
                new JScrollPane(detailTable);

        scroll.setPreferredSize(
                new Dimension(550, 220));

        panel.add(scroll, BorderLayout.CENTER);

        panel.add(new JLabel(
                        "Total: " + Tampilan.rupiah(
                                transaksi.getTotalHarga())),
                BorderLayout.SOUTH);

        JOptionPane.showMessageDialog(
                this,
                panel,
                "Detail Pesanan",
                JOptionPane.INFORMATION_MESSAGE);
    }
}
