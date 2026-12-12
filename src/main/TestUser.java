
package main;

import model.User;
import model.Admin;
import model.Kasir;
import model.Manajer;

public class TestUser {

    public static void main(String[] args) {

        User admin = new Admin(1, "Admin", "admin", "", true);
        User kasir = new Kasir(2, "Kasir", "kasir", "", true);
        User manajer = new Manajer(3, "Manajer", "manajer", "", true);

        admin.tampilkanDashboard();
        kasir.tampilkanDashboard();
        manajer.tampilkanDashboard();
    }
}
