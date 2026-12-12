
package model;

import java.util.ArrayList;
import java.util.List;

public class AnalisisPenjualan implements IAnalisis {

    @Override
    public List<Double> hitungMovingAverage(
            List<Double> data, int periode) {

        if (periode <= 0) {
            throw new IllegalArgumentException(
                    "Periode harus lebih dari 0");
        }

        List<Double> hasil = new ArrayList<>();

        for (int i = periode - 1; i < data.size(); i++) {

            double total = 0;

            for (int j = i - periode + 1; j <= i; j++) {
                total += data.get(j);
            }

            double rataRata = total / periode;

            hasil.add(rataRata);
        }

        return hasil;
    }

    public void lihatMenuTerlaris() {
        System.out.println("Menampilkan menu terlaris");
    }

    public void lihatLaporan() {
        System.out.println("Menampilkan laporan penjualan");
    }
}
