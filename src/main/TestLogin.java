
package main;

import dao.UserDAO;
import model.User;

import java.sql.SQLException;
import java.util.Scanner;

public class TestLogin {

    public static void main(String[] args) {

        Scanner input = new Scanner(System.in);
        UserDAO dao = new UserDAO();

        System.out.println("=== LOGIN SISTEM KASIR ===");

        System.out.print("Username: ");
        String username = input.nextLine();

        System.out.print("Password: ");
        String password = input.nextLine();

        try {
            User user = dao.login(username, password);

            if (user != null) {

                System.out.println("Login berhasil!");
                System.out.println("Nama: " + user.getNama());

                user.tampilkanDashboard();

            } else {
                System.out.println(
                        "Username atau password salah, " +
                                "atau akun tidak aktif.");
            }

        } catch (SQLException e) {
            System.out.println("Terjadi kesalahan database");
            System.out.println(e.getMessage());
        }
    }
}
