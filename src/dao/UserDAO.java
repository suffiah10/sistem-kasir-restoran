
package dao;

import config.Koneksi;
import model.User;
import model.Admin;
import model.Kasir;
import model.Manajer;
import util.PasswordUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UserDAO {

    public User login(String username, String password)
            throws SQLException {

        String sql = "SELECT * FROM users " +
                "WHERE username = ? AND status_aktif = 1";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    String passwordHash =
                            rs.getString("password_hash");

                    if (!PasswordUtil.verifikasiPassword(
                            password, passwordHash)) {
                        return null;
                    }

                    int idUser = rs.getInt("id_user");
                    String nama = rs.getString("nama");
                    String role = rs.getString("role");

                    boolean statusAktif =
                            rs.getBoolean("status_aktif");

                    switch (role) {

                        case "admin":
                            return new Admin(
                                    idUser, nama, username,
                                    passwordHash, statusAktif);

                        case "kasir":
                            return new Kasir(
                                    idUser, nama, username,
                                    passwordHash, statusAktif);

                        case "manajer":
                            return new Manajer(
                                    idUser, nama, username,
                                    passwordHash, statusAktif);

                        default:
                            return null;
                    }
                }
            }
        }

        return null;
    }

    public boolean tambahUser(String nama, String username,
                              String password, String role)
            throws SQLException {

        String sql = "INSERT INTO users " +
                "(nama, username, password_hash, role, status_aktif) " +
                "VALUES (?, ?, ?, ?, 1)";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, nama);
            ps.setString(2, username);
            ps.setString(3,
                    PasswordUtil.hashPassword(password));
            ps.setString(4, role);

            return ps.executeUpdate() > 0;
        }
    }
}
