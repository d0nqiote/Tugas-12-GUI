package com.mycompany.tugas.gaji.parkir.gui.model;

//INDUK : Kendaraan (abstract, tidak bisa dibuat objeknya langsung)
public abstract class Kendaraan{
    public static final String[] DAFTAR_JENIS = {"Mobil", "Truk", "Motor"};
    public static final String[] KOLOM = {"No", "Plat", "Jenis", "Pemilik", "Status", "Masuk", "Keluar",
        "Lama", "Tarif", "Dihitung", "Biaya"};
    public static final int[] LEBAR = {40, 110, 70, 160, 80, 80, 80, 80, 130, 90, 100};

    private String plat;
    private Person pemilik;  //null = umum tanpa identitas
    private Waktu jamMasuk = new Waktu();
    private Waktu jamKeluar = new Waktu();
    private int idDb;   //id baris di tabel kendaraan (0 = belum tersimpan di database)

    //CONSTRUCTOR
    public Kendaraan(){
    }
    public Kendaraan(String plat, Person pemilik, Waktu masuk, Waktu keluar){
        this.plat = plat;
        this.pemilik = pemilik;
        this.jamMasuk = masuk;
        this.jamKeluar = keluar;
    }

    //SETTER
    public void setKendaraan(String plat, Person pemilik){
        this.plat = plat;
        this.pemilik = pemilik;
    }
    public void setPlat(String plat){
        this.plat = plat;
    }
    public void setPemilik(Person pemilik){
        this.pemilik = pemilik;
    }
    public void setJamMasuk(Waktu waktu){
        this.jamMasuk = waktu;
    }
    public void setJamKeluar(Waktu waktu){
        this.jamKeluar = waktu;
    }

    //GETTER
    public String getPlat(){
        return this.plat;
    }
    public Person getPemilik(){
        return this.pemilik;
    }
    public Waktu getJamMasuk(){
        return this.jamMasuk;
    }
    public Waktu getJamKeluar(){
        return this.jamKeluar;
    }

    //POLIMORFISME (diisi oleh Mobil, Truk, Motor)
    public abstract String getJenis();
    public abstract long tarifPerJam();   //tarif umum per jam
    //tarif pegawai per hari, 0 = tidak ada tarif pegawai (ikut tarif umum)
    public long tarifHarianPegawai(){
        return 0;
    }

    public int getIdDb(){
        return this.idDb;
    }
    public void setIdDb(int idDb){
        this.idDb = idDb;
    }

    //VALIDASI INPUT : plat tidak boleh kosong dan harus berformat plat Indonesia
    public static String cekPlat(String plat){
        String pesan = "";

        if(plat.isEmpty()){
            pesan = "Plat nomor tidak boleh kosong!";
        } else if(!plat.matches("[A-Z]{1,2} ?\\d{1,4} ?[A-Z]{0,3}")){
            pesan = "Format plat tidak valid (contoh: D 1234 ABC)!";
        }
        return pesan;
    }
    //teks jenis -> kode : 1 = Mobil, 2 = Truk, 3 = Motor, 0 = tidak dikenal (huruf besar/kecil sama saja)
    public static int bacaKodeJenis(String teks){
        int hasil = 0;

        for(int i = 0; i < DAFTAR_JENIS.length; i++){
            if(DAFTAR_JENIS[i].equalsIgnoreCase(teks)){
                hasil = i + 1;
            }
        }
        return hasil;
    }
    //membuat objek sesuai jenis : 1 = Mobil, 2 = Truk, 3 = Motor (objek ditampung sebagai Kendaraan)
    public static Kendaraan buatKendaraan(int jenis){
        Kendaraan hasil;

        if(jenis == 1){
            hasil = new Mobil();
        } else if(jenis == 2){
            hasil = new Truk();
        } else {
            hasil = new Motor();
        }
        return hasil;
    }

    //PROSES (semuanya memakai return, tidak ada yang disimpan)
    public boolean adalahPegawai(){
        return this.pemilik != null && this.pemilik.adalahPegawai();
    }
    //tarif harian hanya jika pemiliknya pegawai DAN jenisnya punya tarif pegawai
    public boolean pakaiTarifHarian(){
        return this.adalahPegawai() && this.tarifHarianPegawai() > 0;
    }
    public Waktu hitungLamaParkir(){
        return this.jamMasuk.hitungSelisih(this.jamKeluar);
    }
    //jumlah satuan yang ditagih (jam atau hari), dibulatkan ke atas
    public int hitungSatuan(){
        int detik = this.hitungLamaParkir().totalDetik();
        int pembagi = Waktu.JAM;

        if(this.pakaiTarifHarian()){
            pembagi = Waktu.HARI;
        }
        return (detik + pembagi - 1) / pembagi;
    }
    public String hitungSatuanTeks(){
        String hasil = "jam";

        if(this.pakaiTarifHarian()){
            hasil = "hari";
        }
        return hasil;
    }
    public long hitungTarif(){
        long tarif = this.tarifPerJam();

        if(this.pakaiTarifHarian()){
            tarif = this.tarifHarianPegawai();
        }
        return tarif;
    }
    public long hitungBiaya(){
        return (long) this.hitungSatuan() * this.hitungTarif();
    }
    public String hitungStatus(){
        String hasil = "Umum";

        if(this.adalahPegawai()){
            hasil = "Pegawai";
        }
        return hasil;
    }
    public String teksTarif(){
        return "Rp " + Waktu.formatRupiah(this.hitungTarif()) + "/" + this.hitungSatuanTeks();
    }
    public String teksSatuan(){
        return this.hitungSatuan() + " " + this.hitungSatuanTeks();
    }

    //OUTPUT DALAM CLASS (satu baris tabel parkir)
    public Object[] outputDalam(int no){
        String namaPemilik = "-";

        if(this.pemilik != null){
            namaPemilik = this.pemilik.getNama();
        }
        return new Object[]{
            no,
            this.plat,
            this.getJenis(),
            namaPemilik,
            this.hitungStatus(),
            this.jamMasuk.outputDalam(),
            this.jamKeluar.outputDalam(),
            this.hitungLamaParkir().outputDalam(),
            this.teksTarif(),
            this.teksSatuan(),
            Waktu.formatRupiah(this.hitungBiaya())};
    }
    //detail satu kendaraan dalam bentuk pasangan {label, nilai} (dipakai popup Peek)
    public String[][] outputBaris(){
        String namaPemilik = "-";

        if(this.pemilik != null){
            namaPemilik = this.pemilik.getNama();
        }
        return new String[][]{
            {"Plat", this.plat},
            {"Jenis", this.getJenis()},
            {"Status", this.hitungStatus()},
            {"Pemilik", namaPemilik},
            {"Masuk", this.jamMasuk.outputDalam()},
            {"Keluar", this.jamKeluar.outputDalam()},
            {"Lama parkir", this.hitungLamaParkir().outputDalam()},
            {"Tarif", this.teksTarif() + " x " + this.teksSatuan()},
            {"Biaya", "Rp " + Waktu.formatRupiah(this.hitungBiaya())}};
    }
    //detail singkat berupa teks
    public String outputDetail(){
        return "Plat   : " + this.plat + "\n"
             + "Jenis  : " + this.getJenis() + "\n"
             + "Status : " + this.hitungStatus() + "\n"
             + "Lama   : " + this.hitungLamaParkir().outputDalam() + "\n"
             + "Tarif  : " + this.teksTarif() + " x " + this.teksSatuan() + "\n"
             + "Biaya  : Rp " + Waktu.formatRupiah(this.hitungBiaya());
    }
}
