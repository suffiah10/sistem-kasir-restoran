
package main;

import dao.KategoriMenuDAO;
import dao.MenuDAO;
import model.KategoriMenu;
import model.Menu;

import java.sql.SQLException;
import java.util.List;

public class TestMenuDAO {

    public static void main(String[] args) {

        KategoriMenuDAO kategoriDAO =
                new KategoriMenuDAO();

        MenuDAO menuDAO = new MenuDAO();

        try {

            System.out.println("=== DAFTAR KATEGORI ===");

            List<KategoriMenu> kategori =
                    kategoriDAO.getAll();

            for (KategoriMenu k : kategori) {

                System.out.println(
                        k.getIdKategori() + " | " +
                                k.getNamaKategori());
            }

            System.out.println("\n=== DAFTAR MENU ===");

            List<Menu> daftarMenu = menuDAO.getAll();

            for (Menu m : daftarMenu) {

                System.out.println(
                        m.getIdMenu() + " | " +
                                m.getNamaMenu() + " | " +
                                m.getKategori().getNamaKategori() +
                                " | Rp" + m.getHarga());
            }

            System.out.println("\nJumlah seluruh menu: " +
                    daftarMenu.size());

            System.out.println("Jumlah menu tersedia: " +
                    menuDAO.getMenuTersedia().size());

        } catch (SQLException e) {

            System.out.println("Terjadi kesalahan database");
            System.out.println(e.getMessage());
        }
    }
}
