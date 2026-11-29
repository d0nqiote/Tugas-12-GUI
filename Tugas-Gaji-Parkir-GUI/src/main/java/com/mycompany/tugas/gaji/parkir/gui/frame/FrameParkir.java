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
import javax.swing.JTextArea;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

//JFRAME PARKIR : tabel antrian + laporan + rekap + tombol operasi queue (semua komponen dibuat di dalam JFrame ini)
public class FrameParkir extends JFrame {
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
    private static final Font MONO = new Font("Monospaced", Font.PLAIN, 13);
    private static final String[] JUDUL_KARTU = {"Jumlah kendaraan", "Total pendapatan", "Rata-rata biaya", "Biaya tertinggi", "Biaya terendah"};

    //ATRIBUT
    private final QueueKendaraan antrian;
    private final DefaultTableModel model = new DefaultTableModel(Kendaraan.KOLOM, 0){
        @Override
        public boolean isCellEditable(int baris, int kolom){
            return false;
        }
    };
    private final JTable tabel;
    private final JLabel[] nilaiKartu = new JLabel[5];
    private final JTextArea areaJenis = new JTextArea(3, 28);
    private final JTextArea areaStatus = new JTextArea(3, 28);

    //CONSTRUCTOR
    public FrameParkir(Menu induk, QueueKendaraan antrian) {
        super("Parkir Kendaraan");
        this.antrian = antrian;
        this.tabel = this.buatTabel(model, Kendaraan.LEBAR, -1);

        setLayout(new BorderLayout());
        add(this.buatHeader("Parkir Kendaraan", "Queue (FIFO) : masuk di belakang, keluar dari depan"), BorderLayout.NORTH);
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
        setSize(1100, 720);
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

    private JPanel buatRekap(){
        JPanel rekap = new JPanel(new GridLayout(1, 2, 10, 0));
        JPanel pJenis = new JPanel(new BorderLayout());
        JPanel pStatus = new JPanel(new BorderLayout());

        areaJenis.setFont(MONO);
        areaJenis.setEditable(false);
        areaStatus.setFont(MONO);
        areaStatus.setEditable(false);
        pJenis.setBorder(BorderFactory.createTitledBorder("Rekap per Jenis Kendaraan"));
        pJenis.add(areaJenis, BorderLayout.CENTER);
        pStatus.setBorder(BorderFactory.createTitledBorder("Rekap per Status Pemilik"));
        pStatus.add(areaStatus, BorderLayout.CENTER);
        rekap.setBackground(LATAR);
        rekap.setBorder(BorderFactory.createEmptyBorder(4, 12, 4, 12));
        rekap.add(pJenis);
        rekap.add(pStatus);
        return rekap;
    }
    private JPanel buatBawah(){
        JPanel bawah = new JPanel();
        JPanel panelTombol = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        JButton btnTambah = this.buatTombol("Tambah (Enqueue)", HIJAU, 200);
        JButton btnPeek = this.buatTombol("Lihat Depan (Peek)", BIRU, 200);
        JButton btnHapus = this.buatTombol("Hapus Depan (Dequeue)", MERAH, 200);
        JButton btnKembali = this.buatTombol("Kembali", ABU, 200);

        btnTambah.addActionListener(e -> this.tambahKendaraan());
        btnPeek.addActionListener(e -> this.peekKendaraan());
        btnHapus.addActionListener(e -> this.dequeueKendaraan());
        btnKembali.addActionListener(e -> this.dispose());

        panelTombol.setBackground(LATAR);
        panelTombol.add(btnTambah);
        panelTombol.add(btnPeek);
        panelTombol.add(btnHapus);
        panelTombol.add(btnKembali);

        bawah.setLayout(new BoxLayout(bawah, BoxLayout.Y_AXIS));
        bawah.setBackground(LATAR);
        bawah.add(this.buatLegenda());
        bawah.add(this.buatPanelKartu(nilaiKartu, JUDUL_KARTU));
        bawah.add(this.buatRekap());
        bawah.add(panelTombol);
        return bawah;
    }

    //OUTPUT DALAM CLASS : isi ulang tabel, kartu laporan, dan rekap dari queue
    private void outputDalam(){
        Kendaraan[] daftar = this.antrian.ambilDaftar();
        String[] laporan = this.antrian.outputLaporan();

        this.model.setRowCount(0);
        for(int i = 0; i < daftar.length; i++){
            this.model.addRow(daftar[i].outputDalam(i + 1));
        }
        for(int i = 0; i < nilaiKartu.length; i++){
            nilaiKartu[i].setText(laporan[i]);
        }
        this.areaJenis.setText(this.antrian.outputRekapJenis());
        this.areaStatus.setText(this.antrian.outputRekapStatus());
    }

    //OUTPUT LUAR CLASS (pesan)
    private void outputPesanInfo(String judul, String pesan){
        JOptionPane.showMessageDialog(this, pesan, judul, JOptionPane.INFORMATION_MESSAGE);
    }
    private void outputPesanDatabase(String pesan){
        JOptionPane.showMessageDialog(this, "Gagal mencatat ke database (data di antrian tetap diproses):\n" + pesan,
            "Database", JOptionPane.WARNING_MESSAGE);
    }
    private void outputPeekKendaraan(Kendaraan K){
        if(K == null){
            this.outputPesanInfo("Queue Kosong", "Queue kendaraan kosong!");
        } else {
            this.outputPesanInfo("Data Paling Depan (Front)", K.outputDetail());
        }
    }
    private void outputDequeueKendaraan(Kendaraan K){
        if(K == null){
            this.outputPesanInfo("Queue Kosong", "Queue kendaraan kosong!");
        } else {
            this.outputPesanInfo("Dequeue Berhasil", "Data kendaraan " + K.getPlat() + " berhasil dihapus.");
        }
    }

    //PROSES + OUTPUT DIPISAH (proses di Queue, output di method output di atas)
    private void tambahKendaraan(){
        new FormKendaraan(this).setVisible(true);
    }
    //dipanggil FormKendaraan setelah data valid : masuk ke queue, lalu dicatat ke database
    public void terimaKendaraan(Kendaraan K){
        this.antrian.enqueue(K);
        this.outputDalam();
        if(!Database.simpanKendaraan(K)){
            this.outputPesanDatabase(Database.getPesanError());
        }
    }
    private void peekKendaraan(){
        this.outputPeekKendaraan(this.antrian.peek());
    }
    private void dequeueKendaraan(){
        Kendaraan K = this.antrian.dequeue();
        boolean tercatat = true;

        if(K != null){
            tercatat = Database.tandaiKendaraanDihapus(K);
        }
        this.outputDequeueKendaraan(K);
        this.outputDalam();
        if(!tercatat){
            this.outputPesanDatabase(Database.getPesanError());
        }
    }
}
