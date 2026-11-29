package com.mycompany.tugas.gaji.parkir.gui.model;

public class Person{
    //ATRIBUT (protected agar bisa diakses subclass)
    protected String nama;
    protected String alamat;
    protected char jenisKelamin; //'P' = perempuan, 'L' = laki-laki

    //CONSTRUCTOR
    public Person(){
    }
    public Person(String nama, String alamat, char jenisKelamin){
        this.nama = nama;
        this.alamat = alamat;
        this.jenisKelamin = jenisKelamin;
    }

    //SETTER
    public void setPerson(String nama, String alamat, char jenisKelamin){
        this.nama = nama;
        this.alamat = alamat;
        this.jenisKelamin = jenisKelamin;
    }
    public void setNama(String nama){
        this.nama = nama;
    }
    public void setAlamat(String alamat){
        this.alamat = alamat;
    }
    public void setJenisKelamin(char jenisKelamin){
        this.jenisKelamin = jenisKelamin;
    }

    //GETTER
    public String getNama(){
        return this.nama;
    }
    public String getAlamat(){
        return this.alamat;
    }
    public char getJenisKelamin(){
        return this.jenisKelamin;
    }

    //VALIDASI INPUT (hasil : pesan kesalahan, teks kosong jika valid)
    //nama tidak boleh kosong dan tidak boleh ada angka
    public static String cekNama(String nama){
        String pesan = "";

        if(nama.isEmpty()){
            pesan = "Nama tidak boleh kosong!";
        } else if(nama.matches(".*\\d.*")){
            pesan = "Nama tidak boleh mengandung angka!";
        }
        return pesan;
    }
    public static String cekAlamat(String alamat){
        String pesan = "";

        if(alamat.isEmpty()){
            pesan = "Alamat tidak boleh kosong!";
        }
        return pesan;
    }

    //PROSES (di-override oleh Pegawai)
    public boolean adalahPegawai(){
        return false;
    }

    //OUTPUT (hasil berupa teks, ditampilkan oleh GUI)
    public String outputDalam(){
        return "Nama          : " + this.nama + "\n"
             + "Alamat        : " + this.alamat + "\n"
             + "Jenis kelamin : " + this.jenisKelamin;
    }
}
