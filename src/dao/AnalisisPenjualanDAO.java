
package dao;

import config.Koneksi;
import model.AnalisisPenjualan;
import model.IAnalisis;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Date;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

public class AnalisisPenjualanDAO {

    public List<Object[]> getRiwayatTransaksi()
            throws SQLException {

        List<Object[]> daftar = new ArrayList<>();

        String sql = "SELECT t.kode_transaksi, " +
                "t.nomor_antrean, t.waktu_transaksi, " +
                "u.nama, t.total_harga, t.jumlah_bayar, " +
                "t.kembalian, t.status_pembayaran, " +
                "t.status_pesanan " +
                "FROM transaksi t " +
                "JOIN users u ON t.id_user = u.id_user " +
                "ORDER BY t.waktu_transaksi DESC, " +
                "t.id_transaksi DESC";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                daftar.add(new Object[]{
                        rs.getString("kode_transaksi"),
                        rs.getInt("nomor_antrean"),
                        rs.getTimestamp("waktu_transaksi"),
                        rs.getString("nama"),
                        rs.getDouble("total_harga"),
                        rs.getDouble("jumlah_bayar"),
                        rs.getDouble("kembalian"),
                        rs.getString("status_pembayaran"),
                        rs.getString("status_pesanan")
                });
            }
        }

        return daftar;
    }

    public List<Object[]> getDetailRiwayat(
            String kodeTransaksi) throws SQLException {

        List<Object[]> daftar = new ArrayList<>();

        String sql = "SELECT d.id_menu, m.nama_menu, " +
                "d.jumlah, d.harga_satuan, d.subtotal " +
                "FROM detail_transaksi d " +
                "JOIN transaksi t " +
                "ON d.id_transaksi = t.id_transaksi " +
                "JOIN menu m ON d.id_menu = m.id_menu " +
                "WHERE t.kode_transaksi = ? " +
                "ORDER BY d.id_detail";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, kodeTransaksi);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    daftar.add(new Object[]{
                            rs.getString("id_menu"),
                            rs.getString("nama_menu"),
                            rs.getInt("jumlah"),
                            rs.getDouble("harga_satuan"),
                            rs.getDouble("subtotal")
                    });
                }
            }
        }

        return daftar;
    }

    public List<Object[]> getLaporanPenjualan(
            LocalDate awal, LocalDate akhir)
            throws SQLException {

        validasiTanggal(awal, akhir);

        List<Object[]> daftar = new ArrayList<>();

        String sql = "SELECT DATE(waktu_pembayaran) AS tanggal, " +
                "COUNT(*) AS jumlah_transaksi, " +
                "SUM(total_harga) AS total_penjualan " +
                "FROM transaksi " +
                "WHERE status_pembayaran = 'lunas' " +
                "AND status_pesanan <> 'batal' " +
                "AND DATE(waktu_pembayaran) BETWEEN ? AND ? " +
                "GROUP BY DATE(waktu_pembayaran) " +
                "ORDER BY tanggal ASC";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setDate(1, Date.valueOf(awal));
            ps.setDate(2, Date.valueOf(akhir));

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    daftar.add(new Object[]{
                            rs.getDate("tanggal").toLocalDate(),
                            rs.getInt("jumlah_transaksi"),
                            rs.getDouble("total_penjualan")
                    });
                }
            }
        }

        return daftar;
    }

    public List<Object[]> getMenuTerlaris(
            LocalDate awal, LocalDate akhir)
            throws SQLException {

        validasiTanggal(awal, akhir);

        List<Object[]> daftar = new ArrayList<>();

        String sql = "SELECT m.id_menu, m.nama_menu, " +
                "SUM(d.jumlah) AS jumlah_terjual, " +
                "SUM(d.subtotal) AS total_penjualan " +
                "FROM detail_transaksi d " +
                "JOIN menu m ON d.id_menu = m.id_menu " +
                "JOIN transaksi t " +
                "ON d.id_transaksi = t.id_transaksi " +
                "WHERE t.status_pembayaran = 'lunas' " +
                "AND t.status_pesanan <> 'batal' " +
                "AND DATE(t.waktu_pembayaran) BETWEEN ? AND ? " +
                "GROUP BY m.id_menu, m.nama_menu " +
                "ORDER BY jumlah_terjual DESC, m.id_menu ASC";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setDate(1, Date.valueOf(awal));
            ps.setDate(2, Date.valueOf(akhir));

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    daftar.add(new Object[]{
                            rs.getString("id_menu"),
                            rs.getString("nama_menu"),
                            rs.getInt("jumlah_terjual"),
                            rs.getDouble("total_penjualan")
                    });
                }
            }
        }

        return daftar;
    }

    public List<Object[]> getMovingAverage(
            LocalDate awal, LocalDate akhir, int periode)
            throws SQLException {

        validasiTanggal(awal, akhir);

        if (periode <= 0) {
            throw new IllegalArgumentException(
                    "Periode harus lebih dari 0");
        }

        Map<LocalDate, Double> penjualan = new HashMap<>();

        for (Object[] baris :
                getLaporanPenjualan(awal, akhir)) {

            LocalDate tanggal = (LocalDate) baris[0];
            double total = ((Number) baris[2]).doubleValue();

            penjualan.put(tanggal, total);
        }

        List<LocalDate> tanggal = new ArrayList<>();
        List<Double> data = new ArrayList<>();

        for (LocalDate hari = awal;
             !hari.isAfter(akhir);
             hari = hari.plusDays(1)) {

            tanggal.add(hari);
            data.add(penjualan.getOrDefault(hari, 0.0));
        }

        IAnalisis analisis = new AnalisisPenjualan();

        List<Double> hasil =
                analisis.hitungMovingAverage(data, periode);

        List<Object[]> daftar = new ArrayList<>();

        for (int i = 0; i < data.size(); i++) {

            Double rataRata = null;

            if (i >= periode - 1) {
                rataRata = hasil.get(i - periode + 1);
            }

            daftar.add(new Object[]{
                    tanggal.get(i),
                    data.get(i),
                    rataRata
            });
        }

        return daftar;
    }

    private void validasiTanggal(
            LocalDate awal, LocalDate akhir) {

        if (awal == null || akhir == null ||
                awal.isAfter(akhir)) {

            throw new IllegalArgumentException(
                    "Rentang tanggal tidak valid");
        }
    }
}
