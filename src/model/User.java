package model;

public abstract class User {

    private int idUser;
    private String nama;
    private String username;
    private String passwordHash;
    private boolean statusAktif;

    public User(int idUser, String nama, String username,
                String passwordHash, boolean statusAktif) {
        this.idUser = idUser;
        this.nama = nama;
        this.username = username;
        this.passwordHash = passwordHash;
        this.statusAktif = statusAktif;
    }

    public int getIdUser() {
        return idUser;
    }

    public String getNama() {
        return nama;
    }

    public String getUsername() {
        return username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public boolean isStatusAktif() {
        return statusAktif;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public void setStatusAktif(boolean statusAktif) {
        this.statusAktif = statusAktif;
    }

    public boolean login() {
        // Autentikasi akan diimplementasikan nanti
        return false;
    }

    public void logout() {
        System.out.println("Logout pengguna");
    }

    public abstract void tampilkanDashboard();

    public void lihatDaftarMenu() {
        System.out.println("Menampilkan daftar menu");
    }

    public void lihatRiwayatTransaksi() {
        System.out.println("Menampilkan riwayat transaksi");
    }

    public void lihatMenuTerlaris() {
        System.out.println("Menampilkan menu terlaris");
    }
}
