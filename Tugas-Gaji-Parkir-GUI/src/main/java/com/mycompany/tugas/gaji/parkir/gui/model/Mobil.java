package com.mycompany.tugas.gaji.parkir.gui.model;

public class Mobil extends Kendaraan{
    //CONSTRUCTOR (super(...) memanggil constructor Kendaraan)
    public Mobil(){
        super();
    }
    public Mobil(String plat, Person pemilik, Waktu masuk, Waktu keluar){
        super(plat, pemilik, masuk, keluar);
    }

    //POLIMORFISME
    @Override
    public String getJenis(){
        return "Mobil";
    }
    @Override
    public long tarifPerJam(){
        return 3000;
    }
    @Override
    public long tarifHarianPegawai(){
        return 6000;
    }
}
