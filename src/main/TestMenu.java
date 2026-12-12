
package main;

import model.KategoriMenu;
import model.Menu;

public class TestMenu {

    public static void main(String[] args) {

        KategoriMenu makanan = new KategoriMenu(1, "Makanan");
        KategoriMenu minuman = new KategoriMenu(2, "Minuman");

        Menu menu1 = new Menu(
                "MKN001", makanan, "Nasi Goreng",
                20000, true, true
        );

        Menu menu2 = new Menu(
                "MNM001", minuman, "Es Teh",
                5000, true, true
        );

        System.out.println("ID Menu: " + menu1.getIdMenu());
        System.out.println("Nama: " + menu1.getNamaMenu());
        System.out.println("Kategori: " +
                menu1.getKategori().getNamaKategori());
        System.out.println("Harga: " + menu1.getHarga());

        System.out.println("--------------------");

        System.out.println("ID Menu: " + menu2.getIdMenu());
        System.out.println("Nama: " + menu2.getNamaMenu());
        System.out.println("Kategori: " +
                menu2.getKategori().getNamaKategori());
        System.out.println("Harga: " + menu2.getHarga());

        System.out.println("--------------------");

        menu1.ubahData("Nasi Goreng Spesial", 25000);
        System.out.println("Nama baru: " + menu1.getNamaMenu());
        System.out.println("Harga baru: " + menu1.getHarga());

        menu2.nonaktifkan();
        System.out.println("Status aktif Es Teh: " +
                menu2.isStatusAktif());
    }
}
