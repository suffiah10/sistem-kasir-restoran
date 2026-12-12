
package view;

import dao.MenuDAO;
import dao.AnalisisPenjualanDAO;

import model.User;
import model.Admin;
import model.Kasir;
import model.Manajer;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.sql.SQLException;
import java.util.List;

public class HalamanAplikasi {

    public static void daftarHalaman(
            DashboardFrame frame, User user) {

        frame.tambahHalaman("Dashboard",
                () -> dashboard(user));

        if (user instanceof Admin) {

            frame.tambahHalaman("Kelola Menu",
                    () -> new MenuPanel(true));

            frame.tambahHalaman("Kelola Akun",
                    () -> new AkunPanel(user));
        }

        if (user instanceof Kasir) {

            frame.tambahHalaman("Buat Transaksi",
                    () -> belumTersedia("Buat Transaksi"));

            frame.tambahHalaman("Antrean Pesanan",
                    () -> belumTersedia("Antrean Pesanan"));
        }

        frame.tambahHalaman("Daftar Menu",
                () -> new MenuPanel(false));

        frame.tambahHalaman("Riwayat Transaksi",
                () -> belumTersedia("Riwayat Transaksi"));

        frame.tambahHalaman("Menu Terlaris",
                () -> belumTersedia("Menu Terlaris"));

        if (user instanceof Admin ||
                user instanceof Manajer) {

            frame.tambahHalaman("Laporan Penjualan",
                    () -> belumTersedia("Laporan Penjualan"));

            frame.tambahHalaman("Moving Average",
                    () -> belumTersedia("Moving Average"));
        }
    }


    private static JPanel dashboard(User user) {

        JPanel panel = new JPanel(new BorderLayout(15, 15));

        panel.setBackground(Tampilan.BACKGROUND);

        String role = user instanceof Admin ? "Admin" :
                user instanceof Kasir ? "Kasir" : "Manajer";

        JPanel header = new JPanel();

        header.setOpaque(false);

        header.setLayout(
                new BoxLayout(header, BoxLayout.Y_AXIS));

        header.add(Tampilan.judul("Dashboard " + role));

        header.add(Box.createVerticalStrut(8));

        JLabel selamatDatang = new JLabel(
                "Selamat datang, " + user.getNama());

        selamatDatang.setFont(Tampilan.FONT);

        header.add(selamatDatang);

        panel.add(header, BorderLayout.NORTH);

        JPanel isi = new JPanel();

        isi.setOpaque(false);

        isi.setLayout(
                new BoxLayout(isi, BoxLayout.Y_AXIS));

        try {

            MenuDAO menuDAO = new MenuDAO();

            AnalisisPenjualanDAO analisisDAO =
                    new AnalisisPenjualanDAO();

            int jumlahMenu =
                    menuDAO.getMenuTersedia().size();

            int jumlahTransaksi = 0;
            double penjualan = 0;

            LocalDate hariIni = LocalDate.now();

            List<Object[]> laporan =
                    analisisDAO.getLaporanPenjualan(
                            hariIni, hariIni);

            for (Object[] baris : laporan) {

                jumlahTransaksi +=
                        ((Number) baris[1]).intValue();

                penjualan +=
                        ((Number) baris[2]).doubleValue();
            }

            JPanel statistik = new JPanel(
                    new GridLayout(1, 3, 15, 0));

            statistik.setOpaque(false);

            statistik.setAlignmentX(Component.LEFT_ALIGNMENT);

            statistik.setMaximumSize(
                    new Dimension(Integer.MAX_VALUE, 110));

            statistik.add(kartu(
                    "Menu Tersedia",
                    String.valueOf(jumlahMenu)));

            statistik.add(kartu(
                    "Transaksi Hari Ini",
                    String.valueOf(jumlahTransaksi)));

            if (user instanceof Admin ||
                    user instanceof Manajer) {

                statistik.add(kartu(
                        "Penjualan Hari Ini",
                        Tampilan.rupiah(penjualan)));

            } else {

                statistik.add(kartu(
                        "Status Sistem", "Aktif"));
            }

            isi.add(statistik);

        } catch (SQLException e) {

            JLabel error = new JLabel(
                    "Gagal memuat statistik database");

            error.setForeground(Tampilan.MERAH);

            isi.add(error);
        }

        isi.add(Box.createVerticalStrut(20));

        JPanel informasi = new JPanel();

        informasi.setBackground(Color.WHITE);

        informasi.setAlignmentX(Component.LEFT_ALIGNMENT);

        informasi.setBorder(
                BorderFactory.createEmptyBorder(
                        25, 25, 25, 25));

        informasi.setLayout(new BoxLayout(
                informasi, BoxLayout.Y_AXIS));

        informasi.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 180));

        JLabel judul = new JLabel(
                "Sistem Kasir Restoran");

        judul.setFont(new Font(
                "SansSerif", Font.BOLD, 20));

        informasi.add(judul);

        informasi.add(Box.createVerticalStrut(15));

        informasi.add(new JLabel(
                "Silakan pilih fitur pada menu navigasi."));

        informasi.add(Box.createVerticalStrut(8));

        informasi.add(new JLabel(
                "Pengelolaan pesanan menggunakan FIFO."));

        informasi.add(Box.createVerticalStrut(8));

        informasi.add(new JLabel(
                "Analisis penjualan menggunakan Moving Average."));

        isi.add(informasi);
        isi.add(Box.createVerticalGlue());

        panel.add(isi, BorderLayout.CENTER);

        return panel;
    }

    private static JPanel kartu(
            String judul, String nilai) {

        JPanel panel = new JPanel();

        panel.setBackground(Color.WHITE);

        panel.setBorder(
                BorderFactory.createEmptyBorder(
                        20, 15, 20, 15));

        panel.setLayout(
                new BoxLayout(panel, BoxLayout.Y_AXIS));

        JLabel label = new JLabel(judul);

        label.setFont(Tampilan.FONT);
        label.setForeground(Color.GRAY);

        JLabel angka = new JLabel(nilai);

        angka.setFont(new Font(
                "SansSerif", Font.BOLD, 23));

        angka.setForeground(Tampilan.TEKS);

        panel.add(label);
        panel.add(Box.createVerticalStrut(12));
        panel.add(angka);

        return panel;
    }

    private static JPanel belumTersedia(String nama) {

        JPanel panel = new JPanel(new BorderLayout());

        panel.setBackground(Tampilan.BACKGROUND);

        panel.add(Tampilan.judul(nama),
                BorderLayout.NORTH);

        panel.add(new JLabel(
                        "Halaman sedang dikembangkan.",
                        SwingConstants.CENTER),
                BorderLayout.CENTER);

        return panel;
    }
}
