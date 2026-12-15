package com.mycompany.tugas.gaji.parkir.gui.model;

public class Pegawai extends Person{
    public static final String[] KOLOM = {"No", "NIP", "Nama", "Alamat", "JK", "Gol", "Datang", "Pulang",
        "Lama", "Lembur", "Gaji Pokok", "Gaji Lembur", "Total Gaji", "Status"};
    public static final int[] LEBAR = {40, 90, 130, 130, 35, 40, 75, 75, 75, 75, 95, 100, 100, 100};
    public static final int KOLOM_STATUS = 13;

    //ATRIBUT
    private String NIP;
    private int gol;
    private Waktu jamDatang = new Waktu();
    private Waktu jamPulang = new Waktu();
    private int idDb;   //id baris di tabel pegawai (0 = belum tersimpan di database)

    //CONSTRUCTOR (super(...) memanggil constructor Person)
    public Pegawai(){
        super();
    }
    public Pegawai(String NIP, String nama, String alamat, char jenisKelamin, int gol){
        super(nama, alamat, jenisKelamin);
        this.NIP = NIP;
        this.gol = gol;
    }
    public Pegawai(String NIP, String nama, String alamat, char jenisKelamin, int gol, Waktu datang, Waktu pulang){
        super(nama, alamat, jenisKelamin);
        this.NIP = NIP;
        this.gol = gol;
        this.jamDatang = datang;
        this.jamPulang = pulang;
    }

    //SETTER
    public void setPegawai(String NIP, String nama, String alamat, char jenisKelamin, int gol){
        super.setPerson(nama, alamat, jenisKelamin);
        this.NIP = NIP;
        this.gol = gol;
    }
    public void setNIP(String NIP){
        this.NIP = NIP;
    }
    public void setGol(int gol){
        this.gol = gol;
    }
    public void setJamDatang(Waktu waktu){
        this.jamDatang = waktu;
    }
    public void setJamPulang(Waktu waktu){
        this.jamPulang = waktu;
    }

    //GETTER
    public String getNIP(){
        return this.NIP;
    }
    public int getGol(){
        return this.gol;
    }
    public Waktu getJamDatang(){
        return this.jamDatang;
    }
    public Waktu getJamPulang(){
        return this.jamPulang;
    }

    public int getIdDb(){
        return this.idDb;
    }
    public void setIdDb(int idDb){
        this.idDb = idDb;
    }

    //VALIDASI INPUT : NIP tidak boleh kosong, harus satu kata, dan hanya angka
    public static String cekNIP(String NIP){
        String pesan = "";

        if(NIP.isEmpty()){
            pesan = "NIP tidak boleh kosong!";
        } else if(NIP.contains(" ")){
            pesan = "NIP harus satu kata (tanpa spasi)!";
        } else if(!NIP.matches("\\d+")){
            pesan = "NIP hanya boleh berisi angka!";
        }
        return pesan;
    }

    //PROSES (semuanya memakai return, tidak ada yang disimpan)
    @Override
    public boolean adalahPegawai(){
        return true;
    }
    public Waktu hitungLamaKerja(){
        return this.jamDatang.hitungSelisih(this.jamPulang);
    }
    public Waktu hitungLembur(){
        return this.hitungLamaKerja().hitungLembur();
    }
    public long hitungGajiPokok(){
        long gaji = 0;

        if(this.gol == 1){
            gaji = 150000;
        } else if(this.gol == 2){
            gaji = 200000;
        } else if(this.gol == 3){
            gaji = 400000;
        } else if(this.gol == 4){
            gaji = 500000;
        }
        return gaji;
    }
    public long hitungTarifLembur(){
        long tarif = 0;

        if(this.gol == 1){
            tarif = 50000;
        } else if(this.gol == 2){
            tarif = 75000;
        } else if(this.gol == 3){
            tarif = 150000;
        } else if(this.gol == 4){
            tarif = 200000;
        }
        return tarif;
    }
    public long hitungGajiLembur(){
        return (this.hitungLembur().totalDetik() / Waktu.JAM) * this.hitungTarifLembur();
    }
    public long hitungTotalGaji(){
        return this.hitungGajiPokok() + this.hitungGajiLembur();
    }
    public String hitungStatus(){
        String hasil = "OK";

        if(this.hitungLamaKerja().totalDetik() < Waktu.NORMAL){
            hasil = "PERINGATAN";
        }
        return hasil;
    }

    //OUTPUT
    @Override
    public String outputDalam(){
        return "NIP           : " + this.NIP + "\n"
             + super.outputDalam() + "\n"
             + "Golongan      : " + this.gol;
    }
    //OUTPUT DALAM CLASS (satu baris tabel gaji)
    public Object[] outputDalam(int no){
        return new Object[]{
            no,
            this.NIP,
            this.nama,
            this.alamat,
            this.jenisKelamin,
            this.gol,
            this.jamDatang.outputDalam(),
            this.jamPulang.outputDalam(),
            this.hitungLamaKerja().outputDalam(),
            this.hitungLembur().outputDalam(),
            Waktu.formatRupiah(this.hitungGajiPokok()),
            Waktu.formatRupiah(this.hitungGajiLembur()),
            Waktu.formatRupiah(this.hitungTotalGaji()),
            this.hitungStatus()};
    }
    //detail lengkap satu pegawai dalam bentuk pasangan {label, nilai} (dipakai popup hasil pencarian NIP)
    public String[][] outputBaris(){
        String jk = "Perempuan";

        if(this.jenisKelamin == 'L'){
            jk = "Laki-laki";
        }
        return new String[][]{
            {"NIP", this.NIP},
            {"Nama", this.nama},
            {"Alamat", this.alamat},
            {"Jenis kelamin", jk},
            {"Golongan", "" + this.gol},
            {"Jam datang", this.jamDatang.outputDalam()},
            {"Jam pulang", this.jamPulang.outputDalam()},
            {"Lama kerja", this.hitungLamaKerja().outputDalam()},
            {"Lembur", this.hitungLembur().outputDalam()},
            {"Gaji pokok", "Rp " + Waktu.formatRupiah(this.hitungGajiPokok())},
            {"Gaji lembur", "Rp " + Waktu.formatRupiah(this.hitungGajiLembur())},
            {"Total gaji", "Rp " + Waktu.formatRupiah(this.hitungTotalGaji())},
            {"Status", this.hitungStatus()}};
    }
    //detail lengkap satu pegawai berupa teks
    public String outputDetail(){
        return this.outputDalam() + "\n"
             + "Jam datang    : " + this.jamDatang.outputDalam() + "\n"
             + "Jam pulang    : " + this.jamPulang.outputDalam() + "\n"
             + "Lama kerja    : " + this.hitungLamaKerja().outputDalam() + "\n"
             + "Lembur        : " + this.hitungLembur().outputDalam() + "\n"
             + "Gaji pokok    : Rp " + Waktu.formatRupiah(this.hitungGajiPokok()) + "\n"
             + "Gaji lembur   : Rp " + Waktu.formatRupiah(this.hitungGajiLembur()) + "\n"
             + "Total gaji    : Rp " + Waktu.formatRupiah(this.hitungTotalGaji()) + "\n"
             + "Status        : " + this.hitungStatus();
    }
}
