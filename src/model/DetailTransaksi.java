
package model;

public class DetailTransaksi {

    private int idDetail;
    private Menu menu;
    private int jumlah;
    private double hargaSatuan;
    private double subtotal;

    public DetailTransaksi(int idDetail, Menu menu, int jumlah) {
        if (jumlah <= 0) {
            throw new IllegalArgumentException(
                    "Jumlah harus lebih dari 0");
        }

        this.idDetail = idDetail;
        this.menu = menu;
        this.jumlah = jumlah;
        this.hargaSatuan = menu.getHarga();
        this.subtotal = hitungSubtotal();
    }


    public DetailTransaksi(int idDetail, Menu menu,
                           int jumlah, double hargaSatuan) {

        if (jumlah <= 0) {
            throw new IllegalArgumentException(
                    "Jumlah harus lebih dari 0");
        }

        this.idDetail = idDetail;
        this.menu = menu;
        this.jumlah = jumlah;
        this.hargaSatuan = hargaSatuan;
        this.subtotal = hitungSubtotal();
    }


    public int getIdDetail() {
        return idDetail;
    }

    public Menu getMenu() {
        return menu;
    }

    public int getJumlah() {
        return jumlah;
    }

    public double getHargaSatuan() {
        return hargaSatuan;
    }

    public double getSubtotal() {
        return subtotal;
    }

    public double hitungSubtotal() {
        return jumlah * hargaSatuan;
    }

    public void ubahJumlah(int jumlah) {
        if (jumlah <= 0) {
            throw new IllegalArgumentException(
                    "Jumlah harus lebih dari 0");
        }

        this.jumlah = jumlah;
        this.subtotal = hitungSubtotal();
    }
}
