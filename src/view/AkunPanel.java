
package view;

import dao.UserDAO;
import model.User;
import model.Admin;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class AkunPanel extends JPanel {

    private final UserDAO userDAO = new UserDAO();

    private final User adminLogin;

    private List<User> daftarUser = new ArrayList<>();

    private final DefaultTableModel model;

    private final JTable tabel;

    public AkunPanel(User adminLogin) {

        if (!(adminLogin instanceof Admin)) {

            throw new IllegalArgumentException(
                    "Akses hanya untuk Admin");
        }

        this.adminLogin = adminLogin;

        setLayout(new BorderLayout(10, 15));

        setBackground(Tampilan.BACKGROUND);

        JPanel atas = new JPanel();

        atas.setOpaque(false);

        atas.setLayout(
                new BoxLayout(atas, BoxLayout.Y_AXIS));

        JLabel judul = Tampilan.judul(
                "Kelola Akun Pengguna");

        judul.setAlignmentX(Component.LEFT_ALIGNMENT);

        atas.add(judul);
        atas.add(Box.createVerticalStrut(15));

        JPanel aksi = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 8, 5));

        aksi.setOpaque(false);

        aksi.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton btnTambah = Tampilan.tombol(
                "Tambah", Tampilan.HIJAU);

        JButton btnEdit = Tampilan.tombol(
                "Edit", Tampilan.BIRU);

        JButton btnPassword = Tampilan.tombol(
                "Reset Password", Tampilan.NAVY);

        JButton btnNonaktif = Tampilan.tombol(
                "Nonaktifkan", Tampilan.MERAH);

        JButton btnAktif = Tampilan.tombol(
                "Aktifkan", Tampilan.HIJAU);

        JButton btnRefresh = Tampilan.tombol(
                "Refresh", Tampilan.NAVY);

        aksi.add(btnTambah);
        aksi.add(btnEdit);
        aksi.add(btnPassword);
        aksi.add(btnNonaktif);
        aksi.add(btnAktif);
        aksi.add(btnRefresh);

        atas.add(aksi);

        add(atas, BorderLayout.NORTH);

        model = Tampilan.modelTabel(
                "ID User",
                "Nama",
                "Username",
                "Role",
                "Status"
        );

        tabel = Tampilan.tabel(model);

        add(new JScrollPane(tabel),
                BorderLayout.CENTER);

        btnTambah.addActionListener(
                e -> formAkun(null));

        btnEdit.addActionListener(e -> {

            User user = getUserTerpilih();

            if (user != null) {
                formAkun(user);
            }
        });

        btnPassword.addActionListener(
                e -> resetPassword());

        btnNonaktif.addActionListener(
                e -> ubahStatus(false));

        btnAktif.addActionListener(
                e -> ubahStatus(true));

        btnRefresh.addActionListener(
                e -> muatData());

        muatData();
    }

    private void muatData() {

        try {

            daftarUser = userDAO.getAll();

            model.setRowCount(0);

            for (User user : daftarUser) {

                model.addRow(new Object[]{
                        user.getIdUser(),
                        user.getNama(),
                        user.getUsername(),
                        userDAO.getRole(user),
                        user.isStatusAktif()
                                ? "Aktif" : "Nonaktif"
                });
            }

        } catch (SQLException e) {

            Tampilan.error(this,
                    "Gagal memuat akun:\n" + e.getMessage());
        }
    }

    private User getUserTerpilih() {

        int baris = tabel.getSelectedRow();

        if (baris == -1) {

            Tampilan.error(this,
                    "Pilih akun terlebih dahulu");

            return null;
        }

        return daftarUser.get(
                tabel.convertRowIndexToModel(baris));
    }

    private void formAkun(User userLama) {

        JTextField txtNama = Tampilan.input();

        JTextField txtUsername = Tampilan.input();

        JPasswordField txtPassword =
                new JPasswordField();

        txtPassword.setFont(Tampilan.FONT);

        txtPassword.setBorder(txtNama.getBorder());

        JComboBox<String> cmbRole = new JComboBox<>(
                new String[]{"admin", "kasir", "manajer"});

        JPanel form = new JPanel(
                new GridLayout(0, 2, 10, 10));

        form.add(new JLabel("Nama"));
        form.add(txtNama);

        form.add(new JLabel("Username"));
        form.add(txtUsername);

        form.add(new JLabel("Role"));
        form.add(cmbRole);

        if (userLama == null) {

            form.add(new JLabel("Password"));
            form.add(txtPassword);

        } else {

            txtNama.setText(userLama.getNama());

            txtUsername.setText(
                    userLama.getUsername());

            cmbRole.setSelectedItem(
                    userDAO.getRole(userLama));

            cmbRole.setEnabled(false);
        }

        while (true) {

            int pilihan = JOptionPane.showConfirmDialog(
                    this,
                    form,
                    userLama == null
                            ? "Tambah Akun"
                            : "Edit Akun",
                    JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE);

            if (pilihan != JOptionPane.OK_OPTION) {
                return;
            }

            try {

                String nama = txtNama.getText().trim();

                String username =
                        txtUsername.getText().trim();

                if (nama.isEmpty() || username.isEmpty()) {

                    throw new IllegalArgumentException(
                            "Nama dan username wajib diisi");
                }

                if (nama.length() > 100
                        || username.length() > 50) {

                    throw new IllegalArgumentException(
                            "Nama maksimal 100 karakter, " +
                                    "username maksimal 50 karakter");
                }

                boolean berhasil;

                if (userLama == null) {

                    String password = new String(
                            txtPassword.getPassword());

                    String role = (String)
                            cmbRole.getSelectedItem();

                    berhasil = userDAO.tambahUser(
                            nama, username, password, role);

                } else {

                    berhasil = userDAO.ubahUser(
                            userLama.getIdUser(),
                            nama, username);
                }

                if (berhasil) {

                    Tampilan.pesan(this,
                            "Data akun berhasil disimpan");

                    muatData();

                    return;

                } else {

                    Tampilan.error(this,
                            "Data akun gagal disimpan");
                }

            } catch (IllegalArgumentException e) {

                Tampilan.error(this, e.getMessage());

            } catch (SQLException e) {

                if (e.getErrorCode() == 1062) {

                    Tampilan.error(this,
                            "Username sudah digunakan");

                } else {

                    Tampilan.error(this,
                            "Gagal menyimpan akun:\n" +
                                    e.getMessage());
                }
            }
        }
    }

    private void resetPassword() {

        User user = getUserTerpilih();

        if (user == null) {
            return;
        }

        JPasswordField txtPassword =
                new JPasswordField();

        JPasswordField txtKonfirmasi =
                new JPasswordField();

        JPanel form = new JPanel(
                new GridLayout(0, 2, 10, 10));

        form.add(new JLabel("Username"));
        form.add(new JLabel(user.getUsername()));

        form.add(new JLabel("Password Baru"));
        form.add(txtPassword);

        form.add(new JLabel("Konfirmasi Password"));
        form.add(txtKonfirmasi);

        while (true) {

            int pilihan = JOptionPane.showConfirmDialog(
                    this,
                    form,
                    "Reset Password",
                    JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE);

            if (pilihan != JOptionPane.OK_OPTION) {
                return;
            }

            String password = new String(
                    txtPassword.getPassword());

            String konfirmasi = new String(
                    txtKonfirmasi.getPassword());

            if (!password.equals(konfirmasi)) {

                Tampilan.error(this,
                        "Konfirmasi password tidak cocok");

                continue;
            }

            try {

                if (userDAO.ubahPassword(
                        user.getIdUser(), password)) {

                    Tampilan.pesan(this,
                            "Password berhasil diperbarui");

                    return;

                } else {

                    Tampilan.error(this,
                            "Password gagal diperbarui");
                }

            } catch (IllegalArgumentException |
                     SQLException e) {

                Tampilan.error(this, e.getMessage());
            }
        }
    }

    private void ubahStatus(boolean aktif) {

        User user = getUserTerpilih();

        if (user == null) {
            return;
        }

        if (user.getIdUser() == adminLogin.getIdUser()
                && !aktif) {

            Tampilan.error(this,
                    "Tidak dapat menonaktifkan akun sendiri");

            return;
        }

        if (user.isStatusAktif() == aktif) {

            Tampilan.pesan(this,
                    "Akun sudah dalam status tersebut");

            return;
        }

        String aksi = aktif
                ? "mengaktifkan"
                : "menonaktifkan";

        int pilihan = JOptionPane.showConfirmDialog(
                this,
                "Yakin ingin " + aksi + " akun " +
                        user.getUsername() + "?",
                "Konfirmasi",
                JOptionPane.YES_NO_OPTION);

        if (pilihan != JOptionPane.YES_OPTION) {
            return;
        }

        try {

            boolean berhasil = userDAO.ubahStatusUser(
                    user.getIdUser(),
                    aktif,
                    adminLogin.getIdUser());

            if (berhasil) {

                Tampilan.pesan(this,
                        "Status akun berhasil diperbarui");

                muatData();

            } else {

                Tampilan.error(this,
                        "Status akun gagal diperbarui");
            }

        } catch (IllegalArgumentException |
                 SQLException e) {

            Tampilan.error(this, e.getMessage());
        }
    }
}
