
package dao;

import config.Koneksi;
import model.Transaksi;
import model.DetailTransaksi;
import model.Kasir;
import model.Menu;
import model.KategoriMenu;
import java.util.ArrayList;
import java.util.List;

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


    private List<DetailTransaksi> getDetailTransaksi(
            Connection conn, int idTransaksi)
            throws SQLException {

        List<DetailTransaksi> daftar = new ArrayList<>();

        String sql = "SELECT d.*, m.nama_menu, m.harga, " +
                "m.status_tersedia, m.status_aktif, " +
                "k.id_kategori, k.nama_kategori " +
                "FROM detail_transaksi d " +
                "JOIN menu m ON d.id_menu = m.id_menu " +
                "JOIN kategori_menu k " +
                "ON m.id_kategori = k.id_kategori " +
                "WHERE d.id_transaksi = ? " +
                "ORDER BY d.id_detail";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idTransaksi);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    KategoriMenu kategori = new KategoriMenu(
                            rs.getInt("id_kategori"),
                            rs.getString("nama_kategori")
                    );

                    Menu menu = new Menu(
                            rs.getString("id_menu"),
                            kategori,
                            rs.getString("nama_menu"),
                            rs.getDouble("harga"),
                            rs.getBoolean("status_tersedia"),
                            rs.getBoolean("status_aktif")
                    );

                    DetailTransaksi detail = new DetailTransaksi(
                            rs.getInt("id_detail"),
                            menu,
                            rs.getInt("jumlah"),
                            rs.getDouble("harga_satuan")
                    );

                    daftar.add(detail);
                }
            }
        }

        return daftar;
    }


    public List<Transaksi> getAntreanAktif()
            throws SQLException {

        List<Transaksi> daftar = new ArrayList<>();

        String sql = "SELECT t.*, u.nama, u.username, " +
                "u.password_hash, u.status_aktif " +
                "FROM transaksi t " +
                "JOIN users u ON t.id_user = u.id_user " +
                "WHERE t.status_pembayaran = 'lunas' " +
                "AND t.status_pesanan IN ('menunggu', 'diproses') " +
                "ORDER BY t.waktu_transaksi ASC, " +
                "t.id_transaksi ASC";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Kasir kasir = new Kasir(
                        rs.getInt("id_user"),
                        rs.getString("nama"),
                        rs.getString("username"),
                        rs.getString("password_hash"),
                        rs.getBoolean("status_aktif")
                );

                int idTransaksi = rs.getInt("id_transaksi");

                List<DetailTransaksi> detail =
                        getDetailTransaksi(conn, idTransaksi);

                Transaksi transaksi = new Transaksi(
                        idTransaksi,
                        kasir,
                        rs.getString("kode_transaksi"),
                        rs.getInt("nomor_antrean"),
                        rs.getTimestamp("waktu_transaksi")
                                .toLocalDateTime(),
                        rs.getTimestamp("waktu_pembayaran")
                                .toLocalDateTime(),
                        rs.getDouble("total_harga"),
                        rs.getDouble("jumlah_bayar"),
                        rs.getDouble("kembalian"),
                        rs.getString("status_pembayaran"),
                        rs.getString("status_pesanan"),
                        detail
                );

                daftar.add(transaksi);
            }
        }

        return daftar;
    }


}
