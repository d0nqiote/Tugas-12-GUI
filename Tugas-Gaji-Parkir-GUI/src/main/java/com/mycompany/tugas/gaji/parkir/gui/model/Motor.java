package com.mycompany.tugas.gaji.parkir.gui.model;

public class Motor extends Kendaraan{
    //CONSTRUCTOR
    public Motor(){
        super();
    }
    public Motor(String plat, Person pemilik, Waktu masuk, Waktu keluar){
        super(plat, pemilik, masuk, keluar);
    }

    //POLIMORFISME
    @Override
    public String getJenis(){
        return "Motor";
    }
    @Override
    public long tarifPerJam(){
        return 2000;
    }
    @Override
    public long tarifHarianPegawai(){
        return 3000;
    }
}
