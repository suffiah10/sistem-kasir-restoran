package model;

public class Kasir extends User {

    public Kasir(int idUser, String nama, String username,
                 String passwordHash, boolean statusAktif) {
        super(idUser, nama, username, passwordHash, statusAktif);
    }

    @Override
    public void tampilkanDashboard() {
        System.out.println("Dashboard Kasir");
    }

    public void buatTransaksi() {
        System.out.println("Membuat transaksi");
    }

    public void prosesPembayaran() {
        System.out.println("Memproses pembayaran");
    }

    public void kelolaAntrean() {
        System.out.println("Mengelola antrean pesanan");
    }
}

