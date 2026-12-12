
package view;

import javax.swing.*;

import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class GrafikPenjualan extends JPanel {

    private List<Object[]> data = new ArrayList<>();

    private final Color warnaAktual =
            new Color(37, 99, 235);

    private final Color warnaMA =
            new Color(22, 163, 74);

    public GrafikPenjualan() {

        setBackground(Color.WHITE);

        setPreferredSize(new Dimension(650, 300));
    }

    public void setData(List<Object[]> data) {

        this.data = new ArrayList<>(data);

        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {

        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();

        try {

            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setFont(
                    new Font("SansSerif", Font.PLAIN, 11));

            if (data.isEmpty()) {

                g2.setColor(Color.GRAY);

                String pesan = "Belum ada data penjualan";

                int lebar = g2.getFontMetrics()
                        .stringWidth(pesan);

                g2.drawString(
                        pesan,
                        (getWidth() - lebar) / 2,
                        getHeight() / 2);

                return;
            }

            int kiri = 115;
            int kanan = getWidth() - 25;
            int atas = 45;
            int bawah = getHeight() - 50;

            int lebarGrafik = kanan - kiri;
            int tinggiGrafik = bawah - atas;

            if (lebarGrafik <= 0 || tinggiGrafik <= 0) {
                return;
            }

            double maksimum = 0;

            for (Object[] baris : data) {

                maksimum = Math.max(
                        maksimum,
                        ((Number) baris[1]).doubleValue());

                if (baris[2] != null) {

                    maksimum = Math.max(
                            maksimum,
                            ((Number) baris[2]).doubleValue());
                }
            }

            maksimum = Math.max(1000, maksimum * 1.1);

            // Garis bantu dan label sumbu Y
            for (int i = 0; i <= 4; i++) {

                int y = bawah - i * tinggiGrafik / 4;

                double nilai = maksimum * i / 4;

                g2.setColor(new Color(226, 232, 240));

                g2.drawLine(kiri, y, kanan, y);

                g2.setColor(Color.DARK_GRAY);

                String label = Tampilan.rupiah(nilai);

                int lebar = g2.getFontMetrics()
                        .stringWidth(label);

                g2.drawString(label, kiri - lebar - 8, y + 4);
            }

            // Sumbu grafik
            g2.setColor(Color.GRAY);

            g2.drawLine(kiri, atas, kiri, bawah);
            g2.drawLine(kiri, bawah, kanan, bawah);

            // Label tanggal pada sumbu X
            DateTimeFormatter format =
                    DateTimeFormatter.ofPattern("dd/MM");

            int langkah = Math.max(
                    1, (int) Math.ceil(data.size() / 7.0));

            for (int i = 0; i < data.size(); i++) {

                if (i % langkah != 0) {
                    continue;
                }

                int x = posisiX(i, kiri, lebarGrafik);

                LocalDate tanggal =
                        (LocalDate) data.get(i)[0];

                String label = tanggal.format(format);

                g2.setColor(Color.DARK_GRAY);

                g2.drawString(label, x - 14, bawah + 20);
            }

            // Garis penjualan aktual
            gambarGaris(
                    g2, 1, warnaAktual,
                    kiri, bawah,
                    lebarGrafik, tinggiGrafik,
                    maksimum);

            // Garis Moving Average
            gambarGaris(
                    g2, 2, warnaMA,
                    kiri, bawah,
                    lebarGrafik, tinggiGrafik,
                    maksimum);

            // Legenda grafik
            g2.setStroke(new BasicStroke(2));

            g2.setColor(warnaAktual);
            g2.drawLine(kiri, 20, kiri + 25, 20);

            g2.setColor(Color.DARK_GRAY);
            g2.drawString("Penjualan Aktual", kiri + 32, 24);

            g2.setColor(warnaMA);
            g2.drawLine(kiri + 155, 20, kiri + 180, 20);

            g2.setColor(Color.DARK_GRAY);
            g2.drawString("Moving Average", kiri + 187, 24);

        } finally {

            g2.dispose();
        }
    }

    private int posisiX(
            int index, int kiri, int lebarGrafik) {

        if (data.size() == 1) {

            return kiri + lebarGrafik / 2;
        }

        return kiri + (int) (
                index * (double) lebarGrafik
                        / (data.size() - 1));
    }

    private void gambarGaris(
            Graphics2D g2,
            int kolom,
            Color warna,
            int kiri,
            int bawah,
            int lebarGrafik,
            int tinggiGrafik,
            double maksimum) {

        g2.setColor(warna);

        g2.setStroke(new BasicStroke(2));

        int xSebelumnya = -1;
        int ySebelumnya = -1;

        for (int i = 0; i < data.size(); i++) {

            Object nilai = data.get(i)[kolom];

            if (nilai == null) {

                xSebelumnya = -1;
                ySebelumnya = -1;

                continue;
            }

            double angka = ((Number) nilai).doubleValue();

            int x = posisiX(i, kiri, lebarGrafik);

            int y = bawah - (int) (
                    angka / maksimum * tinggiGrafik);

            if (xSebelumnya != -1) {

                g2.drawLine(
                        xSebelumnya, ySebelumnya, x, y);
            }

            g2.fillOval(x - 3, y - 3, 6, 6);

            xSebelumnya = x;
            ySebelumnya = y;
        }
    }
}
