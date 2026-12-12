
package view;

import dao.UserDAO;
import model.User;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import java.util.Arrays;

public class LoginFrame extends JFrame {

    private final JTextField txtUsername;
    private final JPasswordField txtPassword;
    private final JButton btnLogin;

    private final UserDAO userDAO = new UserDAO();

    public LoginFrame() {

        setTitle("Login - Sistem Kasir Restoran");
        setSize(760, 440);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel utama = new JPanel(new BorderLayout());

        // Panel sebelah kiri
        JPanel kiri = new JPanel(new GridBagLayout());

        kiri.setBackground(Tampilan.NAVY);
        kiri.setPreferredSize(new Dimension(300, 440));

        JPanel identitas = new JPanel();

        identitas.setOpaque(false);
        identitas.setLayout(new BoxLayout(
                identitas, BoxLayout.Y_AXIS));

        JLabel nama = new JLabel("RESTORAN");

        nama.setFont(new Font(
                "SansSerif", Font.BOLD, 32));

        nama.setForeground(Color.WHITE);
        nama.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subjudul = new JLabel("Sistem Kasir");

        subjudul.setFont(new Font(
                "SansSerif", Font.PLAIN, 20));

        subjudul.setForeground(Color.WHITE);
        subjudul.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel algoritma =
                new JLabel("FIFO & Moving Average");

        algoritma.setForeground(
                new Color(203, 213, 225));

        algoritma.setFont(Tampilan.FONT);
        algoritma.setAlignmentX(
                Component.CENTER_ALIGNMENT);

        identitas.add(nama);
        identitas.add(Box.createVerticalStrut(8));
        identitas.add(subjudul);
        identitas.add(Box.createVerticalStrut(25));
        identitas.add(algoritma);

        kiri.add(identitas);

        // Panel form login
        JPanel kanan = new JPanel(new GridBagLayout());

        kanan.setBackground(Color.WHITE);

        kanan.setBorder(
                BorderFactory.createEmptyBorder(
                        30, 40, 30, 40));

        GridBagConstraints gbc =
                new GridBagConstraints();

        gbc.gridx = 0;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.insets = new Insets(6, 0, 6, 0);

        JLabel judul = Tampilan.judul("Login");

        JLabel deskripsi = new JLabel(
                "Masuk menggunakan akun Anda");

        deskripsi.setForeground(Color.GRAY);

        txtUsername = Tampilan.input();

        txtPassword = new JPasswordField();

        txtPassword.setFont(Tampilan.FONT);
        txtPassword.setBorder(txtUsername.getBorder());

        btnLogin = Tampilan.tombol(
                "MASUK", Tampilan.HIJAU);

        gbc.gridy = 0;
        kanan.add(judul, gbc);

        gbc.gridy = 1;
        kanan.add(deskripsi, gbc);

        gbc.gridy = 2;
        kanan.add(Box.createVerticalStrut(12), gbc);

        gbc.gridy = 3;
        kanan.add(new JLabel("Username"), gbc);

        gbc.gridy = 4;
        kanan.add(txtUsername, gbc);

        gbc.gridy = 5;
        kanan.add(new JLabel("Password"), gbc);

        gbc.gridy = 6;
        kanan.add(txtPassword, gbc);

        gbc.gridy = 7;
        kanan.add(Box.createVerticalStrut(8), gbc);

        gbc.gridy = 8;
        kanan.add(btnLogin, gbc);

        utama.add(kiri, BorderLayout.WEST);
        utama.add(kanan, BorderLayout.CENTER);

        setContentPane(utama);

        btnLogin.addActionListener(e -> prosesLogin());

        getRootPane().setDefaultButton(btnLogin);
    }

    private void prosesLogin() {

        String username = txtUsername.getText().trim();

        char[] karakterPassword =
                txtPassword.getPassword();

        String password = new String(karakterPassword);

        Arrays.fill(karakterPassword, '\0');

        if (username.isEmpty() || password.isEmpty()) {

            Tampilan.error(this,
                    "Username dan password wajib diisi");

            return;
        }

        btnLogin.setEnabled(false);

        try {

            User user = userDAO.login(username, password);

            if (user == null) {

                Tampilan.error(this,
                        "Username atau password salah, " +
                                "atau akun tidak aktif");

                txtPassword.setText("");
                txtPassword.requestFocusInWindow();

                return;
            }

            DashboardFrame dashboard =
                    new DashboardFrame(user);

            dashboard.setVisible(true);

            dispose();

        } catch (SQLException e) {

            Tampilan.error(this,
                    "Gagal mengakses database:\n" +
                            e.getMessage());

        } finally {

            btnLogin.setEnabled(true);
        }
    }
}
