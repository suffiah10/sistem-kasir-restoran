package model;

public class Admin extends User {

    public Admin(int idUser, String nama, String username,
                 String passwordHash, boolean statusAktif) {
        super(idUser, nama, username, passwordHash, statusAktif);
    }

    @Override
    public void tampilkanDashboard() {
        System.out.println("Dashboard Admin");
    }

    public void kelolaMenu() {
        System.out.println("Mengelola data menu");
    }

    public void kelolaAkun(User user) {
        System.out.println("Mengelola akun pengguna");
    }

    public void lihatLaporan() {
        System.out.println("Menampilkan laporan penjualan");
    }

    public void lihatAnalisis() {
        System.out.println("Menampilkan analisis Moving Average");
    }
}
