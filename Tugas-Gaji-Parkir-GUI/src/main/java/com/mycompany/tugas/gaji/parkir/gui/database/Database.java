package com.mycompany.tugas.gaji.parkir.gui.database;

import com.mycompany.tugas.gaji.parkir.gui.model.Kendaraan;
import com.mycompany.tugas.gaji.parkir.gui.model.Pegawai;
import com.mycompany.tugas.gaji.parkir.gui.model.Person;
import com.mycompany.tugas.gaji.parkir.gui.model.QueueKendaraan;
import com.mycompany.tugas.gaji.parkir.gui.model.QueuePegawai;
import com.mycompany.tugas.gaji.parkir.gui.model.Waktu;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;

//DATABASE SQLite (menyatu dengan program) : seluruh data tersimpan di SATU file (gaji_parkir.db) di folder program.
//Tidak perlu menyalakan server apa pun (Laragon / MySQL). Setiap perubahan langsung tersimpan ke file,
//dan saat program dibuka lagi, queue dan riwayat dimuat ulang dari file itu (lihat muatPegawai dan muatKendaraan).
//Semua method mengembalikan true jika berhasil. Jika gagal, alasannya ada di getPesanError()
//dan program tetap berjalan.
public class Database{
    static final File FILE = new File("gaji_parkir.db").getAbsoluteFile();

    //penanda sekali jalan program, supaya data tiap kali program dibuka bisa dibedakan
    static final String SESI = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());

    static final String SQL_PEGAWAI =
        "CREATE TABLE IF NOT EXISTS pegawai ( " +
        "    id INTEGER PRIMARY KEY AUTOINCREMENT, " +
        "    sesi TEXT NOT NULL, " +
        "    nip TEXT NOT NULL, " +
        "    nama TEXT NOT NULL, " +
        "    alamat TEXT NOT NULL, " +
        "    jenis_kelamin TEXT NOT NULL, " +
        "    golongan INTEGER NOT NULL, " +
        "    jam_datang TEXT NOT NULL, " +
        "    jam_pulang TEXT NOT NULL, " +
        "    lama_kerja TEXT NOT NULL, " +
        "    lembur TEXT NOT NULL, " +
        "    gaji_pokok INTEGER NOT NULL, " +
        "    gaji_lembur INTEGER NOT NULL, " +
        "    total_gaji INTEGER NOT NULL, " +
        "    status_kerja TEXT NOT NULL, " +
        "    status_antrian TEXT NOT NULL DEFAULT 'ANTRI', " +
        "    waktu_masuk TEXT NOT NULL DEFAULT (datetime('now', 'localtime')), " +
        "    waktu_dihapus TEXT NULL " +
        ")";
    static final String SQL_KENDARAAN =
        "CREATE TABLE IF NOT EXISTS kendaraan ( " +
        "    id INTEGER PRIMARY KEY AUTOINCREMENT, " +
        "    sesi TEXT NOT NULL, " +
        "    plat TEXT NOT NULL, " +
        "    jenis TEXT NOT NULL, " +
        "    tipe_pemilik INTEGER NOT NULL, " +   //1 umum tanpa identitas, 2 umum dengan identitas, 3 pegawai
        "    nip_pemilik TEXT NULL, " +
        "    nama_pemilik TEXT NULL, " +
        "    alamat_pemilik TEXT NULL, " +
        "    jk_pemilik TEXT NULL, " +
        "    golongan_pemilik INTEGER NULL, " +
        "    jam_masuk TEXT NOT NULL, " +
        "    jam_keluar TEXT NOT NULL, " +
        "    lama_parkir TEXT NOT NULL, " +
        "    tarif INTEGER NOT NULL, " +
        "    satuan TEXT NOT NULL, " +
        "    jumlah_satuan INTEGER NOT NULL, " +
        "    biaya INTEGER NOT NULL, " +
        "    status_antrian TEXT NOT NULL DEFAULT 'ANTRI', " +
        "    waktu_masuk TEXT NOT NULL DEFAULT (datetime('now', 'localtime')), " +
        "    waktu_dihapus TEXT NULL " +
        ")";

    private static String pesanError = "";

    public static String getPesanError(){
        return pesanError;
    }
    //lokasi file database (untuk ditampilkan ke pengguna)
    public static String getLokasiFile(){
        return FILE.getPath();
    }

    //pesan error yang lebih mudah dipahami
    private static String terjemahkan(SQLException e){
        String hasil = e.getMessage();

        if(hasil != null && hasil.contains("No suitable driver")){
            hasil = "Driver SQLite belum ada di proyek. Tambahkan dependency sqlite-jdbc di pom.xml, lalu Clean and Build.";
        }
        return hasil;
    }

    //KONEKSI (file dibuat otomatis jika belum ada)
    private static Connection buka() throws SQLException{
        return DriverManager.getConnection("jdbc:sqlite:" + FILE.getPath());
    }

    //buat tabel jika belum ada (dipanggil sekali saat Menu dibuka)
    public static boolean siapkan(){
        boolean hasil = false;

        try(Connection c = buka(); Statement st = c.createStatement()){
            st.executeUpdate(SQL_PEGAWAI);
            st.executeUpdate(SQL_KENDARAAN);
            hasil = true;
        } catch(SQLException e){
            pesanError = terjemahkan(e);
        }
        return hasil;
    }

    //MUAT ULANG : isi queue dari database saat program dibuka (yang berstatus ANTRI kembali masuk queue
    //dengan urutan semula, yang berstatus DIHAPUS kembali masuk riwayat). Data tidak dicatat ulang ke database.
    public static boolean muatPegawai(QueuePegawai antrian){
        boolean hasil = false;
        String sql = "SELECT id, nip, nama, alamat, jenis_kelamin, golongan, jam_datang, jam_pulang, status_antrian "
            + "FROM pegawai ORDER BY id";
        ArrayList<Pegawai> masihAntri = new ArrayList<>();
        ArrayList<Pegawai> sudahDihapus = new ArrayList<>();

        try(Connection c = buka(); Statement st = c.createStatement(); ResultSet rs = st.executeQuery(sql)){
            while(rs.next()){
                Pegawai p = new Pegawai(rs.getString("nip"), rs.getString("nama"), rs.getString("alamat"),
                    rs.getString("jenis_kelamin").charAt(0), rs.getInt("golongan"),
                    Waktu.dariTeks(rs.getString("jam_datang")), Waktu.dariTeks(rs.getString("jam_pulang")));

                p.setIdDb(rs.getInt("id"));
                if("DIHAPUS".equals(rs.getString("status_antrian"))){
                    sudahDihapus.add(p);
                } else {
                    masihAntri.add(p);
                }
            }
            hasil = true;
        } catch(SQLException e){
            pesanError = terjemahkan(e);
        }

        //queue baru diisi setelah seluruh data berhasil dibaca (supaya tidak setengah terisi jika gagal)
        if(hasil){
            for(Pegawai p : sudahDihapus){
                antrian.muatRiwayat(p);
            }
            for(Pegawai p : masihAntri){
                antrian.enqueue(p);
            }
        }
        return hasil;
    }
    public static boolean muatKendaraan(QueueKendaraan antrian){
        boolean hasil = false;
        String sql = "SELECT id, plat, jenis, tipe_pemilik, nip_pemilik, nama_pemilik, alamat_pemilik, jk_pemilik, "
            + "golongan_pemilik, jam_masuk, jam_keluar FROM kendaraan WHERE status_antrian = 'ANTRI' ORDER BY id";
        ArrayList<Kendaraan> daftar = new ArrayList<>();

        try(Connection c = buka(); Statement st = c.createStatement(); ResultSet rs = st.executeQuery(sql)){
            while(rs.next()){
                Kendaraan K = Kendaraan.buatKendaraan(Kendaraan.bacaKodeJenis(rs.getString("jenis")));
                int tipe = rs.getInt("tipe_pemilik");
                Person pemilik = null;

                if(tipe >= 2){
                    String nama = rs.getString("nama_pemilik");
                    String alamat = rs.getString("alamat_pemilik");
                    char jk = rs.getString("jk_pemilik").charAt(0);

                    if(tipe == 3){
                        pemilik = new Pegawai(rs.getString("nip_pemilik"), nama, alamat, jk, rs.getInt("golongan_pemilik"));
                    } else {
                        pemilik = new Person(nama, alamat, jk);
                    }
                }
                K.setKendaraan(rs.getString("plat"), pemilik);
                K.setJamMasuk(Waktu.dariTeks(rs.getString("jam_masuk")));
                K.setJamKeluar(Waktu.dariTeks(rs.getString("jam_keluar")));
                K.setIdDb(rs.getInt("id"));
                daftar.add(K);
            }
            hasil = true;
        } catch(SQLException e){
            pesanError = terjemahkan(e);
        }

        if(hasil){
            for(Kendaraan K : daftar){
                antrian.enqueue(K);
            }
        }
        return hasil;
    }

    //PEGAWAI
    //catat pegawai yang masuk antrian (enqueue), id baris disimpan ke objek
    public static boolean simpanPegawai(Pegawai p){
        boolean hasil = false;
        String sql = "INSERT INTO pegawai (sesi, nip, nama, alamat, jenis_kelamin, golongan, jam_datang, jam_pulang, "
            + "lama_kerja, lembur, gaji_pokok, gaji_lembur, total_gaji, status_kerja) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?)";

        try(Connection c = buka(); PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)){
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

        try(Connection c = buka(); PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)){
            ps.setString(1, SESI);
            ps.setString(2, K.getPlat());
            ps.setString(3, K.getJenis());
            ps.setInt(4, tipe);
            ps.setNull(5, Types.VARCHAR);
            ps.setNull(6, Types.VARCHAR);
            ps.setNull(7, Types.VARCHAR);
            ps.setNull(8, Types.VARCHAR);
            ps.setNull(9, Types.INTEGER);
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
            try(Connection c = buka();
                PreparedStatement ps = c.prepareStatement("UPDATE " + tabel
                    + " SET status_antrian = 'DIHAPUS', waktu_dihapus = datetime('now', 'localtime') WHERE id = ?")){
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
