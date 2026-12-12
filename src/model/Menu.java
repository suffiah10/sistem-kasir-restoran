package model;

public class Menu {

    private String idMenu;
    private KategoriMenu kategori;
    private String namaMenu;
    private double harga;
    private boolean statusTersedia;
    private boolean statusAktif;

    public Menu(String idMenu, KategoriMenu kategori,
                String namaMenu, double harga,
                boolean statusTersedia, boolean statusAktif) {

        this.idMenu = idMenu;
        this.kategori = kategori;
        this.namaMenu = namaMenu;
        this.harga = harga;
        this.statusTersedia = statusTersedia;
        this.statusAktif = statusAktif;
    }

    public String getIdMenu() {
        return idMenu;
    }

    public KategoriMenu getKategori() {
        return kategori;
    }

    public String getNamaMenu() {
        return namaMenu;
    }

    public double getHarga() {
        return harga;
    }

    public boolean isStatusTersedia() {
        return statusTersedia;
    }

    public boolean isStatusAktif() {
        return statusAktif;
    }

    public void setKategori(KategoriMenu kategori) {
        this.kategori = kategori;
    }

    public void setStatusTersedia(boolean statusTersedia) {
        this.statusTersedia = statusTersedia;
    }

    public void ubahData(String nama, double harga) {
        this.namaMenu = nama;
        this.harga = harga;
    }

    public void nonaktifkan() {
        this.statusAktif = false;
    }
}
