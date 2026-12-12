
package dao;

import config.Koneksi;
import model.Transaksi;
import model.DetailTransaksi;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;

public class TransaksiDAO {

    public int simpanTransaksi(Transaksi transaksi)
            throws SQLException {

        if (!transaksi.getStatusPembayaran().equals("lunas")
                || !transaksi.getStatusPesanan().equals("menunggu")
                || transaksi.getDaftarDetail().isEmpty()) {

            throw new IllegalArgumentException(
                    "Transaksi belum siap disimpan");
        }

        String sqlTransaksi = "INSERT INTO transaksi " +
                "(id_user, kode_transaksi, nomor_antrean, " +
                "waktu_transaksi, waktu_pembayaran, " +
                "total_harga, jumlah_bayar, kembalian, " +
                "status_pembayaran, status_pesanan) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        String sqlDetail = "INSERT INTO detail_transaksi " +
                "(id_transaksi, id_menu, jumlah, " +
                "harga_satuan, subtotal) " +
                "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = Koneksi.getConnection()) {

            conn.setAutoCommit(false);

            try {

                int idTransaksi;

                try (PreparedStatement ps =
                             conn.prepareStatement(
                                     sqlTransaksi,
                                     Statement.RETURN_GENERATED_KEYS)) {

                    ps.setInt(1,
                            transaksi.getKasir().getIdUser());

                    ps.setString(2,
                            transaksi.getKodeTransaksi());

                    ps.setInt(3,
                            transaksi.getNomorAntrean());

                    ps.setTimestamp(4, Timestamp.valueOf(
                            transaksi.getWaktuTransaksi()));

                    ps.setTimestamp(5, Timestamp.valueOf(
                            transaksi.getWaktuPembayaran()));

                    ps.setDouble(6,
                            transaksi.getTotalHarga());

                    ps.setDouble(7,
                            transaksi.getJumlahBayar());

                    ps.setDouble(8,
                            transaksi.getKembalian());

                    ps.setString(9,
                            transaksi.getStatusPembayaran());

                    ps.setString(10,
                            transaksi.getStatusPesanan());

                    ps.executeUpdate();

                    try (ResultSet rs = ps.getGeneratedKeys()) {

                        if (rs.next()) {
                            idTransaksi = rs.getInt(1);
                        } else {
                            throw new SQLException(
                                    "ID transaksi tidak ditemukan");
                        }
                    }
                }

                try (PreparedStatement ps =
                             conn.prepareStatement(sqlDetail)) {

                    for (DetailTransaksi detail :
                            transaksi.getDaftarDetail()) {

                        ps.setInt(1, idTransaksi);

                        ps.setString(2,
                                detail.getMenu().getIdMenu());

                        ps.setInt(3,
                                detail.getJumlah());

                        ps.setDouble(4,
                                detail.getHargaSatuan());

                        ps.setDouble(5,
                                detail.getSubtotal());

                        ps.addBatch();
                    }

                    ps.executeBatch();
                }

                conn.commit();

                return idTransaksi;

            } catch (SQLException | RuntimeException e) {

                conn.rollback();
                throw e;
            }
        }
    }

    public boolean ubahStatusPesanan(
            int idTransaksi, String status)
            throws SQLException {

        String statusSebelumnya;

        switch (status) {
            case "diproses":
                statusSebelumnya = "menunggu";
                break;

            case "selesai":
                statusSebelumnya = "diproses";
                break;

            default:
                throw new IllegalArgumentException(
                        "Status pesanan tidak valid");
        }

        String sql = "UPDATE transaksi " +
                "SET status_pesanan = ? " +
                "WHERE id_transaksi = ? " +
                "AND status_pembayaran = 'lunas' " +
                "AND status_pesanan = ?";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, status);
            ps.setInt(2, idTransaksi);
            ps.setString(3, statusSebelumnya);

            return ps.executeUpdate() > 0;
        }
    }

    public int getNomorAntreanBerikutnya()
            throws SQLException {

        String sql = "SELECT COALESCE(MAX(nomor_antrean), 0) + 1 " +
                "AS nomor_berikutnya FROM transaksi " +
                "WHERE DATE(waktu_transaksi) = CURDATE()";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getInt("nomor_berikutnya");
            }
        }

        return 1;
    }
}
