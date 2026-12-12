
package main;

import model.Kasir;
import model.KategoriMenu;
import model.Menu;
import model.Transaksi;
import model.AntreanPesanan;

public class TestAntrean {

    public static void main(String[] args) {

        Kasir kasir = new Kasir(
                1, "Kasir", "kasir", "", true);

        KategoriMenu makanan =
                new KategoriMenu(1, "Makanan");

        Menu nasiGoreng = new Menu(
                "MKN001", makanan, "Nasi Goreng",
                20000, true, true);

        Transaksi t1 = new Transaksi(
                1, kasir, "TRX001", 1);

        Transaksi t2 = new Transaksi(
                2, kasir, "TRX002", 2);

        Transaksi t3 = new Transaksi(
                3, kasir, "TRX003", 3);

        t1.tambahDetail(nasiGoreng, 1);
        t2.tambahDetail(nasiGoreng, 2);
        t3.tambahDetail(nasiGoreng, 3);

        t1.prosesPembayaran(20000);
        t2.prosesPembayaran(40000);
        t3.prosesPembayaran(60000);

        AntreanPesanan antrean = new AntreanPesanan();

        antrean.tambahAntrean(t1);
        antrean.tambahAntrean(t2);
        antrean.tambahAntrean(t3);

        System.out.println("=== DAFTAR ANTREAN ===");
        antrean.lihatAntrean();

        System.out.println("\n=== PROSES FIFO ===");

        while (!antrean.isKosong()) {

            Transaksi transaksi = antrean.ambilAntrean();

            System.out.println(
                    "Memproses pesanan: " +
                            transaksi.getNomorAntrean());

            antrean.selesaikanPesanan();

            System.out.println(
                    "Status: " +
                            transaksi.getStatusPesanan());
        }

        System.out.println("\n=== SISA ANTREAN ===");
        antrean.lihatAntrean();
    }
}
