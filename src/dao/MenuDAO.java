
package dao;

import config.Koneksi;
import model.Menu;
import model.KategoriMenu;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MenuDAO {

    private List<Menu> ambilData(String sql)
            throws SQLException {

        List<Menu> daftar = new ArrayList<>();

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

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

                daftar.add(menu);
            }
        }

        return daftar;
    }

    public List<Menu> getAll() throws SQLException {

        String sql = "SELECT m.*, k.nama_kategori " +
                "FROM menu m " +
                "JOIN kategori_menu k " +
                "ON m.id_kategori = k.id_kategori " +
                "ORDER BY m.id_menu";

        return ambilData(sql);
    }

    public List<Menu> getMenuTersedia()
            throws SQLException {

        String sql = "SELECT m.*, k.nama_kategori " +
                "FROM menu m " +
                "JOIN kategori_menu k " +
                "ON m.id_kategori = k.id_kategori " +
                "WHERE m.status_aktif = 1 " +
                "AND m.status_tersedia = 1 " +
                "ORDER BY m.id_menu";

        return ambilData(sql);
    }

    public boolean tambahMenu(Menu menu)
            throws SQLException {

        String sql = "INSERT INTO menu " +
                "(id_menu, id_kategori, nama_menu, harga, " +
                "status_tersedia, status_aktif) " +
                "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, menu.getIdMenu());
            ps.setInt(2, menu.getKategori().getIdKategori());
            ps.setString(3, menu.getNamaMenu());
            ps.setDouble(4, menu.getHarga());
            ps.setBoolean(5, menu.isStatusTersedia());
            ps.setBoolean(6, menu.isStatusAktif());

            return ps.executeUpdate() > 0;
        }
    }

    public boolean ubahMenu(Menu menu)
            throws SQLException {

        String sql = "UPDATE menu SET " +
                "id_kategori = ?, nama_menu = ?, harga = ?, " +
                "status_tersedia = ? WHERE id_menu = ?";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, menu.getKategori().getIdKategori());
            ps.setString(2, menu.getNamaMenu());
            ps.setDouble(3, menu.getHarga());
            ps.setBoolean(4, menu.isStatusTersedia());
            ps.setString(5, menu.getIdMenu());

            return ps.executeUpdate() > 0;
        }
    }

    public boolean nonaktifkanMenu(String idMenu)
            throws SQLException {

        String sql = "UPDATE menu SET status_aktif = 0 " +
                "WHERE id_menu = ?";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, idMenu);

            return ps.executeUpdate() > 0;
        }
    }

    public boolean aktifkanMenu(String idMenu)
            throws SQLException {

        String sql = "UPDATE menu SET status_aktif = 1 " +
                "WHERE id_menu = ?";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, idMenu);

            return ps.executeUpdate() > 0;
        }
    }
}
