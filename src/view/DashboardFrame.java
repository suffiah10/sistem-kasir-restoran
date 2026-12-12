
package view;

import model.User;
import model.Admin;
import model.Kasir;
import model.Manajer;

import javax.swing.*;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;

public class DashboardFrame extends JFrame {

    private final User user;

    private final JPanel sidebar;
    private final JPanel konten;

    private final Map<String, Supplier<JPanel>> halaman =
            new LinkedHashMap<>();

    public DashboardFrame(User user) {

        this.user = user;

        setTitle("Sistem Kasir Restoran - " + getRole());

        setSize(1150, 720);
        setMinimumSize(new Dimension(950, 600));

        setLocationRelativeTo(null);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel utama = new JPanel(new BorderLayout());

        // Sidebar
        sidebar = new JPanel();

        sidebar.setLayout(
                new BoxLayout(sidebar, BoxLayout.Y_AXIS));

        sidebar.setBackground(Tampilan.NAVY);

        sidebar.setPreferredSize(
                new Dimension(220, 720));

        sidebar.setBorder(
                BorderFactory.createEmptyBorder(
                        20, 12, 20, 12));

        JLabel logo = new JLabel("RESTORAN");

        logo.setFont(new Font(
                "SansSerif", Font.BOLD, 23));

        logo.setForeground(Color.WHITE);

        JLabel role = new JLabel(getRole());

        role.setFont(Tampilan.FONT);
        role.setForeground(new Color(203, 213, 225));

        logo.setAlignmentX(Component.LEFT_ALIGNMENT);
        role.setAlignmentX(Component.LEFT_ALIGNMENT);

        sidebar.add(logo);
        sidebar.add(Box.createVerticalStrut(5));
        sidebar.add(role);
        sidebar.add(Box.createVerticalStrut(25));

        // Area konten
        konten = new JPanel(new BorderLayout());

        konten.setBackground(Tampilan.BACKGROUND);

        konten.setBorder(
                BorderFactory.createEmptyBorder(
                        20, 20, 20, 20));

        // Registrasi halaman
        HalamanAplikasi.daftarHalaman(this, user);

        for (String nama : halaman.keySet()) {

            tambahNavigasi(nama);
        }

        sidebar.add(Box.createVerticalGlue());

        JButton logout = Tampilan.tombol(
                "Logout", Tampilan.MERAH);

        logout.setAlignmentX(Component.LEFT_ALIGNMENT);

        logout.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 42));

        logout.addActionListener(e -> logout());

        sidebar.add(logout);

        utama.add(sidebar, BorderLayout.WEST);
        utama.add(konten, BorderLayout.CENTER);

        setContentPane(utama);

        tampilkanHalaman("Dashboard");
    }

    public void tambahHalaman(
            String nama, Supplier<JPanel> pembuatPanel) {

        halaman.put(nama, pembuatPanel);
    }

    private void tambahNavigasi(String nama) {

        JButton tombol = Tampilan.tombol(
                nama, Tampilan.NAVY);

        tombol.setHorizontalAlignment(
                SwingConstants.LEFT);

        tombol.setAlignmentX(
                Component.LEFT_ALIGNMENT);

        tombol.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 40));

        tombol.addActionListener(
                e -> tampilkanHalaman(nama));

        sidebar.add(tombol);
        sidebar.add(Box.createVerticalStrut(3));
    }

    public void tampilkanHalaman(String nama) {

        Supplier<JPanel> pembuat = halaman.get(nama);

        if (pembuat == null) {
            return;
        }

        try {

            JPanel panel = pembuat.get();

            konten.removeAll();

            konten.add(panel, BorderLayout.CENTER);

            konten.revalidate();
            konten.repaint();

        } catch (RuntimeException e) {

            Tampilan.error(this,
                    "Gagal membuka halaman:\n" +
                            e.getMessage());
        }
    }

    private String getRole() {

        if (user instanceof Admin) {
            return "Admin";

        } else if (user instanceof Kasir) {
            return "Kasir";

        } else if (user instanceof Manajer) {
            return "Manajer";
        }

        return "Pengguna";
    }

    private void logout() {

        int pilihan = JOptionPane.showConfirmDialog(
                this,
                "Apakah Anda yakin ingin logout?",
                "Konfirmasi Logout",
                JOptionPane.YES_NO_OPTION);

        if (pilihan == JOptionPane.YES_OPTION) {

            new LoginFrame().setVisible(true);

            dispose();
        }
    }
}
