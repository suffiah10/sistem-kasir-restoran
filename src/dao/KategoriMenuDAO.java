
package dao;

import config.Koneksi;
import model.KategoriMenu;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class KategoriMenuDAO {

    public List<KategoriMenu> getAll() throws SQLException {

        List<KategoriMenu> daftar = new ArrayList<>();

        String sql = "SELECT * FROM kategori_menu " +
                "ORDER BY id_kategori";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                KategoriMenu kategori = new KategoriMenu(
                        rs.getInt("id_kategori"),
                        rs.getString("nama_kategori")
                );

                daftar.add(kategori);
            }
        }

        return daftar;
    }

    public boolean tambahKategori(String namaKategori)
            throws SQLException {

        String sql = "INSERT INTO kategori_menu " +
                "(nama_kategori) VALUES (?)";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, namaKategori);

            return ps.executeUpdate() > 0;
        }
    }
}
