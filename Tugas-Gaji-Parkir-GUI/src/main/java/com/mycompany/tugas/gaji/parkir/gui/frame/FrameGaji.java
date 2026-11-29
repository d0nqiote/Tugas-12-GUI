package com.mycompany.tugas.gaji.parkir.gui.frame;

import com.mycompany.tugas.gaji.parkir.gui.database.Database;
import com.mycompany.tugas.gaji.parkir.gui.model.*;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

//JFRAME PENGGAJIAN : tabel antrian + laporan + tombol operasi queue (semua komponen dibuat di dalam JFrame ini)
public class FrameGaji extends JFrame {
    //WARNA DAN FONT (sama dengan Menu dan form)
    private static final Color BIRU = new Color(31, 78, 121);
    private static final Color HIJAU = new Color(0, 102, 0);
    private static final Color MERAH = new Color(153, 0, 0);
    private static final Color ORANYE = new Color(230, 108, 0);
    private static final Color ABU = new Color(96, 125, 139);
    private static final Color LATAR = new Color(245, 247, 250);
    private static final Color BARIS_FRONT = new Color(220, 242, 222);
    private static final Color BARIS_REAR = new Color(221, 235, 250);
    private static final Font BIASA = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font TEBAL = new Font("Segoe UI", Font.BOLD, 13);

    private static final String[] JUDUL_KARTU = {"Jumlah pegawai", "Total gaji", "Rata-rata gaji", "Gaji tertinggi", "Gaji terendah"};

    //ATRIBUT
    private final QueuePegawai antrian;
    private final DefaultTableModel model = new DefaultTableModel(Pegawai.KOLOM, 0){
        @Override
        public boolean isCellEditable(int baris, int kolom){
            return false;
        }
    };
    private final JTable tabel;
    private final JLabel[] nilaiKartu = new JLabel[5];

    //CONSTRUCTOR
    public FrameGaji(Menu induk, QueuePegawai antrian) {
        super("Penggajian Pegawai");
        this.antrian = antrian;
        this.tabel = this.buatTabel(model, Pegawai.LEBAR, Pegawai.KOLOM_STATUS);

        setLayout(new BorderLayout());
        add(this.buatHeader("Penggajian Pegawai", "Queue (FIFO) : masuk di belakang, keluar dari depan"), BorderLayout.NORTH);
        add(new JScrollPane(tabel), BorderLayout.CENTER);
        add(this.buatBawah(), BorderLayout.SOUTH);
        //Menu disembunyikan selama jendela ini terbuka, tampil lagi saat ditutup
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        induk.setVisible(false);
        addWindowListener(new WindowAdapter(){
            @Override
            public void windowClosed(WindowEvent e){
                induk.setVisible(true);
                induk.toFront();
            }
        });
        setSize(1260, 640);
        setLocationRelativeTo(null);
        this.outputDalam();
    }

    //MEMBANGUN KOMPONEN

    private JButton buatTombol(String teks, Color warna, int lebar){
        JButton b = new JButton(teks);

        b.setBackground(warna);
        b.setForeground(Color.WHITE);
        b.setFont(TEBAL);
        b.setOpaque(true);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setPreferredSize(new Dimension(lebar, 36));
        return b;
    }
    private JPanel buatHeader(String judul, String sub){
        JPanel p = new JPanel(new GridLayout(2, 1));
        JLabel lblJudul = new JLabel(judul);
        JLabel lblSub = new JLabel(sub);

        lblJudul.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblJudul.setForeground(Color.WHITE);
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblSub.setForeground(new Color(229, 229, 229));
        p.setBackground(BIRU);
        p.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));
        p.add(lblJudul);
        p.add(lblSub);
        return p;
    }
    //tabel : baris pertama hijau (FRONT), baris terakhir biru (REAR), teks PERINGATAN merah
    private JTable buatTabel(DefaultTableModel model, int[] lebar, int kolomStatus){
        JTable t = new JTable(model);

        t.setFont(BIASA);
        t.setRowHeight(26);
        t.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        t.getTableHeader().setFont(TEBAL);
        t.getTableHeader().setBackground(BIRU);
        t.getTableHeader().setForeground(Color.WHITE);
        t.getTableHeader().setReorderingAllowed(false);
        t.setDefaultRenderer(Object.class, new DefaultTableCellRenderer(){
            @Override
            public Component getTableCellRendererComponent(JTable tabel, Object nilai, boolean dipilih,
                                                           boolean fokus, int baris, int kolom){
                Component c = super.getTableCellRendererComponent(tabel, nilai, dipilih, fokus, baris, kolom);

                if(!dipilih){
                    c.setForeground(Color.BLACK);
                    c.setBackground(Color.WHITE);
                    if(baris == 0){
                        c.setBackground(BARIS_FRONT);
                    } else if(baris == tabel.getRowCount() - 1){
                        c.setBackground(BARIS_REAR);
                    }
                    if(kolom == kolomStatus && "PERINGATAN".equals(nilai)){
                        c.setForeground(MERAH);
                    }
                }
                return c;
            }
        });
        for(int i = 0; i < lebar.length; i++){
            t.getColumnModel().getColumn(i).setPreferredWidth(lebar[i]);
        }
        return t;
    }

    private JPanel buatLegenda(){
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        JLabel front = new JLabel("  FRONT (keluar duluan)  ");
        JLabel rear = new JLabel("  REAR (masuk terakhir)  ");

        front.setOpaque(true);
        front.setBackground(BARIS_FRONT);
        front.setFont(BIASA);
        rear.setOpaque(true);
        rear.setBackground(BARIS_REAR);
        rear.setFont(BIASA);
        p.setBackground(LATAR);
        p.add(front);
        p.add(rear);
        return p;
    }
    //kartu laporan : judul kecil + nilai (JLabel nilai disimpan agar bisa diisi ulang)
    private JPanel buatKartu(String judul, JLabel nilai){
        JPanel p = new JPanel(new GridLayout(2, 1));
        JLabel lblJudul = new JLabel(judul);

        lblJudul.setFont(BIASA);
        lblJudul.setForeground(new Color(69, 90, 100));
        nilai.setFont(new Font("Segoe UI", Font.BOLD, 15));
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(207, 216, 220)),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        p.add(lblJudul);
        p.add(nilai);
        return p;
    }
    private JPanel buatPanelKartu(JLabel[] nilai, String[] judul){
        JPanel p = new JPanel(new GridLayout(1, 5, 10, 0));

        for(int i = 0; i < nilai.length; i++){
            nilai[i] = new JLabel("-");
            p.add(this.buatKartu(judul[i], nilai[i]));
        }
        p.setBackground(LATAR);
        p.setBorder(BorderFactory.createEmptyBorder(4, 12, 4, 12));
        return p;
    }

    private JPanel buatBawah(){
        JPanel bawah = new JPanel();
        JPanel panelTombol = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        JButton btnTambah = this.buatTombol("Tambah (Enqueue)", HIJAU, 190);
        JButton btnPeek = this.buatTombol("Lihat Depan (Peek)", BIRU, 190);
        JButton btnHapus = this.buatTombol("Hapus Depan (Dequeue)", MERAH, 190);
        JButton btnRiwayat = this.buatTombol("Riwayat Dihapus", ORANYE, 190);
        JButton btnCari = this.buatTombol("Cari NIP", BIRU, 190);
        JButton btnKembali = this.buatTombol("Kembali", ABU, 190);

        btnTambah.addActionListener(e -> this.tambahPegawai());
        btnPeek.addActionListener(e -> this.peekPegawai());
        btnHapus.addActionListener(e -> this.dequeuePegawai());
        btnRiwayat.addActionListener(e -> this.lihatRiwayat());
        btnCari.addActionListener(e -> this.cariPegawai());
        btnKembali.addActionListener(e -> this.dispose());

        panelTombol.setBackground(LATAR);
        panelTombol.add(btnTambah);
        panelTombol.add(btnPeek);
        panelTombol.add(btnHapus);
        panelTombol.add(btnRiwayat);
        panelTombol.add(btnCari);
        panelTombol.add(btnKembali);

        bawah.setLayout(new BoxLayout(bawah, BoxLayout.Y_AXIS));
        bawah.setBackground(LATAR);
        bawah.add(this.buatLegenda());
        bawah.add(this.buatPanelKartu(nilaiKartu, JUDUL_KARTU));
        bawah.add(panelTombol);
        return bawah;
    }

    //OUTPUT DALAM CLASS : isi ulang tabel dan kartu laporan dari queue
    private void outputDalam(){
        Pegawai[] daftar = this.antrian.ambilDaftar();
        String[] laporan = this.antrian.outputLaporan();

        this.model.setRowCount(0);
        for(int i = 0; i < daftar.length; i++){
            this.model.addRow(daftar[i].outputDalam(i + 1));
        }
        for(int i = 0; i < nilaiKartu.length; i++){
            nilaiKartu[i].setText(laporan[i]);
        }
    }

    //OUTPUT LUAR CLASS (pesan)
    private void outputPesanInfo(String judul, String pesan){
        JOptionPane.showMessageDialog(this, pesan, judul, JOptionPane.INFORMATION_MESSAGE);
    }
    private void outputPesanDatabase(String pesan){
        JOptionPane.showMessageDialog(this, "Gagal mencatat ke database (data di antrian tetap diproses):\n" + pesan,
            "Database", JOptionPane.WARNING_MESSAGE);
    }
    private void outputPeekPegawai(Pegawai p){
        if(p == null){
            this.outputPesanInfo("Queue Kosong", "Queue pegawai kosong!");
        } else {
            this.outputPesanInfo("Data Paling Depan (Front)", "Data terdepan : " + p.getNama()
                + "\nNIP : " + p.getNIP()
                + "\nTotal gaji : Rp " + Waktu.formatRupiah(p.hitungTotalGaji()));
        }
    }
    //p = null berarti queue kosong, kosong = kondisi queue setelah dequeue
    private void outputDequeuePegawai(Pegawai p, boolean kosong){
        if(p == null){
            this.outputPesanInfo("Queue Kosong", "Queue pegawai kosong!");
        } else {
            String pesan = "Data pegawai " + p.getNama() + " berhasil dihapus dan disimpan ke riwayat.";

            if(kosong){
                pesan += "\nQueue pegawai sekarang kosong.";
            }
            this.outputPesanInfo("Dequeue Berhasil", pesan);
        }
    }
    private void outputHasilCari(Pegawai p, String NIP){
        if(p == null){
            this.outputPesanInfo("Hasil Pencarian", "Pegawai dengan NIP " + NIP + " tidak ditemukan.");
        } else {
            this.outputPesanInfo("Pegawai Ditemukan", p.outputDetail());
        }
    }

    //PROSES + OUTPUT DIPISAH (proses di Queue, output di method output di atas)
    private void tambahPegawai(){
        new FormPegawai(this).setVisible(true);
    }
    //dipanggil FormPegawai setelah data valid : masuk ke queue, lalu dicatat ke database
    public void terimaPegawai(Pegawai p){
        this.antrian.enqueue(p);
        this.outputDalam();
        if(!Database.simpanPegawai(p)){
            this.outputPesanDatabase(Database.getPesanError());
        }
    }
    private void peekPegawai(){
        this.outputPeekPegawai(this.antrian.peek());
    }
    private void dequeuePegawai(){
        Pegawai p = this.antrian.dequeue();
        boolean tercatat = true;

        if(p != null){
            tercatat = Database.tandaiPegawaiDihapus(p);
        }
        this.outputDequeuePegawai(p, this.antrian.isEmpty());
        this.outputDalam();
        if(!tercatat){
            this.outputPesanDatabase(Database.getPesanError());
        }
    }
    private void lihatRiwayat(){
        if(this.antrian.isRiwayatEmpty()){
            this.outputPesanInfo("Riwayat", "Riwayat pegawai yang dihapus masih kosong.");
        } else {
            new FrameRiwayat(this, this.antrian.ambilRiwayat()).setVisible(true);
        }
    }
    //linear search NIP ada di QueuePegawai.cariNIP
    private void cariPegawai(){
        String masukan = JOptionPane.showInputDialog(this, "Masukkan NIP yang dicari :",
            "Cari Pegawai (Linear Search)", JOptionPane.QUESTION_MESSAGE);

        if(masukan != null){
            String NIP = masukan.trim();
            String pesan = Pegawai.cekNIP(NIP);

            if(pesan.isEmpty()){
                this.outputHasilCari(this.antrian.cariNIP(NIP), NIP);
            } else {
                JOptionPane.showMessageDialog(this, pesan, "Input tidak valid", JOptionPane.WARNING_MESSAGE);
            }
        }
    }
}
