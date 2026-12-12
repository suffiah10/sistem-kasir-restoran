
package view;

import dao.MenuDAO;
import dao.KategoriMenuDAO;
import model.Menu;
import model.KategoriMenu;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

public class MenuPanel extends JPanel {

    private final MenuDAO menuDAO = new MenuDAO();

    private final KategoriMenuDAO kategoriDAO =
            new KategoriMenuDAO();

    private final boolean kelola;

    private List<Menu> daftarMenu = new ArrayList<>();

    private final DefaultTableModel model;

    private final JTable tabel;

    private final JTextField txtCari;

    private final TableRowSorter<DefaultTableModel> sorter;

    public MenuPanel(boolean kelola) {

        this.kelola = kelola;

        setLayout(new BorderLayout(10, 15));
        setBackground(Tampilan.BACKGROUND);

        JPanel atas = new JPanel();

        atas.setOpaque(false);

        atas.setLayout(
                new BoxLayout(atas, BoxLayout.Y_AXIS));

        JLabel judul = Tampilan.judul(
                kelola ? "Kelola Menu" : "Daftar Menu");

        judul.setAlignmentX(Component.LEFT_ALIGNMENT);

        atas.add(judul);
        atas.add(Box.createVerticalStrut(15));

        // Pencarian dan refresh
        JPanel pencarian = new JPanel(
                new BorderLayout(10, 0));

        pencarian.setOpaque(false);

        pencarian.setAlignmentX(
                Component.LEFT_ALIGNMENT);

        txtCari = Tampilan.input();

        JButton btnRefresh = Tampilan.tombol(
                "Refresh", Tampilan.NAVY);

        pencarian.add(new JLabel("Cari Menu:"),
                BorderLayout.WEST);

        pencarian.add(txtCari, BorderLayout.CENTER);

        pencarian.add(btnRefresh, BorderLayout.EAST);

        atas.add(pencarian);

        // Tombol khusus Admin
        if (kelola) {

            atas.add(Box.createVerticalStrut(10));

            JPanel aksi = new JPanel(
                    new FlowLayout(FlowLayout.LEFT, 8, 0));

            aksi.setOpaque(false);

            aksi.setAlignmentX(
                    Component.LEFT_ALIGNMENT);

            JButton btnTambah = Tampilan.tombol(
                    "Tambah", Tampilan.HIJAU);

            JButton btnEdit = Tampilan.tombol(
                    "Edit", Tampilan.BIRU);

            JButton btnNonaktif = Tampilan.tombol(
                    "Nonaktifkan", Tampilan.MERAH);

            JButton btnAktif = Tampilan.tombol(
                    "Aktifkan", Tampilan.HIJAU);

            aksi.add(btnTambah);
            aksi.add(btnEdit);
            aksi.add(btnNonaktif);
            aksi.add(btnAktif);

            atas.add(aksi);

            btnTambah.addActionListener(
                    e -> formMenu(null));

            btnEdit.addActionListener(e -> {

                Menu menu = getMenuTerpilih();

                if (menu != null) {
                    formMenu(menu);
                }
            });

            btnNonaktif.addActionListener(
                    e -> ubahStatus(false));

            btnAktif.addActionListener(
                    e -> ubahStatus(true));
        }

        add(atas, BorderLayout.NORTH);

        model = Tampilan.modelTabel(
                "ID Menu",
                "Nama Menu",
                "Kategori",
                "Harga",
                "Tersedia",
                "Aktif"
        );

        tabel = Tampilan.tabel(model);

        sorter = new TableRowSorter<>(model);

        tabel.setRowSorter(sorter);

        add(new JScrollPane(tabel),
                BorderLayout.CENTER);

        btnRefresh.addActionListener(
                e -> muatData());

        txtCari.getDocument().addDocumentListener(
                new DocumentListener() {

                    public void insertUpdate(DocumentEvent e) {
                        cariMenu();
                    }

                    public void removeUpdate(DocumentEvent e) {
                        cariMenu();
                    }

                    public void changedUpdate(DocumentEvent e) {
                        cariMenu();
                    }
                });

        muatData();
    }

    private void muatData() {

        try {

            daftarMenu = kelola
                    ? menuDAO.getAll()
                    : menuDAO.getMenuTersedia();

            model.setRowCount(0);

            for (Menu menu : daftarMenu) {

                model.addRow(new Object[]{
                        menu.getIdMenu(),
                        menu.getNamaMenu(),
                        menu.getKategori().getNamaKategori(),
                        Tampilan.rupiah(menu.getHarga()),
                        menu.isStatusTersedia() ? "Ya" : "Tidak",
                        menu.isStatusAktif() ? "Ya" : "Tidak"
                });
            }

        } catch (SQLException e) {

            Tampilan.error(this,
                    "Gagal memuat menu:\n" + e.getMessage());
        }
    }

    private void cariMenu() {

        String kata = txtCari.getText().trim();

        if (kata.isEmpty()) {

            sorter.setRowFilter(null);

        } else {

            sorter.setRowFilter(
                    RowFilter.regexFilter(
                            "(?i)" + Pattern.quote(kata),
                            0, 1, 2));
        }
    }

    private Menu getMenuTerpilih() {

        int baris = tabel.getSelectedRow();

        if (baris == -1) {

            Tampilan.error(this,
                    "Pilih menu terlebih dahulu");

            return null;
        }

        int index = tabel.convertRowIndexToModel(baris);

        return daftarMenu.get(index);
    }

    private void formMenu(Menu menuLama) {

        if (!kelola) {
            return;
        }

        try {

            List<KategoriMenu> kategori =
                    kategoriDAO.getAll();

            if (kategori.isEmpty()) {

                Tampilan.error(this,
                        "Data kategori belum tersedia");

                return;
            }

            JTextField txtNama = Tampilan.input();

            JTextField txtHarga = Tampilan.input();

            JComboBox<String> cmbKategori =
                    new JComboBox<>();

            JCheckBox chkTersedia =
                    new JCheckBox("Menu tersedia", true);

            for (KategoriMenu k : kategori) {

                cmbKategori.addItem(
                        k.getNamaKategori());
            }

            if (menuLama != null) {

                txtNama.setText(menuLama.getNamaMenu());

                txtHarga.setText(
                        String.valueOf(menuLama.getHarga()));

                cmbKategori.setSelectedItem(
                        menuLama.getKategori()
                                .getNamaKategori());

                // ID menu tetap mengikuti kategori awal
                cmbKategori.setEnabled(false);

                chkTersedia.setSelected(
                        menuLama.isStatusTersedia());
            }

            JPanel form = new JPanel(
                    new GridLayout(0, 2, 10, 10));

            form.add(new JLabel("ID Menu"));

            form.add(new JLabel(menuLama == null
                    ? "Otomatis"
                    : menuLama.getIdMenu()));

            form.add(new JLabel("Nama Menu"));
            form.add(txtNama);

            form.add(new JLabel("Kategori"));
            form.add(cmbKategori);

            form.add(new JLabel("Harga (Rp)"));
            form.add(txtHarga);

            form.add(new JLabel("Ketersediaan"));
            form.add(chkTersedia);

            while (true) {

                int pilihan = JOptionPane.showConfirmDialog(
                        this,
                        form,
                        menuLama == null
                                ? "Tambah Menu"
                                : "Edit Menu",
                        JOptionPane.OK_CANCEL_OPTION,
                        JOptionPane.PLAIN_MESSAGE);

                if (pilihan != JOptionPane.OK_OPTION) {
                    return;
                }

                try {

                    String nama = txtNama.getText().trim();

                    double harga = Double.parseDouble(
                            txtHarga.getText().trim());

                    if (nama.isEmpty() || nama.length() > 100) {

                        throw new IllegalArgumentException(
                                "Nama menu wajib diisi, maksimal 100 karakter");
                    }

                    if (!Double.isFinite(harga)
                            || harga <= 0
                            || harga > 9999999999.99) {

                        throw new IllegalArgumentException(
                                "Harga menu tidak valid");
                    }

                    KategoriMenu kategoriDipilih =
                            kategori.get(
                                    cmbKategori.getSelectedIndex());

                    boolean berhasil;

                    if (menuLama == null) {

                        String idMenu =
                                buatIdMenu(kategoriDipilih);

                        Menu menuBaru = new Menu(
                                idMenu,
                                kategoriDipilih,
                                nama,
                                harga,
                                chkTersedia.isSelected(),
                                true
                        );

                        berhasil = menuDAO.tambahMenu(menuBaru);

                    } else {

                        Menu menuEdit = new Menu(
                                menuLama.getIdMenu(),
                                kategoriDipilih,
                                nama,
                                harga,
                                chkTersedia.isSelected(),
                                menuLama.isStatusAktif()
                        );

                        berhasil = menuDAO.ubahMenu(menuEdit);
                    }

                    if (berhasil) {

                        Tampilan.pesan(this,
                                "Data menu berhasil disimpan");

                        muatData();

                        return;

                    } else {

                        Tampilan.error(this,
                                "Data menu gagal disimpan");
                    }

                } catch (NumberFormatException e) {

                    Tampilan.error(this,
                            "Harga harus berupa angka");

                } catch (IllegalArgumentException e) {

                    Tampilan.error(this, e.getMessage());

                } catch (SQLException e) {

                    Tampilan.error(this,
                            "Gagal menyimpan menu:\n" +
                                    e.getMessage());
                }
            }

        } catch (SQLException e) {

            Tampilan.error(this, e.getMessage());
        }
    }

    private String buatIdMenu(KategoriMenu kategori)
            throws SQLException {

        String prefix;

        if (kategori.getNamaKategori()
                .equalsIgnoreCase("Makanan")) {

            prefix = "MKN";

        } else if (kategori.getNamaKategori()
                .equalsIgnoreCase("Minuman")) {

            prefix = "MNM";

        } else {

            throw new IllegalArgumentException(
                    "Kategori belum memiliki kode menu");
        }

        int nomorTerbesar = 0;

        for (Menu menu : menuDAO.getAll()) {

            String id = menu.getIdMenu();

            if (id.startsWith(prefix)) {

                try {

                    int nomor = Integer.parseInt(
                            id.substring(prefix.length()));

                    nomorTerbesar = Math.max(
                            nomorTerbesar, nomor);

                } catch (NumberFormatException e) {

                    // Abaikan ID dengan format berbeda
                }
            }
        }

        String idBaru = String.format(
                "%s%03d", prefix, nomorTerbesar + 1);

        if (idBaru.length() > 10) {

            throw new IllegalArgumentException(
                    "Kapasitas kode menu sudah habis");
        }

        return idBaru;
    }

    private void ubahStatus(boolean aktif) {

        if (!kelola) {
            return;
        }

        Menu menu = getMenuTerpilih();

        if (menu == null) {
            return;
        }

        if (menu.isStatusAktif() == aktif) {

            Tampilan.pesan(this,
                    "Menu sudah dalam status tersebut");

            return;
        }

        String aksi = aktif
                ? "mengaktifkan"
                : "menonaktifkan";

        int pilihan = JOptionPane.showConfirmDialog(
                this,
                "Yakin ingin " + aksi + " " +
                        menu.getNamaMenu() + "?",
                "Konfirmasi",
                JOptionPane.YES_NO_OPTION);

        if (pilihan != JOptionPane.YES_OPTION) {
            return;
        }

        try {

            boolean berhasil = aktif
                    ? menuDAO.aktifkanMenu(menu.getIdMenu())
                    : menuDAO.nonaktifkanMenu(menu.getIdMenu());

            if (berhasil) {

                Tampilan.pesan(this,
                        "Status menu berhasil diperbarui");

                muatData();

            } else {

                Tampilan.error(this,
                        "Status menu gagal diperbarui");
            }

        } catch (SQLException e) {

            Tampilan.error(this, e.getMessage());
        }
    }
}
