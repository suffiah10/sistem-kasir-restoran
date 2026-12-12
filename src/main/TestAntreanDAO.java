
package main;

import dao.TransaksiDAO;
import model.AntreanPesanan;
import model.Transaksi;

import java.sql.SQLException;
import java.util.Scanner;

public class TestAntreanDAO {

    public static void main(String[] args) {

        TransaksiDAO dao = new TransaksiDAO();
        AntreanPesanan antrean = new AntreanPesanan();
        Scanner input = new Scanner(System.in);

        try {

            boolean berjalan = true;

            while (berjalan) {

                antrean.muatAntrean(dao.getAntreanAktif());

                System.out.println("\n=== ANTREAN PESANAN ===");

                Transaksi aktif =
                        antrean.getPesananDiproses();

                if (aktif != null) {

                    System.out.println("Sedang diproses: " +
                            aktif.getNomorAntrean());

                } else {

                    System.out.println(
                            "Tidak ada pesanan diproses");
                }

                System.out.println("Jumlah antrean: " +
                        antrean.getJumlahAntrean());

                antrean.lihatAntrean();

                System.out.println("\n1. Proses pesanan berikutnya");
                System.out.println("2. Selesaikan pesanan");
                System.out.println("0. Keluar");
                System.out.print("Pilihan: ");

                String pilihan = input.nextLine();

                switch (pilihan) {

                    case "1":

                        if (antrean.getPesananDiproses() != null) {

                            System.out.println(
                                    "Selesaikan pesanan sebelumnya");
                            break;
                        }

                        Transaksi berikutnya =
                                antrean.lihatPesananBerikutnya();

                        if (berikutnya == null) {

                            System.out.println("Antrean kosong");
                            break;
                        }

                        if (dao.ubahStatusPesanan(
                                berikutnya.getIdTransaksi(),
                                "diproses")) {

                            antrean.ambilAntrean();

                            System.out.println("Pesanan " +
                                    berikutnya.getNomorAntrean() +
                                    " sedang diproses");

                        } else {
                            System.out.println(
                                    "Gagal memperbarui status");
                        }

                        break;

                    case "2":

                        Transaksi diproses =
                                antrean.getPesananDiproses();

                        if (diproses == null) {

                            System.out.println(
                                    "Tidak ada pesanan diproses");
                            break;
                        }

                        if (dao.ubahStatusPesanan(
                                diproses.getIdTransaksi(),
                                "selesai")) {

                            antrean.selesaikanPesanan();

                            System.out.println("Pesanan " +
                                    diproses.getNomorAntrean() +
                                    " selesai");

                        } else {
                            System.out.println(
                                    "Gagal memperbarui status");
                        }

                        break;

                    case "0":

                        berjalan = false;
                        break;

                    default:

                        System.out.println("Pilihan tidak valid");
                }
            }

        } catch (SQLException e) {

            System.out.println("Terjadi kesalahan database");
            System.out.println(e.getMessage());
        }
    }
}
