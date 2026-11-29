package com.mycompany.tugas.gaji.parkir.gui.model;

//QUEUE KENDARAAN (LINKED LIST)
public class QueueKendaraan{
    //NODE (satu simpul linked list, isinya Mobil/Truk/Motor)
    private static class Node{
        Kendaraan data;
        Node next;

        Node(Kendaraan data){
            this.data = data;
            this.next = null;
        }
    }

    //ATRIBUT
    private Node front;
    private Node rear;
    private int jumlah;

    //CONSTRUCTOR
    public QueueKendaraan(){
        this.front = null;
        this.rear = null;
        this.jumlah = 0;
    }

    //GETTER
    public int getJumlah(){
        return this.jumlah;
    }

    //PROSES QUEUE
    public boolean isEmpty(){
        return this.front == null;
    }
    //enqueue : node baru ditambah di belakang (rear)
    public void enqueue(Kendaraan K){
        Node baru = new Node(K);

        if(this.front == null){
            this.front = baru;
            this.rear = baru;
        } else {
            this.rear.next = baru;
            this.rear = baru;
        }
        this.jumlah++;
    }
    //dequeue 3 kondisi : kosong, 1 node, lebih dari 1 node
    //hasil : kendaraan yang di-dequeue, null jika queue kosong (tidak mencetak apa pun)
    public Kendaraan dequeue(){
        Kendaraan hasil = null;

        if(this.front == null){
            //kondisi 1 : queue kosong (hasil tetap null)
            hasil = null;
        } else if(this.front == this.rear){
            //kondisi 2 : hanya 1 node, front dan rear menjadi null
            hasil = this.front.data;
            this.front = null;
            this.rear = null;
            this.jumlah--;
        } else {
            //kondisi 3 : lebih dari 1 node, front pindah ke node di belakangnya
            Node hapus = this.front;

            hasil = hapus.data;
            this.front = hapus.next;
            hapus.next = null;
            this.jumlah--;
        }
        return hasil;
    }
    //null jika queue kosong
    public Kendaraan peek(){
        Kendaraan hasil = null;

        if(!this.isEmpty()){
            hasil = this.front.data;
        }
        return hasil;
    }

    //PROSES LAPORAN (semuanya memakai return, tidak ada yang disimpan)
    public long hitungTotal(){
        long total = 0;
        Node bantu = this.front;

        while(bantu != null){
            total += bantu.data.hitungBiaya();
            bantu = bantu.next;
        }
        return total;
    }
    public long hitungRataRata(){
        long hasil = 0;

        if(this.jumlah > 0){
            hasil = this.hitungTotal() / this.jumlah;
        }
        return hasil;
    }
    public Kendaraan cariTertinggi(){
        Kendaraan hasil = this.peek();
        Node bantu = this.front;

        while(bantu != null){
            if(bantu.data.hitungBiaya() > hasil.hitungBiaya()){
                hasil = bantu.data;
            }
            bantu = bantu.next;
        }
        return hasil;
    }
    public Kendaraan cariTerendah(){
        Kendaraan hasil = this.peek();
        Node bantu = this.front;

        while(bantu != null){
            if(bantu.data.hitungBiaya() < hasil.hitungBiaya()){
                hasil = bantu.data;
            }
            bantu = bantu.next;
        }
        return hasil;
    }
    public int hitungJumlahJenis(String jenis){
        int hasil = 0;
        Node bantu = this.front;

        while(bantu != null){
            if(bantu.data.getJenis().equals(jenis)){
                hasil++;
            }
            bantu = bantu.next;
        }
        return hasil;
    }
    public long hitungPendapatanJenis(String jenis){
        long hasil = 0;
        Node bantu = this.front;

        while(bantu != null){
            if(bantu.data.getJenis().equals(jenis)){
                hasil += bantu.data.hitungBiaya();
            }
            bantu = bantu.next;
        }
        return hasil;
    }
    public int hitungJumlahStatus(boolean pegawai){
        int hasil = 0;
        Node bantu = this.front;

        while(bantu != null){
            if(bantu.data.adalahPegawai() == pegawai){
                hasil++;
            }
            bantu = bantu.next;
        }
        return hasil;
    }
    public long hitungPendapatanStatus(boolean pegawai){
        long hasil = 0;
        Node bantu = this.front;

        while(bantu != null){
            if(bantu.data.adalahPegawai() == pegawai){
                hasil += bantu.data.hitungBiaya();
            }
            bantu = bantu.next;
        }
        return hasil;
    }

    //PROSES DAFTAR (salin isi linked list ke array agar bisa ditampilkan GUI, dari front sampai rear)
    public Kendaraan[] ambilDaftar(){
        Kendaraan[] hasil = new Kendaraan[this.jumlah];
        Node bantu = this.front;
        int i = 0;

        while(bantu != null){
            hasil[i] = bantu.data;
            i++;
            bantu = bantu.next;
        }
        return hasil;
    }

    //OUTPUT DALAM CLASS (teks laporan, ditampilkan oleh FrameParkir)
    public static String outputBarisRekap(String label, int jumlah, long pendapatan){
        return String.format("%-8s: %d kendaraan, Rp ", label, jumlah) + Waktu.formatRupiah(pendapatan);
    }
    public String outputRekapJenis(){
        String hasil = "";

        for(int i = 0; i < Kendaraan.DAFTAR_JENIS.length; i++){
            String jenis = Kendaraan.DAFTAR_JENIS[i];

            hasil += outputBarisRekap(jenis, this.hitungJumlahJenis(jenis), this.hitungPendapatanJenis(jenis));
            if(i < Kendaraan.DAFTAR_JENIS.length - 1){
                hasil += "\n";
            }
        }
        return hasil;
    }
    public String outputRekapStatus(){
        return outputBarisRekap("Pegawai", this.hitungJumlahStatus(true), this.hitungPendapatanStatus(true)) + "\n"
             + outputBarisRekap("Umum", this.hitungJumlahStatus(false), this.hitungPendapatanStatus(false));
    }
    //urutan : jumlah, total, rata-rata, tertinggi, terendah
    public String[] outputLaporan(){
        String[] hasil = {"0", "Rp 0", "Rp 0", "-", "-"};

        if(!this.isEmpty()){
            Kendaraan tinggi = this.cariTertinggi();
            Kendaraan rendah = this.cariTerendah();

            hasil[0] = "" + this.jumlah;
            hasil[1] = "Rp " + Waktu.formatRupiah(this.hitungTotal());
            hasil[2] = "Rp " + Waktu.formatRupiah(this.hitungRataRata());
            hasil[3] = "Rp " + Waktu.formatRupiah(tinggi.hitungBiaya()) + " (" + tinggi.getPlat() + ")";
            hasil[4] = "Rp " + Waktu.formatRupiah(rendah.hitungBiaya()) + " (" + rendah.getPlat() + ")";
        }
        return hasil;
    }
}

//==================== GUI ====================
