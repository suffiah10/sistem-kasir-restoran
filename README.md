# Sistem Kasir Restoran

Project tugas kelompok 3 mata kuliah Pemrograman Berorientasi Objek (PBO).

## Deskripsi Project

Sistem Kasir Restoran merupakan aplikasi desktop berbasis Java yang digunakan untuk membantu pengelolaan menu, transaksi pembayaran, antrean pesanan, dan laporan penjualan restoran.

Aplikasi ini menerapkan metode FIFO (First In First Out) untuk pengelolaan antrean pesanan dan metode Moving Average untuk menganalisis tren penjualan berdasarkan data penjualan harian.

## Fitur Aplikasi

### Admin
- Login dan logout
- Mengelola data menu
- Mengelola akun pengguna
- Melihat daftar menu
- Melihat riwayat transaksi
- Melihat menu terlaris
- Melihat laporan penjualan
- Melihat analisis Moving Average

### Kasir
- Login dan logout
- Melihat daftar menu
- Membuat transaksi pesanan
- Memproses pembayaran
- Mengelola antrean pesanan
- Melihat riwayat transaksi
- Melihat menu terlaris

### Manajer
- Login dan logout
- Melihat daftar menu
- Melihat riwayat transaksi
- Melihat menu terlaris
- Melihat laporan penjualan
- Melihat analisis Moving Average

## Teknologi yang Digunakan

- Java
- Java Swing
- MySQL/MariaDB
- JDBC
- IntelliJ IDEA
- XAMPP
- StarUML
- Git dan GitHub

## Penerapan Konsep PBO

- **Encapsulation:** penggunaan atribut private dan method public pada class model.
- **Abstraction:** penggunaan abstract class User.
- **Inheritance:** class Admin, Kasir, dan Manajer mewarisi class User.
- **Polymorphism:** penerapan overriding method pada class turunan User.
- **Interface:** penggunaan interface IAnalisis pada class AnalisisPenjualan.

## Metode yang Digunakan

### FIFO (First In First Out)

Metode FIFO digunakan untuk mengatur antrean pesanan restoran. Pesanan yang masuk terlebih dahulu akan diproses terlebih dahulu. Implementasi antrean menggunakan Queue dan LinkedList pada Java.

### Moving Average

Metode Simple Moving Average digunakan untuk menghitung rata-rata bergerak dari data penjualan harian berdasarkan periode yang dipilih pengguna. Hasil perhitungan ditampilkan dalam bentuk tabel dan grafik untuk membantu melihat tren penjualan.

## Struktur Project

```
sistem-kasir-restoran/
├── database/
│   ├── db_kasir_restoran.sql
│   └── README.md
├── docs/
│   └── UML/
├── lib/
├── src/
│   ├── config/
│   ├── dao/
│   ├── main/
│   ├── model/
│   ├── util/
│   └── view/
├── .gitignore
└── README.md
```

## Perancangan Sistem

Perancangan sistem dibuat menggunakan StarUML dan terdiri dari:

- Use Case Diagram
- Activity Diagram
- Class Diagram

File perancangan sistem tersedia pada folder [docs/UML](docs/UML).

## Cara Menjalankan Aplikasi

1. Clone repository menggunakan perintah berikut:

   ```
   git clone https://github.com/suffiah10/sistem-kasir-restoran.git
   ```

2. Buka project menggunakan IntelliJ IDEA.
3. Pastikan JDK sudah terpasang dan dikonfigurasi.
4. Jalankan Apache dan MySQL melalui XAMPP.
5. Buka phpMyAdmin dan buat database dengan nama `db_kasir_restoran`.
6. Import file `database/db_kasir_restoran.sql`.
7. Pastikan MySQL Connector/J pada folder `lib` sudah ditambahkan sebagai library project.
8. Sesuaikan konfigurasi database pada file `src/config/Koneksi.java`.

   Konfigurasi database yang digunakan dalam pengembangan:

    - Host: localhost
    - Port: 3307
    - Database: db_kasir_restoran
    - Username: root
    - Password: kosong

9. Jalankan file `src/main/Main.java`.
10. Login menggunakan akun demo yang tersedia pada database.

## Anggota Kelompok

**Kelompok 3**

| No. | Nama | NIM |
|---|---|---|
| 1 | Suffiah | 251603048 |
| 2 | Tria Nadirotun Yumna | 251603038 |
| 3 | Hendry | 251603053 |

## Tujuan Project

Project ini dibuat untuk memenuhi tugas mata kuliah Pemrograman Berorientasi Objek serta menerapkan konsep OOP, pengelolaan database, antarmuka desktop, algoritma FIFO, dan metode Moving Average dalam sebuah aplikasi sistem kasir restoran.