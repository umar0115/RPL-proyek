-- Skema basis data modul Data Mining Persediaan Stok - Toko Sembako Berkah Jaya
-- MySQL 8 / MariaDB 10.x. Tabel admin, produk, transaksi, detail_transaksi merepresentasikan modul transaksi
-- Tokosembako yang sudah ada (jika tabel Anda sudah ada, lewati blok tersebut dan sesuaikan nama kolom pada PenjualanDAOImpl).
CREATE DATABASE IF NOT EXISTS db_tokosembako CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE db_tokosembako;

-- ---------------------------------------------------------------- modul transaksi (sudah ada)
CREATE TABLE IF NOT EXISTS admin (
    id_admin      INT AUTO_INCREMENT PRIMARY KEY,
    username      VARCHAR(50)  NOT NULL UNIQUE,
    password_hash VARCHAR(200) NOT NULL,            -- PBKDF2-HMAC-SHA256 (NFR-05)
    nama          VARCHAR(100) NOT NULL
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS produk (
    kode_produk VARCHAR(20)  PRIMARY KEY,
    nama_produk VARCHAR(100) NOT NULL,
    sisa_stok   INT          NOT NULL DEFAULT 0
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS transaksi (
    id_transaksi VARCHAR(30) PRIMARY KEY,
    tanggal      DATE        NOT NULL,
    INDEX idx_transaksi_tanggal (tanggal)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS detail_transaksi (
    id_detail    INT AUTO_INCREMENT PRIMARY KEY,
    id_transaksi VARCHAR(30) NOT NULL,
    kode_produk  VARCHAR(20) NOT NULL,
    jumlah       INT         NOT NULL,
    FOREIGN KEY (id_transaksi) REFERENCES transaksi(id_transaksi),
    FOREIGN KEY (kode_produk)  REFERENCES produk(kode_produk)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------- modul data mining (baru)
CREATE TABLE IF NOT EXISTS analisis (
    id_analisis    INT AUTO_INCREMENT PRIMARY KEY,
    id_admin       INT      NOT NULL,
    periode_awal   DATE     NOT NULL,
    periode_akhir  DATE     NOT NULL,
    jumlah_k       INT      NOT NULL,
    tanggal_proses DATETIME NOT NULL,
    iterasi        INT      NOT NULL,
    jumlah_produk  INT      NOT NULL,
    sse            DOUBLE   NOT NULL,
    FOREIGN KEY (id_admin) REFERENCES admin(id_admin)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS klaster (
    id_klaster       INT AUTO_INCREMENT PRIMARY KEY,
    id_analisis      INT         NOT NULL,
    nomor            INT         NOT NULL,
    nama_klaster     VARCHAR(30) NOT NULL,
    centroid_terjual DOUBLE      NOT NULL,
    centroid_stok    DOUBLE      NOT NULL,
    rata_terjual     DOUBLE      NOT NULL,
    rata_stok        DOUBLE      NOT NULL,
    jumlah_anggota   INT         NOT NULL,
    FOREIGN KEY (id_analisis) REFERENCES analisis(id_analisis) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS hasil_klaster (
    id_hasil       INT AUTO_INCREMENT PRIMARY KEY,
    id_analisis    INT         NOT NULL,
    kode_produk    VARCHAR(20) NOT NULL,
    id_klaster     INT         NOT NULL,
    jumlah_terjual INT         NOT NULL,
    sisa_stok      INT         NOT NULL,
    x_norm         DOUBLE      NOT NULL,
    y_norm         DOUBLE      NOT NULL,
    FOREIGN KEY (id_analisis) REFERENCES analisis(id_analisis) ON DELETE CASCADE,
    FOREIGN KEY (id_klaster)  REFERENCES klaster(id_klaster)   ON DELETE CASCADE,
    FOREIGN KEY (kode_produk) REFERENCES produk(kode_produk)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS laporan (
    id_laporan  INT AUTO_INCREMENT PRIMARY KEY,
    id_analisis INT         NOT NULL,
    format      VARCHAR(10) NOT NULL,
    dibuat_pada DATETIME    NOT NULL,
    FOREIGN KEY (id_analisis) REFERENCES analisis(id_analisis) ON DELETE CASCADE
) ENGINE=InnoDB;
