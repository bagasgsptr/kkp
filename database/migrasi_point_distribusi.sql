-- =====================================================================
-- Migrasi: Lokasi Stok / Point Distribusi untuk Barang Keluar
-- Jalankan SEKALI pada database `inventori` yang sudah berisi data.
-- Aman dijalankan ulang (hanya menambah yang belum ada).
-- =====================================================================

CREATE TABLE IF NOT EXISTS `tmdistribusi` (
  `id` int NOT NULL AUTO_INCREMENT,
  `kode` varchar(10) NOT NULL,
  `nama` varchar(50) NOT NULL,
  `alamat` varchar(200) NOT NULL,
  `no_telp` varchar(15) NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

DROP PROCEDURE IF EXISTS migrasi_point_distribusi;

DELIMITER $$
CREATE PROCEDURE migrasi_point_distribusi()
BEGIN
  -- kolom tujuan distribusi pada transaksi barang keluar
  IF NOT EXISTS (SELECT 1 FROM information_schema.columns
                 WHERE table_schema = DATABASE()
                   AND table_name = 'trbarang_keluar'
                   AND column_name = 'id_distribusi') THEN
    ALTER TABLE `trbarang_keluar` ADD COLUMN `id_distribusi` int DEFAULT NULL;
  END IF;

  -- kolom lama id_pelanggan (fitur pelanggan sudah dihapus) dibuat boleh kosong
  -- supaya simpan transaksi keluar tidak gagal
  IF EXISTS (SELECT 1 FROM information_schema.columns
             WHERE table_schema = DATABASE()
               AND table_name = 'trbarang_keluar'
               AND column_name = 'id_pelanggan') THEN
    ALTER TABLE `trbarang_keluar` MODIFY `id_pelanggan` int DEFAULT NULL;
  END IF;
END$$
DELIMITER ;

CALL migrasi_point_distribusi();
DROP PROCEDURE migrasi_point_distribusi;
