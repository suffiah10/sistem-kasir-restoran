package model;

public class Manajer extends User {

    public Manajer(int idUser, String nama, String username,
                   String passwordHash, boolean statusAktif) {
        super(idUser, nama, username, passwordHash, statusAktif);
    }

    @Override
    public void tampilkanDashboard() {
        System.out.println("Dashboard Manajer");
    }

    public void lihatLaporan() {
        System.out.println("Menampilkan laporan penjualan");
    }

    public void lihatAnalisis() {
        System.out.println("Menampilkan analisis Moving Average");
    }
}
