
package model;

import java.util.Queue;
import java.util.LinkedList;
import java.util.List;

public class AntreanPesanan {

    private Queue<Transaksi> antrean;
    private Transaksi pesananDiproses;

    public AntreanPesanan() {
        antrean = new LinkedList<>();
    }

    public void muatAntrean(List<Transaksi> daftar) {

        antrean.clear();
        pesananDiproses = null;

        for (Transaksi transaksi : daftar) {

            if (transaksi.getStatusPesanan().equals("menunggu")) {

                antrean.offer(transaksi);

            } else if (transaksi.getStatusPesanan()
                    .equals("diproses")) {

                if (pesananDiproses != null) {
                    throw new IllegalStateException(
                            "Terdapat lebih dari satu pesanan diproses");
                }

                pesananDiproses = transaksi;
            }
        }
    }


    public void tambahAntrean(Transaksi transaksi) {

        if (!transaksi.getStatusPembayaran().equals("lunas")) {
            System.out.println("Transaksi belum lunas");
            return;
        }

        if (!transaksi.getStatusPesanan().equals("menunggu")) {
            System.out.println("Status pesanan tidak valid");
            return;
        }

        for (Transaksi t : antrean) {
            if (t.getKodeTransaksi().equals(
                    transaksi.getKodeTransaksi())) {
                System.out.println("Pesanan sudah dalam antrean");
                return;
            }
        }

        antrean.offer(transaksi);
    }

    public Transaksi lihatPesananBerikutnya() {
        return antrean.peek();
    }

    public Transaksi ambilAntrean() {

        if (pesananDiproses != null) {
            System.out.println("Selesaikan pesanan sebelumnya");
            return null;
        }

        Transaksi transaksi = antrean.poll();

        if (transaksi != null) {
            transaksi.setStatusPesanan("diproses");
            pesananDiproses = transaksi;
        }

        return transaksi;
    }

    public void selesaikanPesanan() {

        if (pesananDiproses != null) {
            pesananDiproses.setStatusPesanan("selesai");
            pesananDiproses = null;
        }
    }

    public void lihatAntrean() {

        if (antrean.isEmpty()) {
            System.out.println("Antrean kosong");
            return;
        }

        for (Transaksi transaksi : antrean) {
            System.out.println(
                    "Nomor antrean: " +
                            transaksi.getNomorAntrean() +
                            " | Kode: " +
                            transaksi.getKodeTransaksi() +
                            " | Status: " +
                            transaksi.getStatusPesanan());
        }
    }

    public Transaksi getPesananDiproses() {
        return pesananDiproses;
    }

    public int getJumlahAntrean() {
        return antrean.size();
    }

    public boolean isKosong() {
        return antrean.isEmpty();
    }
}
