CREATE DATABASE IF NOT EXISTS db_motocare
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE db_motocare;

-- 1. Tabel Master: pengguna
CREATE TABLE pengguna (
    id_pengguna INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    nama_lengkap VARCHAR(100) NOT NULL,
    role ENUM('ADMIN', 'KASIR') NOT NULL,
    CONSTRAINT uq_pengguna_username UNIQUE (username)
) ENGINE=InnoDB;

-- 2. Tabel Master: pelanggan
CREATE TABLE pelanggan (
    id_pelanggan INT AUTO_INCREMENT PRIMARY KEY,
    nama VARCHAR(100) NOT NULL,
    no_telepon VARCHAR(20) NOT NULL,
    no_polisi VARCHAR(15) NOT NULL,
    tipe_motor VARCHAR(60) NOT NULL,
    CONSTRAINT uq_pelanggan_no_polisi UNIQUE (no_polisi)
) ENGINE=InnoDB;

-- 3. Tabel Master: suku_cadang
CREATE TABLE suku_cadang (
    id_suku_cadang INT AUTO_INCREMENT PRIMARY KEY,
    kode_barang VARCHAR(20) NOT NULL,
    nama_barang VARCHAR(100) NOT NULL,
    harga_jual DECIMAL(12,2) NOT NULL,
    stok INT NOT NULL DEFAULT 0,
    stok_minimum INT NOT NULL DEFAULT 5,
    CONSTRAINT uq_suku_cadang_kode UNIQUE (kode_barang),
    CONSTRAINT chk_suku_cadang_harga CHECK (harga_jual >= 0),
    CONSTRAINT chk_suku_cadang_stok CHECK (stok >= 0),
    CONSTRAINT chk_suku_cadang_stok_min CHECK (stok_minimum >= 0)
) ENGINE=InnoDB;

-- 4. Tabel Transaksi (Header): servis
CREATE TABLE servis (
    id_servis INT AUTO_INCREMENT PRIMARY KEY,
    no_servis VARCHAR(20) NOT NULL,
    id_pelanggan INT NOT NULL,
    id_pengguna INT NOT NULL,
    tanggal_masuk DATETIME NOT NULL,
    keluhan TEXT NOT NULL,
    biaya_jasa DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    total_biaya DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    status_servis ENUM('MENUNGGU', 'SELESAI_DIKERJAKAN') NOT NULL DEFAULT 'MENUNGGU',
    status_bayar ENUM('BELUM_LUNAS', 'LUNAS') NOT NULL DEFAULT 'BELUM_LUNAS',
    jumlah_bayar DECIMAL(12,2) NULL,
    kembalian DECIMAL(12,2) NULL,
    tanggal_bayar DATETIME NULL,
    CONSTRAINT uq_servis_no UNIQUE (no_servis),
    CONSTRAINT fk_servis_pelanggan FOREIGN KEY (id_pelanggan)
        REFERENCES pelanggan (id_pelanggan)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_servis_pengguna FOREIGN KEY (id_pengguna)
        REFERENCES pengguna (id_pengguna)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT chk_servis_biaya CHECK (biaya_jasa >= 0 AND total_biaya >= 0)
) ENGINE=InnoDB;

-- 5. Tabel Transaksi (Detail): detail_servis
CREATE TABLE detail_servis (
    id_detail INT AUTO_INCREMENT PRIMARY KEY,
    id_servis INT NOT NULL,
    id_suku_cadang INT NOT NULL,
    jumlah INT NOT NULL,
    harga_satuan DECIMAL(12,2) NOT NULL,
    subtotal DECIMAL(12,2) NOT NULL,
    CONSTRAINT fk_detail_servis_servis FOREIGN KEY (id_servis)
        REFERENCES servis (id_servis)
        ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_detail_servis_suku_cadang FOREIGN KEY (id_suku_cadang)
        REFERENCES suku_cadang (id_suku_cadang)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT chk_detail_jumlah CHECK (jumlah > 0),
    CONSTRAINT chk_detail_harga CHECK (harga_satuan >= 0 AND subtotal >= 0)
) ENGINE=InnoDB;

-- 6. Tabel Transaksi: restok
CREATE TABLE restok (
    id_restok INT AUTO_INCREMENT PRIMARY KEY,
    no_restok VARCHAR(20) NOT NULL,
    id_suku_cadang INT NOT NULL,
    id_pengguna INT NOT NULL,
    tanggal_restok DATETIME NOT NULL,
    supplier VARCHAR(100) NOT NULL,
    jumlah_masuk INT NOT NULL,
    harga_beli_satuan DECIMAL(12,2) NOT NULL,
    total_beli DECIMAL(12,2) NOT NULL,
    CONSTRAINT uq_restok_no UNIQUE (no_restok),
    CONSTRAINT fk_restok_suku_cadang FOREIGN KEY (id_suku_cadang)
        REFERENCES suku_cadang (id_suku_cadang)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_restok_pengguna FOREIGN KEY (id_pengguna)
        REFERENCES pengguna (id_pengguna)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT chk_restok_jumlah CHECK (jumlah_masuk > 0),
    CONSTRAINT chk_restok_harga CHECK (harga_beli_satuan >= 0 AND total_beli >= 0)
) ENGINE=InnoDB;

CREATE INDEX idx_servis_status ON servis (status_servis, status_bayar);
CREATE INDEX idx_servis_tanggal ON servis (tanggal_masuk);
CREATE INDEX idx_suku_cadang_nama ON suku_cadang (nama_barang);