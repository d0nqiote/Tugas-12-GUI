-- Opsional : Database.siapkan() sudah membuat semua ini otomatis saat Menu dibuka.
-- Database ini adalah file SQLite (gaji_parkir.db di folder program). Bisa dibuka dengan "DB Browser for SQLite"
-- kalau mau melihat atau menjalankan query secara manual.

CREATE TABLE IF NOT EXISTS pegawai (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    sesi TEXT NOT NULL,
    nip TEXT NOT NULL,
    nama TEXT NOT NULL,
    alamat TEXT NOT NULL,
    jenis_kelamin TEXT NOT NULL,
    golongan INTEGER NOT NULL,
    jam_datang TEXT NOT NULL,
    jam_pulang TEXT NOT NULL,
    lama_kerja TEXT NOT NULL,
    lembur TEXT NOT NULL,
    gaji_pokok INTEGER NOT NULL,
    gaji_lembur INTEGER NOT NULL,
    total_gaji INTEGER NOT NULL,
    status_kerja TEXT NOT NULL,
    status_antrian TEXT NOT NULL DEFAULT 'ANTRI',
    waktu_masuk TEXT NOT NULL DEFAULT (datetime('now', 'localtime')),
    waktu_dihapus TEXT NULL
);

CREATE TABLE IF NOT EXISTS kendaraan (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    sesi TEXT NOT NULL,
    plat TEXT NOT NULL,
    jenis TEXT NOT NULL,
    tipe_pemilik INTEGER NOT NULL,   -- 1 umum tanpa identitas, 2 umum dengan identitas, 3 pegawai
    nip_pemilik TEXT NULL,
    nama_pemilik TEXT NULL,
    alamat_pemilik TEXT NULL,
    jk_pemilik TEXT NULL,
    golongan_pemilik INTEGER NULL,
    jam_masuk TEXT NOT NULL,
    jam_keluar TEXT NOT NULL,
    lama_parkir TEXT NOT NULL,
    tarif INTEGER NOT NULL,
    satuan TEXT NOT NULL,
    jumlah_satuan INTEGER NOT NULL,
    biaya INTEGER NOT NULL,
    status_antrian TEXT NOT NULL DEFAULT 'ANTRI',
    waktu_masuk TEXT NOT NULL DEFAULT (datetime('now', 'localtime')),
    waktu_dihapus TEXT NULL
);

-- status_antrian : ANTRI = masih di queue (dimuat kembali saat program dibuka), DIHAPUS = sudah di-dequeue (riwayat)

-- Contoh query laporan
-- SELECT sesi, COUNT(*) AS jumlah, SUM(total_gaji) AS total FROM pegawai GROUP BY sesi;
-- SELECT * FROM pegawai WHERE status_antrian = 'DIHAPUS' ORDER BY waktu_dihapus DESC;
-- SELECT jenis, COUNT(*) AS jumlah, SUM(biaya) AS pendapatan FROM kendaraan GROUP BY jenis;
