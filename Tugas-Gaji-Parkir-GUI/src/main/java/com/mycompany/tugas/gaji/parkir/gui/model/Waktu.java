package com.mycompany.tugas.gaji.parkir.gui.model;

import java.util.Locale;

public class Waktu{
    public static final Locale ID = Locale.forLanguageTag("id-ID"); //pemisah ribuan titik (1.300.000)
    public static final int NORMAL = 8 * 3600; //jam kerja normal
    public static final int JAM = 3600;
    public static final int HARI = 24 * 3600;

    //ATRIBUT
    private int jam;
    private int menit;
    private int detik;

    //CONSTRUCTOR
    public Waktu(){
    }
    public Waktu(int jam, int menit, int detik){
        this.jam = jam;
        this.menit = menit;
        this.detik = detik;
    }

    //SETTER
    public void setWaktu(int jam, int menit, int detik){
        this.jam = jam;
        this.menit = menit;
        this.detik = detik;
    }
    public void setJam(int jam){
        this.jam = jam;
    }
    public void setMenit(int menit){
        this.menit = menit;
    }
    public void setDetik(int detik){
        this.detik = detik;
    }
    public void setTotalDetik(int total){
        if(total < 0){
            total = 0;
        }

        this.jam = total / 3600;
        this.menit = (total % 3600) / 60;
        this.detik = total % 60;
    }

    //GETTER
    public int getJam(){
        return this.jam;
    }
    public int getMenit(){
        return this.menit;
    }
    public int getDetik(){
        return this.detik;
    }

    //PROSES (semuanya memakai return)
    public int totalDetik(){
        return (this.jam * 3600) + (this.menit * 60) + this.detik;
    }
    //selisih dari waktu ini sampai akhir, jika akhir lebih awal dianggap hari berikutnya
    public Waktu hitungSelisih(Waktu akhir){
        int selisih = akhir.totalDetik() - this.totalDetik();
        Waktu hasil = new Waktu();

        if(selisih < 0){
            selisih += HARI;
        }
        hasil.setTotalDetik(selisih);
        return hasil;
    }
    //lembur = waktu yang melebihi 8 jam
    public Waktu hitungLembur(){
        Waktu hasil = new Waktu();

        if(this.totalDetik() >= NORMAL){
            hasil.setTotalDetik(this.totalDetik() - NORMAL);
        }
        return hasil;
    }
    public static String formatRupiah(long angka){
        return String.format(ID, "%,d", angka);
    }
    //kebalikan outputDalam : teks hh:mm:ss (dari database) -> Waktu, teks tidak valid jadi 00:00:00
    public static Waktu dariTeks(String teks){
        Waktu hasil = new Waktu();

        if(teks != null){
            String[] bagian = teks.trim().split(":");

            if(bagian.length == 3){
                try{
                    hasil = new Waktu(Integer.parseInt(bagian[0]), Integer.parseInt(bagian[1]), Integer.parseInt(bagian[2]));
                } catch(NumberFormatException e){
                    hasil = new Waktu();
                }
            }
        }
        return hasil;
    }

    //OUTPUT (hasil berupa teks hh:mm:ss)
    public String outputDalam(){
        return String.format("%02d:%02d:%02d", this.jam, this.menit, this.detik);
    }
}
