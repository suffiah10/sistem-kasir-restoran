-- phpMyAdmin SQL Dump
-- version 5.2.0
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1:3307
-- Generation Time: Dec 12, 2026 at 06:17 PM
-- Server version: 10.4.27-MariaDB
-- PHP Version: 7.4.33

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `db_kasir_restoran`
--

-- --------------------------------------------------------

--
-- Table structure for table `detail_transaksi`
--

CREATE TABLE `detail_transaksi` (
  `id_detail` int(11) NOT NULL,
  `id_transaksi` int(11) NOT NULL,
  `id_menu` varchar(10) NOT NULL,
  `jumlah` int(11) NOT NULL,
  `harga_satuan` decimal(12,2) NOT NULL,
  `subtotal` decimal(12,2) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `detail_transaksi`
--

INSERT INTO `detail_transaksi` (`id_detail`, `id_transaksi`, `id_menu`, `jumlah`, `harga_satuan`, `subtotal`) VALUES
(1, 1, 'MKN001', 2, '23000.00', '46000.00'),
(2, 1, 'MKN002', 1, '18000.00', '18000.00'),
(3, 2, 'MKN006', 1, '25000.00', '25000.00'),
(4, 2, 'MNM001', 1, '5000.00', '5000.00'),
(5, 2, 'MKN003', 1, '22000.00', '22000.00'),
(6, 3, 'MNM003', 1, '4000.00', '4000.00'),
(7, 3, 'MKN005', 1, '18000.00', '18000.00'),
(8, 4, 'MKN001', 2, '23000.00', '46000.00'),
(9, 4, 'MNM001', 2, '5000.00', '10000.00'),
(10, 5, 'MKN003', 1, '22000.00', '22000.00'),
(11, 5, 'MNM002', 1, '10000.00', '10000.00'),
(12, 6, 'MKN002', 2, '18000.00', '36000.00'),
(13, 6, 'MNM003', 2, '4000.00', '8000.00');

-- --------------------------------------------------------

--
-- Table structure for table `kategori_menu`
--

CREATE TABLE `kategori_menu` (
  `id_kategori` int(11) NOT NULL,
  `nama_kategori` varchar(50) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `kategori_menu`
--

INSERT INTO `kategori_menu` (`id_kategori`, `nama_kategori`) VALUES
(1, 'Makanan'),
(2, 'Minuman');

-- --------------------------------------------------------

--
-- Table structure for table `menu`
--

CREATE TABLE `menu` (
  `id_menu` varchar(10) NOT NULL,
  `id_kategori` int(11) NOT NULL,
  `nama_menu` varchar(100) NOT NULL,
  `harga` decimal(12,2) NOT NULL,
  `status_tersedia` tinyint(1) DEFAULT 1,
  `status_aktif` tinyint(1) DEFAULT 1
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `menu`
--

INSERT INTO `menu` (`id_menu`, `id_kategori`, `nama_menu`, `harga`, `status_tersedia`, `status_aktif`) VALUES
('MKN001', 1, 'Nasi Goreng', '23000.00', 1, 1),
('MKN002', 1, 'Mie Goreng', '18000.00', 1, 1),
('MKN003', 1, 'Ayam Geprek', '22000.00', 1, 1),
('MKN004', 1, 'Ayam Bakar', '25000.00', 1, 1),
('MKN005', 1, 'Soto Ayam', '18000.00', 1, 1),
('MKN006', 1, 'Nasi Ayam', '25000.00', 1, 1),
('MNM001', 2, 'Es Teh', '5000.00', 1, 1),
('MNM002', 2, 'Es Jeruk', '10000.00', 1, 1),
('MNM003', 2, 'Air Mineral', '4000.00', 1, 1),
('MNM004', 2, 'Jus Alpukat', '12000.00', 1, 1),
('MNM005', 2, 'Kopi Susu', '10000.00', 1, 1);

-- --------------------------------------------------------

--
-- Table structure for table `transaksi`
--

CREATE TABLE `transaksi` (
  `id_transaksi` int(11) NOT NULL,
  `id_user` int(11) NOT NULL,
  `kode_transaksi` varchar(30) NOT NULL,
  `nomor_antrean` int(11) NOT NULL,
  `waktu_transaksi` datetime DEFAULT current_timestamp(),
  `waktu_pembayaran` datetime DEFAULT NULL,
  `total_harga` decimal(12,2) NOT NULL,
  `jumlah_bayar` decimal(12,2) DEFAULT 0.00,
  `kembalian` decimal(12,2) DEFAULT 0.00,
  `status_pembayaran` enum('belum_bayar','lunas') DEFAULT 'belum_bayar',
  `status_pesanan` enum('menunggu','diproses','selesai','batal') DEFAULT 'menunggu'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `transaksi`
--

INSERT INTO `transaksi` (`id_transaksi`, `id_user`, `kode_transaksi`, `nomor_antrean`, `waktu_transaksi`, `waktu_pembayaran`, `total_harga`, `jumlah_bayar`, `kembalian`, `status_pembayaran`, `status_pesanan`) VALUES
(1, 2, 'TRX-11BCCEF61B6A419DB552', 1, '2026-12-12 21:47:30', '2026-12-12 21:49:20', '64000.00', '100000.00', '36000.00', 'lunas', 'selesai'),
(2, 2, 'TRX-4D03508C24F442CE9345', 2, '2026-12-12 23:13:52', '2026-12-12 23:13:52', '52000.00', '70000.00', '18000.00', 'lunas', 'selesai'),
(3, 2, 'TRX-A84D744F222448BAB8FF', 3, '2026-12-12 23:14:39', '2026-12-12 23:14:39', '22000.00', '50000.00', '28000.00', 'lunas', 'selesai'),
(4, 2, 'TRX-DB856FA72E5E415A9010', 1, '2026-12-13 00:01:18', '2026-12-13 00:01:18', '56000.00', '60000.00', '4000.00', 'lunas', 'selesai'),
(5, 2, 'TRX-FED0049CC6FE430396C7', 2, '2026-12-13 00:01:41', '2026-12-13 00:01:41', '32000.00', '50000.00', '18000.00', 'lunas', 'selesai'),
(6, 2, 'TRX-F770CDE39E8541C3ACAA', 3, '2026-12-13 00:02:18', '2026-12-13 00:02:18', '44000.00', '50000.00', '6000.00', 'lunas', 'selesai');

-- --------------------------------------------------------

--
-- Table structure for table `users`
--

CREATE TABLE `users` (
  `id_user` int(11) NOT NULL,
  `nama` varchar(100) NOT NULL,
  `username` varchar(50) NOT NULL,
  `password_hash` varchar(255) NOT NULL,
  `role` enum('admin','kasir','manajer') NOT NULL,
  `status_aktif` tinyint(1) DEFAULT 1
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `users`
--

INSERT INTO `users` (`id_user`, `nama`, `username`, `password_hash`, `role`, `status_aktif`) VALUES
(1, 'admin', 'admin', 'WVvwc1d+BZpinzHQn1AW3w==:PRbesZ3HnTy4opEsvesm2bQFliJznf4C0ufyHICogws=', 'admin', 1),
(2, 'kasir', 'kasir', 'rBayqQNggTviqXkUcBq1hQ==:YvgCYfrog1LW1jGEYu7MEnIco13PDvnfJbtlve+5GtI=', 'kasir', 1),
(3, 'manajer', 'manajer', '8GDDIy98HjOdjApRVX9Znw==:UAbApfZTvNfdVNieIFharAuWcJ4qn1BES8QKdTWncpo=', 'manajer', 1);

--
-- Indexes for dumped tables
--

--
-- Indexes for table `detail_transaksi`
--
ALTER TABLE `detail_transaksi`
  ADD PRIMARY KEY (`id_detail`),
  ADD KEY `idx_detail_id_transaksi` (`id_transaksi`),
  ADD KEY `idx_detail_id_menu` (`id_menu`);

--
-- Indexes for table `kategori_menu`
--
ALTER TABLE `kategori_menu`
  ADD PRIMARY KEY (`id_kategori`),
  ADD UNIQUE KEY `uq_kategori_menu_nama` (`nama_kategori`);

--
-- Indexes for table `menu`
--
ALTER TABLE `menu`
  ADD PRIMARY KEY (`id_menu`),
  ADD KEY `idx_menu_id_kategori` (`id_kategori`);

--
-- Indexes for table `transaksi`
--
ALTER TABLE `transaksi`
  ADD PRIMARY KEY (`id_transaksi`),
  ADD UNIQUE KEY `uq_transaksi_kode` (`kode_transaksi`),
  ADD KEY `idx_transaksi_id_user` (`id_user`),
  ADD KEY `idx_transaksi_antrean` (`status_pesanan`,`nomor_antrean`,`waktu_transaksi`);

--
-- Indexes for table `users`
--
ALTER TABLE `users`
  ADD PRIMARY KEY (`id_user`),
  ADD UNIQUE KEY `uq_users_username` (`username`);

--
-- AUTO_INCREMENT for dumped tables
--

--
-- AUTO_INCREMENT for table `detail_transaksi`
--
ALTER TABLE `detail_transaksi`
  MODIFY `id_detail` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=14;

--
-- AUTO_INCREMENT for table `kategori_menu`
--
ALTER TABLE `kategori_menu`
  MODIFY `id_kategori` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=3;

--
-- AUTO_INCREMENT for table `transaksi`
--
ALTER TABLE `transaksi`
  MODIFY `id_transaksi` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=7;

--
-- AUTO_INCREMENT for table `users`
--
ALTER TABLE `users`
  MODIFY `id_user` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=4;

--
-- Constraints for dumped tables
--

--
-- Constraints for table `detail_transaksi`
--
ALTER TABLE `detail_transaksi`
  ADD CONSTRAINT `fk_detail_menu` FOREIGN KEY (`id_menu`) REFERENCES `menu` (`id_menu`) ON UPDATE CASCADE,
  ADD CONSTRAINT `fk_detail_transaksi` FOREIGN KEY (`id_transaksi`) REFERENCES `transaksi` (`id_transaksi`) ON DELETE CASCADE ON UPDATE CASCADE;

--
-- Constraints for table `menu`
--
ALTER TABLE `menu`
  ADD CONSTRAINT `fk_menu_kategori` FOREIGN KEY (`id_kategori`) REFERENCES `kategori_menu` (`id_kategori`) ON UPDATE CASCADE;

--
-- Constraints for table `transaksi`
--
ALTER TABLE `transaksi`
  ADD CONSTRAINT `fk_transaksi_user` FOREIGN KEY (`id_user`) REFERENCES `users` (`id_user`) ON UPDATE CASCADE;
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
