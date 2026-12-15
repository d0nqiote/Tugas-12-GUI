package com.mycompany.tugas.gaji.parkir.gui.model;

//QUEUE PEGAWAI (LINKED LIST)
public class QueuePegawai{
    //NODE (satu simpul linked list)
    private static class Node{
        Pegawai data;
        Node next;

        Node(Pegawai data){
            this.data = data;
            this.next = null;
        }
    }

    //ATRIBUT
    private Node front;        //node paling depan (keluar duluan)
    private Node rear;         //node paling belakang (masuk terakhir)
    private Node riwayat;      //linked list kedua : pegawai yang sudah di-dequeue (terbaru di depan)
    private int jumlah;
    private int jumlahRiwayat;

    //CONSTRUCTOR
    public QueuePegawai(){
        this.front = null;
        this.rear = null;
        this.riwayat = null;
        this.jumlah = 0;
        this.jumlahRiwayat = 0;
    }

    //GETTER
    public int getJumlah(){
        return this.jumlah;
    }
    public int getJumlahRiwayat(){
        return this.jumlahRiwayat;
    }

    //PROSES QUEUE
    public boolean isEmpty(){
        return this.front == null;
    }
    public boolean isRiwayatEmpty(){
        return this.riwayat == null;
    }
    //enqueue : node baru ditambah di belakang (rear)
    public void enqueue(Pegawai p){
        Node baru = new Node(p);

        if(this.front == null){
            this.front = baru;
            this.rear = baru;
        } else {
            this.rear.next = baru;
            this.rear = baru;
        }
        this.jumlah++;
    }
    //simpan pegawai yang di-dequeue ke riwayat (node baru, agar tidak ikut tersambung ke queue)
    private void simpanRiwayat(Pegawai p){
        Node baru = new Node(p);

        baru.next = this.riwayat;
        this.riwayat = baru;
        this.jumlahRiwayat++;
    }
    //dipakai saat data dimuat dari database : pegawai yang dulu sudah di-dequeue langsung masuk riwayat
    //(panggil dari yang terlama ke terbaru, supaya yang terbaru berada di depan riwayat)
    public void muatRiwayat(Pegawai p){
        this.simpanRiwayat(p);
    }
    //dequeue 3 kondisi : kosong, 1 node, lebih dari 1 node
    //hasil : pegawai yang di-dequeue, null jika queue kosong (tidak mencetak apa pun)
    public Pegawai dequeue(){
        Pegawai hasil = null;

        if(this.front == null){
            //kondisi 1 : queue kosong, tidak ada yang dihapus (hasil tetap null)
            hasil = null;
        } else if(this.front == this.rear){
            //kondisi 2 : hanya 1 node, setelah dequeue front dan rear menjadi null
            hasil = this.front.data;
            this.simpanRiwayat(hasil);
            this.front = null;
            this.rear = null;
            this.jumlah--;
        } else {
            //kondisi 3 : lebih dari 1 node, front pindah ke node di belakangnya
            Node hapus = this.front;

            hasil = hapus.data;
            this.simpanRiwayat(hasil);
            this.front = hapus.next;
            hapus.next = null;
            this.jumlah--;
        }
        return hasil;
    }
    //null jika queue kosong
    public Pegawai peek(){
        Pegawai hasil = null;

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
            total += bantu.data.hitungTotalGaji();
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
    public Pegawai cariTertinggi(){
        Pegawai hasil = this.peek();
        Node bantu = this.front;

        while(bantu != null){
            if(bantu.data.hitungTotalGaji() > hasil.hitungTotalGaji()){
                hasil = bantu.data;
            }
            bantu = bantu.next;
        }
        return hasil;
    }
    public Pegawai cariTerendah(){
        Pegawai hasil = this.peek();
        Node bantu = this.front;

        while(bantu != null){
            if(bantu.data.hitungTotalGaji() < hasil.hitungTotalGaji()){
                hasil = bantu.data;
            }
            bantu = bantu.next;
        }
        return hasil;
    }

    //PROSES PENCARIAN (linear search)
    //cari pegawai berdasarkan NIP, null jika tidak ditemukan
    public Pegawai cariNIP(String NIP){
        Pegawai hasil = null;
        Node temp = this.front;
        boolean ketemu = false;

        while(temp != null && !ketemu){
            if(temp.data.getNIP().equals(NIP)){
                ketemu = true;
            } else {
                temp = temp.next;
            }
        }

        if(ketemu){
            hasil = temp.data;
        }
        return hasil;
    }

    //PROSES DAFTAR (salin isi linked list ke array agar bisa ditampilkan GUI)
    private static Pegawai[] salinKeArray(Node awal, int banyak){
        Pegawai[] hasil = new Pegawai[banyak];
        Node bantu = awal;
        int i = 0;

        while(bantu != null){
            hasil[i] = bantu.data;
            i++;
            bantu = bantu.next;
        }
        return hasil;
    }
    //dari front sampai rear
    public Pegawai[] ambilDaftar(){
        return salinKeArray(this.front, this.jumlah);
    }
    //riwayat dari yang terbaru sampai terlama
    public Pegawai[] ambilRiwayat(){
        return salinKeArray(this.riwayat, this.jumlahRiwayat);
    }

    //OUTPUT DALAM CLASS (teks laporan, ditampilkan oleh FrameGaji)
    //urutan : jumlah, total, rata-rata, tertinggi, terendah
    public String[] outputLaporan(){
        String[] hasil = {"0", "Rp 0", "Rp 0", "-", "-"};

        if(!this.isEmpty()){
            Pegawai tinggi = this.cariTertinggi();
            Pegawai rendah = this.cariTerendah();

            hasil[0] = "" + this.jumlah;
            hasil[1] = "Rp " + Waktu.formatRupiah(this.hitungTotal());
            hasil[2] = "Rp " + Waktu.formatRupiah(this.hitungRataRata());
            hasil[3] = "Rp " + Waktu.formatRupiah(tinggi.hitungTotalGaji()) + " (" + tinggi.getNama() + ")";
            hasil[4] = "Rp " + Waktu.formatRupiah(rendah.hitungTotalGaji()) + " (" + rendah.getNama() + ")";
        }
        return hasil;
    }
}
