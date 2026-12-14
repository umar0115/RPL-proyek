-- Skema tambahan untuk database lama (db_tokosembako) yang sudah punya tabel produk, billing, transaksi, user, dll.
-- Hanya MENAMBAH 5 tabel baru; tidak mengubah atau menghapus tabel lama dan tanpa FOREIGN KEY ke tabel lama.
-- Aman dijalankan berulang kali.
USE db_tokosembako;

-- akun login khusus modul data mining (terpisah dari tabel admin/user lama)
CREATE TABLE IF NOT EXISTS admin_dm (
    id_admin      INT AUTO_INCREMENT PRIMARY KEY,
    username      VARCHAR(50)  NOT NULL UNIQUE,
    password_hash VARCHAR(200) NOT NULL,
    nama          VARCHAR(100) NOT NULL
) ENGINE=InnoDB;

INSERT IGNORE INTO admin_dm (id_admin, username, password_hash, nama)
VALUES (1, 'admin', 'pbkdf2$65536$gMMIpVa/+IcHfadajyoI+A==$FVWmplMz0dVxERnX4CUyFHZXQsYGpzDt7FXwWa1LhbQ=', 'Pemilik Toko');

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
    FOREIGN KEY (id_admin) REFERENCES admin_dm(id_admin)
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

-- kode_produk = produk.prodid (varchar(10)); sengaja tanpa FK ke tabel produk lama
CREATE TABLE IF NOT EXISTS hasil_klaster (
    id_hasil       INT AUTO_INCREMENT PRIMARY KEY,
    id_analisis    INT         NOT NULL,
    kode_produk    VARCHAR(10) NOT NULL,
    id_klaster     INT         NOT NULL,
    jumlah_terjual INT         NOT NULL,
    sisa_stok      INT         NOT NULL,
    x_norm         DOUBLE      NOT NULL,
    y_norm         DOUBLE      NOT NULL,
    FOREIGN KEY (id_analisis) REFERENCES analisis(id_analisis) ON DELETE CASCADE,
    FOREIGN KEY (id_klaster)  REFERENCES klaster(id_klaster)   ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS laporan (
    id_laporan  INT AUTO_INCREMENT PRIMARY KEY,
    id_analisis INT         NOT NULL,
    format      VARCHAR(10) NOT NULL,
    dibuat_pada DATETIME    NOT NULL,
    FOREIGN KEY (id_analisis) REFERENCES analisis(id_analisis) ON DELETE CASCADE
) ENGINE=InnoDB;
