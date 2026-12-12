
package model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Transaksi {

    private int idTransaksi;
    private Kasir kasir;
    private String kodeTransaksi;
    private int nomorAntrean;
    private LocalDateTime waktuTransaksi;
    private LocalDateTime waktuPembayaran;
    private double totalHarga;
    private double jumlahBayar;
    private double kembalian;
    private String statusPembayaran;
    private String statusPesanan;

    private List<DetailTransaksi> daftarDetail;

    public Transaksi(int idTransaksi, Kasir kasir,
                     String kodeTransaksi, int nomorAntrean) {

        this.idTransaksi = idTransaksi;
        this.kasir = kasir;
        this.kodeTransaksi = kodeTransaksi;
        this.nomorAntrean = nomorAntrean;
        this.waktuTransaksi = LocalDateTime.now();
        this.statusPembayaran = "belum_bayar";
        this.statusPesanan = "menunggu";
        this.daftarDetail = new ArrayList<>();
    }


    public Transaksi(int idTransaksi, Kasir kasir,
                     String kodeTransaksi, int nomorAntrean,
                     LocalDateTime waktuTransaksi,
                     LocalDateTime waktuPembayaran,
                     double totalHarga, double jumlahBayar,
                     double kembalian, String statusPembayaran,
                     String statusPesanan,
                     List<DetailTransaksi> daftarDetail) {

        this.idTransaksi = idTransaksi;
        this.kasir = kasir;
        this.kodeTransaksi = kodeTransaksi;
        this.nomorAntrean = nomorAntrean;
        this.waktuTransaksi = waktuTransaksi;
        this.waktuPembayaran = waktuPembayaran;
        this.totalHarga = totalHarga;
        this.jumlahBayar = jumlahBayar;
        this.kembalian = kembalian;
        this.statusPembayaran = statusPembayaran;
        this.statusPesanan = statusPesanan;
        this.daftarDetail = new ArrayList<>(daftarDetail);
    }


    public int getIdTransaksi() {
        return idTransaksi;
    }

    public void setIdTransaksi(int idTransaksi) {
        this.idTransaksi = idTransaksi;
    }

    public Kasir getKasir() {
        return kasir;
    }

    public String getKodeTransaksi() {
        return kodeTransaksi;
    }

    public int getNomorAntrean() {
        return nomorAntrean;
    }

    public LocalDateTime getWaktuTransaksi() {
        return waktuTransaksi;
    }

    public LocalDateTime getWaktuPembayaran() {
        return waktuPembayaran;
    }

    public double getTotalHarga() {
        return hitungTotal();
    }

    public double getJumlahBayar() {
        return jumlahBayar;
    }

    public double getKembalian() {
        return kembalian;
    }

    public String getStatusPembayaran() {
        return statusPembayaran;
    }

    public String getStatusPesanan() {
        return statusPesanan;
    }

    public List<DetailTransaksi> getDaftarDetail() {
        return Collections.unmodifiableList(daftarDetail);
    }

    public void setStatusPesanan(String statusPesanan) {
        this.statusPesanan = statusPesanan;
    }

    public void tambahDetail(Menu menu, int jumlah) {
        if (statusPembayaran.equals("lunas")) {
            throw new IllegalStateException(
                    "Transaksi sudah lunas");
        }

        if (!menu.isStatusAktif() ||
                !menu.isStatusTersedia()) {
            throw new IllegalArgumentException(
                    "Menu tidak tersedia");
        }

        DetailTransaksi detail =
                new DetailTransaksi(0, menu, jumlah);

        daftarDetail.add(detail);
        hitungTotal();
    }

    public double hitungTotal() {
        totalHarga = 0;

        for (DetailTransaksi detail : daftarDetail) {
            totalHarga += detail.getSubtotal();
        }

        return totalHarga;
    }

    public double hitungKembalian(double jumlahBayar) {
        return jumlahBayar - hitungTotal();
    }

    public boolean prosesPembayaran(double jumlahBayar) {
        if (statusPembayaran.equals("lunas") ||
                statusPesanan.equals("batal") ||
                daftarDetail.isEmpty() ||
                !Double.isFinite(jumlahBayar) ||
                jumlahBayar < hitungTotal()) {
            return false;
        }

        this.jumlahBayar = jumlahBayar;
        this.kembalian = hitungKembalian(jumlahBayar);
        this.statusPembayaran = "lunas";
        this.waktuPembayaran = LocalDateTime.now();

        return true;
    }
}
