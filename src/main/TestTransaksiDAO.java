
package main;

import dao.UserDAO;
import dao.MenuDAO;
import dao.TransaksiDAO;

import model.User;
import model.Kasir;
import model.Menu;
import model.Transaksi;

import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;
import java.util.UUID;

public class TestTransaksiDAO {

    public static void main(String[] args) {

        UserDAO userDAO = new UserDAO();
        MenuDAO menuDAO = new MenuDAO();
        TransaksiDAO transaksiDAO = new TransaksiDAO();

        Scanner input = new Scanner(System.in);

        try {

            System.out.print("Username kasir: ");
            String username = input.nextLine();

            System.out.print("Password kasir: ");
            String password = input.nextLine();

            User user = userDAO.login(username, password);

            if (!(user instanceof Kasir)) {
                System.out.println("Login kasir gagal");
                return;
            }

            Kasir kasir = (Kasir) user;

            List<Menu> daftarMenu =
                    menuDAO.getMenuTersedia();

            if (daftarMenu.size() < 2) {
                System.out.println("Menu tidak mencukupi");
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

            transaksi.tambahDetail(daftarMenu.get(0), 2);
            transaksi.tambahDetail(daftarMenu.get(1), 1);

            System.out.println("\n=== TRANSAKSI ===");

            System.out.println("Kode: " + kodeTransaksi);

            System.out.println("Nomor antrean: " +
                    nomorAntrean);

            System.out.println("Total: Rp" +
                    transaksi.getTotalHarga());

            System.out.print("Masukkan jumlah bayar: ");
            double jumlahBayar = input.nextDouble();

            if (!transaksi.prosesPembayaran(jumlahBayar)) {
                System.out.println("Pembayaran gagal");
                return;
            }

            int idTransaksi =
                    transaksiDAO.simpanTransaksi(transaksi);

            transaksi.setIdTransaksi(idTransaksi);

            System.out.println("\nTransaksi berhasil disimpan!");

            System.out.println("ID transaksi: " +
                    transaksi.getIdTransaksi());

            System.out.println("Kembalian: Rp" +
                    transaksi.getKembalian());

            System.out.println("Status pembayaran: " +
                    transaksi.getStatusPembayaran());

            System.out.println("Status pesanan: " +
                    transaksi.getStatusPesanan());

        } catch (SQLException e) {

            System.out.println("Terjadi kesalahan database");
            System.out.println(e.getMessage());
        }
    }
}
