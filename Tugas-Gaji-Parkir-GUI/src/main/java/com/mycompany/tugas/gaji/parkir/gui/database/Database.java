package com.mycompany.tugas.gaji.parkir.gui.database;

import com.mycompany.tugas.gaji.parkir.gui.model.Kendaraan;
import com.mycompany.tugas.gaji.parkir.gui.model.Pegawai;
import com.mycompany.tugas.gaji.parkir.gui.model.Person;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.text.SimpleDateFormat;
import java.util.Date;

//DATABASE MySQL (Laragon) : hanya mencatat data (arsip), queue tetap di memori dan tidak dimuat ulang.
//Semua method mengembalikan true jika berhasil. Jika gagal, alasannya ada di getPesanError()
//dan program tetap berjalan.
public class Database{
    static final String HOST = "localhost";
    static final String PORT = "3306";
    static final String NAMA_DB = "db_gaji_parkir";
    static final String USER = "root";
    static final String PASSWORD = "";   //Laragon : root tanpa password
    static final String OPSI = "?useSSL=false&allowPublicKeyRetrieval=true&connectTimeout=3000&serverTimezone=Asia/Jakarta";

    //penanda sekali jalan program, supaya data tiap kali program dibuka bisa dibedakan
    static final String SESI = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());

    static final String SQL_PEGAWAI =
        "CREATE TABLE IF NOT EXISTS pegawai ( " +
        "    id INT AUTO_INCREMENT PRIMARY KEY, " +
        "    sesi VARCHAR(19) NOT NULL, " +
        "    nip VARCHAR(30) NOT NULL, " +
        "    nama VARCHAR(100) NOT NULL, " +
        "    alamat VARCHAR(200) NOT NULL, " +
        "    jenis_kelamin CHAR(1) NOT NULL, " +
        "    golongan TINYINT NOT NULL, " +
        "    jam_datang TIME NOT NULL, " +
        "    jam_pulang TIME NOT NULL, " +
        "    lama_kerja TIME NOT NULL, " +
        "    lembur TIME NOT NULL, " +
        "    gaji_pokok BIGINT NOT NULL, " +
        "    gaji_lembur BIGINT NOT NULL, " +
        "    total_gaji BIGINT NOT NULL, " +
        "    status_kerja VARCHAR(12) NOT NULL, " +
        "    status_antrian VARCHAR(10) NOT NULL DEFAULT 'ANTRI', " +
        "    waktu_masuk TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, " +
        "    waktu_dihapus TIMESTAMP NULL DEFAULT NULL " +
        ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 ";
    static final String SQL_KENDARAAN =
        "CREATE TABLE IF NOT EXISTS kendaraan ( " +
        "    id INT AUTO_INCREMENT PRIMARY KEY, " +
        "    sesi VARCHAR(19) NOT NULL, " +
        "    plat VARCHAR(15) NOT NULL, " +
        "    jenis VARCHAR(10) NOT NULL, " +
        "    tipe_pemilik TINYINT NOT NULL COMMENT '1 umum tanpa identitas, 2 umum dengan identitas, 3 pegawai', " +
        "    nip_pemilik VARCHAR(30) NULL, " +
        "    nama_pemilik VARCHAR(100) NULL, " +
        "    alamat_pemilik VARCHAR(200) NULL, " +
        "    jk_pemilik CHAR(1) NULL, " +
        "    golongan_pemilik TINYINT NULL, " +
        "    jam_masuk TIME NOT NULL, " +
        "    jam_keluar TIME NOT NULL, " +
        "    lama_parkir TIME NOT NULL, " +
        "    tarif BIGINT NOT NULL, " +
        "    satuan VARCHAR(5) NOT NULL, " +
        "    jumlah_satuan INT NOT NULL, " +
        "    biaya BIGINT NOT NULL, " +
        "    status_antrian VARCHAR(10) NOT NULL DEFAULT 'ANTRI', " +
        "    waktu_masuk TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, " +
        "    waktu_dihapus TIMESTAMP NULL DEFAULT NULL " +
        ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 ";

    private static String pesanError = "";

    public static String getPesanError(){
        return pesanError;
    }

    //pesan error yang lebih mudah dipahami
    private static String terjemahkan(SQLException e){
        String hasil = e.getMessage();

        if(hasil != null && hasil.contains("No suitable driver")){
            hasil = "Driver MySQL belum ada di proyek. Tambahkan dependency mysql-connector-j di pom.xml, lalu Clean and Build.";
        }
        return hasil;
    }

    //KONEKSI
    private static Connection buka(boolean denganDb) throws SQLException{
        String url = "jdbc:mysql://" + HOST + ":" + PORT + "/";

        if(denganDb){
            url += NAMA_DB;
        }
        return DriverManager.getConnection(url + OPSI, USER, PASSWORD);
    }

    //buat database dan tabel jika belum ada (dipanggil sekali saat Menu dibuka)
    public static boolean siapkan(){
        boolean hasil = false;

        try(Connection c = buka(false); Statement st = c.createStatement()){
            st.executeUpdate("CREATE DATABASE IF NOT EXISTS " + NAMA_DB + " CHARACTER SET utf8mb4");
            st.executeUpdate("USE " + NAMA_DB);
            st.executeUpdate(SQL_PEGAWAI);
            st.executeUpdate(SQL_KENDARAAN);
            hasil = true;
        } catch(SQLException e){
            pesanError = terjemahkan(e);
        }
        return hasil;
    }

    //PEGAWAI
    //catat pegawai yang masuk antrian (enqueue), id baris disimpan ke objek
    public static boolean simpanPegawai(Pegawai p){
        boolean hasil = false;
        String sql = "INSERT INTO pegawai (sesi, nip, nama, alamat, jenis_kelamin, golongan, jam_datang, jam_pulang, "
            + "lama_kerja, lembur, gaji_pokok, gaji_lembur, total_gaji, status_kerja) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?)";

        try(Connection c = buka(true); PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)){
            ps.setString(1, SESI);
            ps.setString(2, p.getNIP());
            ps.setString(3, p.getNama());
            ps.setString(4, p.getAlamat());
            ps.setString(5, String.valueOf(p.getJenisKelamin()));
            ps.setInt(6, p.getGol());
            ps.setString(7, p.getJamDatang().outputDalam());
            ps.setString(8, p.getJamPulang().outputDalam());
            ps.setString(9, p.hitungLamaKerja().outputDalam());
            ps.setString(10, p.hitungLembur().outputDalam());
            ps.setLong(11, p.hitungGajiPokok());
            ps.setLong(12, p.hitungGajiLembur());
            ps.setLong(13, p.hitungTotalGaji());
            ps.setString(14, p.hitungStatus());
            ps.executeUpdate();

            try(ResultSet rs = ps.getGeneratedKeys()){
                if(rs.next()){
                    p.setIdDb(rs.getInt(1));
                }
            }
            hasil = true;
        } catch(SQLException e){
            pesanError = terjemahkan(e);
        }
        return hasil;
    }
    //tandai pegawai yang di-dequeue (baris tidak dihapus supaya riwayatnya tetap ada)
    public static boolean tandaiPegawaiDihapus(Pegawai p){
        return tandaiDihapus("pegawai", p.getIdDb());
    }

    //KENDARAAN
    //catat kendaraan yang masuk antrian (enqueue), id baris disimpan ke objek
    public static boolean simpanKendaraan(Kendaraan K){
        boolean hasil = false;
        Person pemilik = K.getPemilik();
        int tipe = 1;
        String sql = "INSERT INTO kendaraan (sesi, plat, jenis, tipe_pemilik, nip_pemilik, nama_pemilik, alamat_pemilik, "
            + "jk_pemilik, golongan_pemilik, jam_masuk, jam_keluar, lama_parkir, tarif, satuan, jumlah_satuan, biaya) "
            + "VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";

        if(pemilik != null && pemilik.adalahPegawai()){
            tipe = 3;
        } else if(pemilik != null){
            tipe = 2;
        }

        try(Connection c = buka(true); PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)){
            ps.setString(1, SESI);
            ps.setString(2, K.getPlat());
            ps.setString(3, K.getJenis());
            ps.setInt(4, tipe);
            ps.setNull(5, Types.VARCHAR);
            ps.setNull(6, Types.VARCHAR);
            ps.setNull(7, Types.VARCHAR);
            ps.setNull(8, Types.CHAR);
            ps.setNull(9, Types.TINYINT);
            if(pemilik != null){
                ps.setString(6, pemilik.getNama());
                ps.setString(7, pemilik.getAlamat());
                ps.setString(8, String.valueOf(pemilik.getJenisKelamin()));
            }
            if(tipe == 3){
                Pegawai pg = (Pegawai) pemilik;

                ps.setString(5, pg.getNIP());
                ps.setInt(9, pg.getGol());
            }
            ps.setString(10, K.getJamMasuk().outputDalam());
            ps.setString(11, K.getJamKeluar().outputDalam());
            ps.setString(12, K.hitungLamaParkir().outputDalam());
            ps.setLong(13, K.hitungTarif());
            ps.setString(14, K.hitungSatuanTeks());
            ps.setInt(15, K.hitungSatuan());
            ps.setLong(16, K.hitungBiaya());
            ps.executeUpdate();

            try(ResultSet rs = ps.getGeneratedKeys()){
                if(rs.next()){
                    K.setIdDb(rs.getInt(1));
                }
            }
            hasil = true;
        } catch(SQLException e){
            pesanError = terjemahkan(e);
        }
        return hasil;
    }
    public static boolean tandaiKendaraanDihapus(Kendaraan K){
        return tandaiDihapus("kendaraan", K.getIdDb());
    }

    //UMUM : status_antrian jadi DIHAPUS + waktu_dihapus (id 0 = tidak pernah tersimpan, tidak ada yang diubah)
    private static boolean tandaiDihapus(String tabel, int id){
        boolean hasil = true;

        if(id != 0){
            hasil = false;
            try(Connection c = buka(true);
                PreparedStatement ps = c.prepareStatement("UPDATE " + tabel
                    + " SET status_antrian = 'DIHAPUS', waktu_dihapus = NOW() WHERE id = ?")){
                ps.setInt(1, id);
                ps.executeUpdate();
                hasil = true;
            } catch(SQLException e){
                pesanError = terjemahkan(e);
            }
        }
        return hasil;
    }
}
