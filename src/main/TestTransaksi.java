
package main;

import model.Kasir;
import model.KategoriMenu;
import model.Menu;
import model.Transaksi;
import model.DetailTransaksi;

public class TestTransaksi {

    public static void main(String[] args) {

        Kasir kasir = new Kasir(
                1, "Kasir", "kasir", "", true);

        KategoriMenu makanan =
                new KategoriMenu(1, "Makanan");

        KategoriMenu minuman =
                new KategoriMenu(2, "Minuman");

        Menu nasiGoreng = new Menu(
                "MKN001", makanan, "Nasi Goreng",
                20000, true, true);

        Menu esTeh = new Menu(
                "MNM001", minuman, "Es Teh",
                5000, true, true);

        Transaksi transaksi = new Transaksi(
                1, kasir, "TRX001", 1);

        transaksi.tambahDetail(nasiGoreng, 2);
        transaksi.tambahDetail(esTeh, 3);

        System.out.println("=== TRANSAKSI ===");
        System.out.println("Kode: " +
                transaksi.getKodeTransaksi());

        System.out.println("Nomor antrean: " +
                transaksi.getNomorAntrean());

        System.out.println("--------------------");

        for (DetailTransaksi detail :
                transaksi.getDaftarDetail()) {

            System.out.println(
                    detail.getMenu().getNamaMenu() +
                            " x " + detail.getJumlah() +
                            " = Rp" + detail.getSubtotal());
        }

        System.out.println("--------------------");
        System.out.println("Total: Rp" +
                transaksi.hitungTotal());

        boolean berhasil =
                transaksi.prosesPembayaran(100000);

        if (berhasil) {
            System.out.println("Bayar: Rp" +
                    transaksi.getJumlahBayar());

            System.out.println("Kembalian: Rp" +
                    transaksi.getKembalian());
        } else {
            System.out.println("Pembayaran gagal");
        }

        System.out.println("Status pembayaran: " +
                transaksi.getStatusPembayaran());

        System.out.println("Status pesanan: " +
                transaksi.getStatusPesanan());
    }
}
