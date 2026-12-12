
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
import java.util.ArrayList;
import java.util.List;

public class UserDAO {

    private User buatObjekUser(ResultSet rs)
            throws SQLException {

        int idUser = rs.getInt("id_user");
        String nama = rs.getString("nama");
        String username = rs.getString("username");
        String passwordHash = rs.getString("password_hash");
        String role = rs.getString("role");
        boolean statusAktif = rs.getBoolean("status_aktif");

        switch (role) {

            case "admin":
                return new Admin(idUser, nama, username,
                        passwordHash, statusAktif);

            case "kasir":
                return new Kasir(idUser, nama, username,
                        passwordHash, statusAktif);

            case "manajer":
                return new Manajer(idUser, nama, username,
                        passwordHash, statusAktif);

            default:
                throw new SQLException("Role tidak valid");
        }
    }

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

                    if (PasswordUtil.verifikasiPassword(
                            password, passwordHash)) {

                        return buatObjekUser(rs);
                    }
                }
            }
        }

        return null;
    }

    public List<User> getAll() throws SQLException {

        List<User> daftar = new ArrayList<>();

        String sql = "SELECT * FROM users ORDER BY id_user";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                daftar.add(buatObjekUser(rs));
            }
        }

        return daftar;
    }

    public boolean tambahUser(String nama, String username,
                              String password, String role)
            throws SQLException {

        validasiUser(nama, username, role);
        validasiPassword(password);

        String sql = "INSERT INTO users " +
                "(nama, username, password_hash, role, status_aktif) " +
                "VALUES (?, ?, ?, ?, 1)";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, nama.trim());
            ps.setString(2, username.trim());
            ps.setString(3,
                    PasswordUtil.hashPassword(password));
            ps.setString(4, role);

            return ps.executeUpdate() > 0;
        }
    }

    public boolean ubahUser(int idUser, String nama,
                            String username)
            throws SQLException {

        if (nama == null || nama.trim().isEmpty() ||
                username == null || username.trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "Nama dan username wajib diisi");
        }

        String sql = "UPDATE users SET nama = ?, " +
                "username = ? WHERE id_user = ?";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, nama.trim());
            ps.setString(2, username.trim());
            ps.setInt(3, idUser);

            return ps.executeUpdate() > 0;
        }
    }

    public boolean ubahPassword(int idUser,
                                String passwordBaru)
            throws SQLException {

        validasiPassword(passwordBaru);

        String sql = "UPDATE users SET password_hash = ? " +
                "WHERE id_user = ?";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1,
                    PasswordUtil.hashPassword(passwordBaru));

            ps.setInt(2, idUser);

            return ps.executeUpdate() > 0;
        }
    }

    public boolean ubahStatusUser(int idUser,
                                  boolean statusAktif,
                                  int idAdminLogin)
            throws SQLException {

        if (idUser == idAdminLogin && !statusAktif) {

            throw new IllegalArgumentException(
                    "Tidak dapat menonaktifkan akun sendiri");
        }

        String sql = "UPDATE users SET status_aktif = ? " +
                "WHERE id_user = ?";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setBoolean(1, statusAktif);
            ps.setInt(2, idUser);

            return ps.executeUpdate() > 0;
        }
    }

    public String getRole(User user) {

        if (user instanceof Admin) {
            return "admin";

        } else if (user instanceof Kasir) {
            return "kasir";

        } else if (user instanceof Manajer) {
            return "manajer";
        }

        throw new IllegalArgumentException(
                "Role pengguna tidak valid");
    }

    private void validasiUser(String nama,
                              String username,
                              String role) {

        if (nama == null || nama.trim().isEmpty() ||
                username == null || username.trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "Nama dan username wajib diisi");
        }

        if (!"admin".equals(role) &&
                !"kasir".equals(role) &&
                !"manajer".equals(role)) {

            throw new IllegalArgumentException(
                    "Role tidak valid");
        }
    }

    private void validasiPassword(String password) {

        if (password == null || password.length() < 8) {

            throw new IllegalArgumentException(
                    "Password minimal 8 karakter");
        }
    }
}
