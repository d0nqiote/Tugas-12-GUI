-- Opsional : Database.siapkan() sudah membuat semua ini otomatis saat Menu dibuka.
-- Jalankan di HeidiSQL / phpMyAdmin (Laragon) kalau mau membuatnya manual.
CREATE DATABASE IF NOT EXISTS db_gaji_parkir CHARACTER SET utf8mb4;
USE db_gaji_parkir;

CREATE TABLE IF NOT EXISTS pegawai (
    id INT AUTO_INCREMENT PRIMARY KEY,
    sesi VARCHAR(19) NOT NULL,
    nip VARCHAR(30) NOT NULL,
    nama VARCHAR(100) NOT NULL,
    alamat VARCHAR(200) NOT NULL,
    jenis_kelamin CHAR(1) NOT NULL,
    golongan TINYINT NOT NULL,
    jam_datang TIME NOT NULL,
    jam_pulang TIME NOT NULL,
    lama_kerja TIME NOT NULL,
    lembur TIME NOT NULL,
    gaji_pokok BIGINT NOT NULL,
    gaji_lembur BIGINT NOT NULL,
    total_gaji BIGINT NOT NULL,
    status_kerja VARCHAR(12) NOT NULL,
    status_antrian VARCHAR(10) NOT NULL DEFAULT 'ANTRI',
    waktu_masuk TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    waktu_dihapus TIMESTAMP NULL DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS kendaraan (
    id INT AUTO_INCREMENT PRIMARY KEY,
    sesi VARCHAR(19) NOT NULL,
    plat VARCHAR(15) NOT NULL,
    jenis VARCHAR(10) NOT NULL,
    tipe_pemilik TINYINT NOT NULL COMMENT '1 umum tanpa identitas, 2 umum dengan identitas, 3 pegawai',
    nip_pemilik VARCHAR(30) NULL,
    nama_pemilik VARCHAR(100) NULL,
    alamat_pemilik VARCHAR(200) NULL,
    jk_pemilik CHAR(1) NULL,
    golongan_pemilik TINYINT NULL,
    jam_masuk TIME NOT NULL,
    jam_keluar TIME NOT NULL,
    lama_parkir TIME NOT NULL,
    tarif BIGINT NOT NULL,
    satuan VARCHAR(5) NOT NULL,
    jumlah_satuan INT NOT NULL,
    biaya BIGINT NOT NULL,
    status_antrian VARCHAR(10) NOT NULL DEFAULT 'ANTRI',
    waktu_masuk TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    waktu_dihapus TIMESTAMP NULL DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Contoh query laporan
-- SELECT sesi, COUNT(*) AS jumlah, SUM(total_gaji) AS total FROM pegawai GROUP BY sesi;
-- SELECT * FROM pegawai WHERE status_antrian = 'DIHAPUS' ORDER BY waktu_dihapus DESC;
-- SELECT jenis, COUNT(*) AS jumlah, SUM(biaya) AS pendapatan FROM kendaraan GROUP BY jenis;
