
package main;

import model.IAnalisis;
import model.AnalisisPenjualan;

import java.util.Arrays;
import java.util.List;

public class TestAnalisis {

    public static void main(String[] args) {

        List<Double> dataPenjualan = Arrays.asList(
                300000.0,
                450000.0,
                600000.0,
                450000.0,
                750000.0,
                900000.0,
                600000.0
        );

        int periode = 3;

        IAnalisis analisis = new AnalisisPenjualan();

        List<Double> hasil =
                analisis.hitungMovingAverage(
                        dataPenjualan, periode);

        System.out.println("=== ANALISIS PENJUALAN ===");
        System.out.println("Periode MA: " + periode);

        System.out.println("\nData penjualan:");

        for (int i = 0; i < dataPenjualan.size(); i++) {
            System.out.println(
                    "Hari ke-" + (i + 1) +
                            ": Rp" + dataPenjualan.get(i));
        }

        System.out.println("\nHasil Moving Average:");

        for (int i = 0; i < hasil.size(); i++) {
            System.out.println(
                    "Hari ke-" + (i + periode) +
                            ": Rp" + hasil.get(i));
        }
    }
}
