
package main;

import dao.UserDAO;
import java.sql.SQLException;
import java.util.Scanner;

public class SetupUser {

    public static void main(String[] args) {

        UserDAO dao = new UserDAO();
        Scanner input = new Scanner(System.in);

        String[] roles = {"admin", "kasir", "manajer"};

        try {
            for (String role : roles) {

                System.out.println("Buat akun " + role);

                System.out.print("Masukkan password: ");
                String password = input.nextLine();

                if (password.length() < 8) {
                    System.out.println("Minimal 8 karakter");
                    return;
                }

                boolean berhasil = dao.tambahUser(
                        role, role, password, role);

                System.out.println(
                        "Akun " + role + ": " + berhasil);
            }

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }
}
