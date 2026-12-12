
package view;

import dao.MenuDAO;
import dao.TransaksiDAO;

import model.Kasir;
import model.Menu;
import model.Transaksi;
import model.DetailTransaksi;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.regex.Pattern;

public class TransaksiPanel extends JPanel {

    private final Kasir kasir;

    private final MenuDAO menuDAO = new MenuDAO();

    private final TransaksiDAO transaksiDAO =
            new TransaksiDAO();

    private List<Menu> daftarMenu = new ArrayList<>();

    private final List<DetailTransaksi> keranjang =
            new ArrayList<>();

    private final DefaultTableModel modelMenu =
            Tampilan.modelTabel(
                    "ID Menu", "Nama Menu", "Harga");

    private final DefaultTableModel modelKeranjang =
            Tampilan.modelTabel(
                    "Menu", "Jumlah", "Subtotal");

    private final JTable tabelMenu =
            Tampilan.tabel(modelMenu);

    private final JTable tabelKeranjang =
            Tampilan.tabel(modelKeranjang);

    private final JTextField txtCari =
            Tampilan.input();

    private final JTextField txtBayar =
            Tampilan.input();

    private final JSpinner spJumlah = new JSpinner(
            new SpinnerNumberModel(1, 1, 999, 1));

    private final JLabel lblTotal =
            new JLabel("Rp0");

    private final JLabel lblKembalian =
            new JLabel("Rp0");

    private final TableRowSorter<DefaultTableModel> sorter =
            new TableRowSorter<>(modelMenu);

    public TransaksiPanel(Kasir kasir) {

        this.kasir = kasir;

        setLayout(new BorderLayout(15, 15));

        setBackground(Tampilan.BACKGROUND);

        add(Tampilan.judul("Buat Transaksi"),
                BorderLayout.NORTH);

        JPanel isi = new JPanel(
                new GridLayout(1, 2, 15, 0));

        isi.setOpaque(false);

        isi.add(panelMenu());
        isi.add(panelKeranjang());

        add(isi, BorderLayout.CENTER);

        tabelMenu.setRowSorter(sorter);

        txtCari.getDocument().addDocumentListener(
                new DocumentListener() {

                    public void insertUpdate(DocumentEvent e) {
                        cariMenu();
                    }

                    public void removeUpdate(DocumentEvent e) {
                        cariMenu();
                    }

                    public void changedUpdate(DocumentEvent e) {
                        cariMenu();
                    }
                });

        txtBayar.getDocument().addDocumentListener(
                new DocumentListener() {

                    public void insertUpdate(DocumentEvent e) {
                        hitungKembalian();
                    }

                    public void removeUpdate(DocumentEvent e) {
                        hitungKembalian();
                    }

                    public void changedUpdate(DocumentEvent e) {
                        hitungKembalian();
                    }
                });

        muatMenu();
    }

    private JPanel panelMenu() {

        JPanel panel = new JPanel(
                new BorderLayout(10, 10));

        panel.setBackground(Color.WHITE);

        panel.setBorder(
                BorderFactory.createEmptyBorder(
                        15, 15, 15, 15));

        JPanel atas = new JPanel(
                new BorderLayout(5, 10));

        atas.setOpaque(false);

        JLabel judul = new JLabel("Daftar Menu");
        judul.setFont(Tampilan.FONT_BOLD);

        atas.add(judul, BorderLayout.NORTH);

        JPanel cari = new JPanel(
                new BorderLayout(5, 0));

        cari.setOpaque(false);

        JButton btnRefresh = Tampilan.tombol(
                "Refresh", Tampilan.NAVY);

        cari.add(txtCari, BorderLayout.CENTER);
        cari.add(btnRefresh, BorderLayout.EAST);

        atas.add(cari, BorderLayout.CENTER);

        panel.add(atas, BorderLayout.NORTH);

        panel.add(new JScrollPane(tabelMenu),
                BorderLayout.CENTER);

        JPanel bawah = new JPanel(
                new FlowLayout(FlowLayout.LEFT));

        bawah.setOpaque(false);

        JButton btnTambah = Tampilan.tombol(
                "Tambah Pesanan", Tampilan.HIJAU);

        bawah.add(new JLabel("Jumlah:"));
        bawah.add(spJumlah);
        bawah.add(btnTambah);

        panel.add(bawah, BorderLayout.SOUTH);

        btnRefresh.addActionListener(e -> muatMenu());

        btnTambah.addActionListener(
                e -> tambahPesanan());

        return panel;
    }

    private JPanel panelKeranjang() {

        JPanel panel = new JPanel(
                new BorderLayout(10, 10));

        panel.setBackground(Color.WHITE);

        panel.setBorder(
                BorderFactory.createEmptyBorder(
                        15, 15, 15, 15));

        JLabel judul = new JLabel("Keranjang Pesanan");
        judul.setFont(Tampilan.FONT_BOLD);

        panel.add(judul, BorderLayout.NORTH);

        panel.add(new JScrollPane(tabelKeranjang),
                BorderLayout.CENTER);

        JPanel bawah = new JPanel();

        bawah.setOpaque(false);

        bawah.setLayout(
                new BoxLayout(bawah, BoxLayout.Y_AXIS));

        JPanel aksi = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 5, 5));

        aksi.setOpaque(false);
        aksi.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton btnUbah = Tampilan.tombol(
                "Ubah Jumlah", Tampilan.BIRU);

        JButton btnHapus = Tampilan.tombol(
                "Hapus", Tampilan.MERAH);

        JButton btnReset = Tampilan.tombol(
                "Reset", Tampilan.NAVY);

        aksi.add(btnUbah);
        aksi.add(btnHapus);
        aksi.add(btnReset);

        bawah.add(aksi);

        bawah.add(Box.createVerticalStrut(10));

        JPanel pembayaran = new JPanel(
                new GridLayout(3, 2, 8, 8));

        pembayaran.setOpaque(false);

        pembayaran.setAlignmentX(
                Component.LEFT_ALIGNMENT);

        lblTotal.setFont(new Font(
                "SansSerif", Font.BOLD, 22));

        lblTotal.setForeground(Tampilan.HIJAU);

        lblKembalian.setFont(Tampilan.FONT_BOLD);

        pembayaran.add(new JLabel("Total Bayar"));
        pembayaran.add(lblTotal);

        pembayaran.add(new JLabel("Jumlah Bayar"));
        pembayaran.add(txtBayar);

        pembayaran.add(new JLabel("Kembalian"));
        pembayaran.add(lblKembalian);

        bawah.add(pembayaran);

        bawah.add(Box.createVerticalStrut(15));

        JButton btnBayar = Tampilan.tombol(
                "Proses Pembayaran", Tampilan.HIJAU);

        btnBayar.setAlignmentX(
                Component.LEFT_ALIGNMENT);

        btnBayar.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 42));

        bawah.add(btnBayar);

        panel.add(bawah, BorderLayout.SOUTH);

        btnUbah.addActionListener(
                e -> ubahJumlah());

        btnHapus.addActionListener(
                e -> hapusPesanan());

        btnReset.addActionListener(
                e -> resetPesanan());

        btnBayar.addActionListener(
                e -> prosesPembayaran());

        return panel;
    }

    private void muatMenu() {

        try {

            daftarMenu = menuDAO.getMenuTersedia();

            modelMenu.setRowCount(0);

            for (Menu menu : daftarMenu) {

                modelMenu.addRow(new Object[]{
                        menu.getIdMenu(),
                        menu.getNamaMenu(),
                        Tampilan.rupiah(menu.getHarga())
                });
            }

        } catch (SQLException e) {

            Tampilan.error(this,
                    "Gagal memuat menu:\n" +
                            e.getMessage());
        }
    }

    private void cariMenu() {

        String kata = txtCari.getText().trim();

        if (kata.isEmpty()) {

            sorter.setRowFilter(null);

        } else {

            sorter.setRowFilter(
                    RowFilter.regexFilter(
                            "(?i)" + Pattern.quote(kata),
                            0, 1));
        }
    }

    private void tambahPesanan() {

        int baris = tabelMenu.getSelectedRow();

        if (baris == -1) {

            Tampilan.error(this,
                    "Pilih menu terlebih dahulu");

            return;
        }

        int index =
                tabelMenu.convertRowIndexToModel(baris);

        Menu menu = daftarMenu.get(index);

        int jumlah = (Integer) spJumlah.getValue();

        for (DetailTransaksi detail : keranjang) {

            if (detail.getMenu().getIdMenu()
                    .equals(menu.getIdMenu())) {

                int jumlahBaru =
                        detail.getJumlah() + jumlah;

                if (jumlahBaru > 999) {

                    Tampilan.error(this,
                            "Jumlah maksimal 999");

                    return;
                }

                detail.ubahJumlah(jumlahBaru);

                muatKeranjang();

                spJumlah.setValue(1);

                return;
            }
        }

        keranjang.add(
                new DetailTransaksi(0, menu, jumlah));

        muatKeranjang();

        spJumlah.setValue(1);
    }

    private void muatKeranjang() {

        modelKeranjang.setRowCount(0);

        for (DetailTransaksi detail : keranjang) {

            modelKeranjang.addRow(new Object[]{
                    detail.getMenu().getNamaMenu(),
                    detail.getJumlah(),
                    Tampilan.rupiah(detail.getSubtotal())
            });
        }

        lblTotal.setText(
                Tampilan.rupiah(hitungTotal()));

        hitungKembalian();
    }

    private double hitungTotal() {

        double total = 0;

        for (DetailTransaksi detail : keranjang) {

            total += detail.getSubtotal();
        }

        return total;
    }

    private void hitungKembalian() {

        try {

            double bayar = Double.parseDouble(
                    txtBayar.getText().trim());

            if (!Double.isFinite(bayar)) {

                lblKembalian.setText("Rp0");
                return;
            }

            double kembali = bayar - hitungTotal();

            lblKembalian.setText(
                    Tampilan.rupiah(
                            Math.max(0, kembali)));

        } catch (NumberFormatException e) {

            lblKembalian.setText("Rp0");
        }
    }

    private void ubahJumlah() {

        int baris = tabelKeranjang.getSelectedRow();

        if (baris == -1) {

            Tampilan.error(this,
                    "Pilih pesanan terlebih dahulu");

            return;
        }

        DetailTransaksi detail =
                keranjang.get(baris);

        JSpinner jumlah = new JSpinner(
                new SpinnerNumberModel(
                        detail.getJumlah(), 1, 999, 1));

        int pilihan = JOptionPane.showConfirmDialog(
                this,
                jumlah,
                "Ubah Jumlah Pesanan",
                JOptionPane.OK_CANCEL_OPTION);

        if (pilihan == JOptionPane.OK_OPTION) {

            detail.ubahJumlah(
                    (Integer) jumlah.getValue());

            muatKeranjang();
        }
    }

    private void hapusPesanan() {

        int baris = tabelKeranjang.getSelectedRow();

        if (baris == -1) {

            Tampilan.error(this,
                    "Pilih pesanan terlebih dahulu");

            return;
        }

        keranjang.remove(baris);

        muatKeranjang();
    }

    private void resetPesanan() {

        if (keranjang.isEmpty()) {
            return;
        }

        int pilihan = JOptionPane.showConfirmDialog(
                this,
                "Kosongkan seluruh pesanan?",
                "Konfirmasi",
                JOptionPane.YES_NO_OPTION);

        if (pilihan == JOptionPane.YES_OPTION) {

            kosongkanKeranjang();
        }
    }

    private void kosongkanKeranjang() {

        keranjang.clear();

        txtBayar.setText("");

        spJumlah.setValue(1);

        muatKeranjang();
    }

    private void prosesPembayaran() {

        if (keranjang.isEmpty()) {

            Tampilan.error(this,
                    "Keranjang pesanan masih kosong");

            return;
        }

        try {

            double bayar = Double.parseDouble(
                    txtBayar.getText().trim());

            if (!Double.isFinite(bayar)
                    || bayar < hitungTotal()
                    || bayar > 9999999999.99
                    || hitungTotal() > 9999999999.99) {

                Tampilan.error(this,
                        "Jumlah pembayaran tidak valid " +
                                "atau uang tidak mencukupi");

                return;
            }

            // Periksa kembali menu sebelum pembayaran
            List<Menu> menuTerbaru =
                    menuDAO.getMenuTersedia();

            for (DetailTransaksi detail : keranjang) {

                Menu ditemukan = null;

                for (Menu menu : menuTerbaru) {

                    if (menu.getIdMenu().equals(
                            detail.getMenu().getIdMenu())) {

                        ditemukan = menu;
                        break;
                    }
                }

                if (ditemukan == null ||
                        Double.compare(
                                ditemukan.getHarga(),
                                detail.getHargaSatuan()) != 0) {

                    Tampilan.error(this,
                            "Harga atau ketersediaan menu " +
                                    "berubah. Silakan reset pesanan " +
                                    "dan refresh daftar menu.");

                    return;
                }
            }

            int pilihan = JOptionPane.showConfirmDialog(
                    this,
                    "Total: " +
                            Tampilan.rupiah(hitungTotal()) +
                            "\nBayar: " +
                            Tampilan.rupiah(bayar) +
                            "\nKembalian: " +
                            Tampilan.rupiah(
                                    bayar - hitungTotal()) +
                            "\n\nKonfirmasi pembayaran?",
                    "Pembayaran",
                    JOptionPane.YES_NO_OPTION);

            if (pilihan != JOptionPane.YES_OPTION) {
                return;
            }

            int nomorAntrean =
                    transaksiDAO.getNomorAntreanBerikutnya();

            String kodeTransaksi = "TRX-" +
                    UUID.randomUUID().toString()
                            .replace("-", "")
                            .substring(0, 20)
                            .toUpperCase();

            Transaksi transaksi = new Transaksi(
                    0, kasir, kodeTransaksi, nomorAntrean);

            for (DetailTransaksi detail : keranjang) {

                transaksi.tambahDetail(
                        detail.getMenu(),
                        detail.getJumlah());
            }

            if (!transaksi.prosesPembayaran(bayar)) {

                Tampilan.error(this,
                        "Pembayaran gagal");

                return;
            }

            int idTransaksi =
                    transaksiDAO.simpanTransaksi(transaksi);

            transaksi.setIdTransaksi(idTransaksi);

            kosongkanKeranjang();

            tampilkanStruk(transaksi);

            muatMenu();

        } catch (NumberFormatException e) {

            Tampilan.error(this,
                    "Jumlah bayar harus berupa angka");

        } catch (SQLException e) {

            Tampilan.error(this,
                    "Gagal menyimpan transaksi:\n" +
                            e.getMessage());

        } catch (IllegalArgumentException |
                 IllegalStateException e) {

            Tampilan.error(this, e.getMessage());
        }
    }

    private void tampilkanStruk(Transaksi transaksi) {

        StringBuilder struk = new StringBuilder();

        struk.append("       SISTEM KASIR RESTORAN\n");
        struk.append("================================\n");

        struk.append("Kode: ")
                .append(transaksi.getKodeTransaksi())
                .append("\n");

        struk.append("Nomor antrean: ")
                .append(transaksi.getNomorAntrean())
                .append("\n");

        struk.append("Kasir: ")
                .append(kasir.getNama())
                .append("\n");

        struk.append("================================\n");

        for (DetailTransaksi detail :
                transaksi.getDaftarDetail()) {

            struk.append(detail.getMenu().getNamaMenu())
                    .append("\n");

            struk.append(detail.getJumlah())
                    .append(" x ")
                    .append(Tampilan.rupiah(
                            detail.getHargaSatuan()))
                    .append(" = ")
                    .append(Tampilan.rupiah(
                            detail.getSubtotal()))
                    .append("\n");
        }

        struk.append("================================\n");

        struk.append("Total     : ")
                .append(Tampilan.rupiah(
                        transaksi.getTotalHarga()))
                .append("\n");

        struk.append("Bayar     : ")
                .append(Tampilan.rupiah(
                        transaksi.getJumlahBayar()))
                .append("\n");

        struk.append("Kembalian : ")
                .append(Tampilan.rupiah(
                        transaksi.getKembalian()))
                .append("\n");

        struk.append("Status    : LUNAS\n");

        struk.append("================================\n");
        struk.append("Pesanan masuk antrean FIFO.\n");
        struk.append("          Terima kasih!");

        JTextArea area = new JTextArea(
                struk.toString(), 20, 36);

        area.setEditable(false);

        area.setFont(new Font(
                "Monospaced", Font.PLAIN, 13));

        area.setCaretPosition(0);

        JOptionPane.showMessageDialog(
                this,
                new JScrollPane(area),
                "Pembayaran Berhasil",
                JOptionPane.INFORMATION_MESSAGE);
    }
}
