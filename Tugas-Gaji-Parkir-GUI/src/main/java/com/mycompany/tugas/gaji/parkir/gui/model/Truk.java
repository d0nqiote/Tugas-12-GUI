package com.mycompany.tugas.gaji.parkir.gui.model;

public class Truk extends Kendaraan{
    //CONSTRUCTOR
    public Truk(){
        super();
    }
    public Truk(String plat, Person pemilik, Waktu masuk, Waktu keluar){
        super(plat, pemilik, masuk, keluar);
    }

    //POLIMORFISME (tidak ada tarif pegawai, jadi tarifHarianPegawai() tidak di-override)
    @Override
    public String getJenis(){
        return "Truk";
    }
    @Override
    public long tarifPerJam(){
        return 5000;
    }
}
