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

//JFRAME RIWAYAT : tabel pegawai yang sudah di-dequeue (terbaru ke terlama)
public class FrameRiwayat extends JFrame {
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

    public FrameRiwayat(FrameGaji induk, Pegawai[] daftar) {
        super("Riwayat Pegawai yang Dihapus");
        DefaultTableModel model = new DefaultTableModel(Pegawai.KOLOM, 0){
            @Override
            public boolean isCellEditable(int baris, int kolom){
                return false;
            }
        };
        JTable tabel = this.buatTabel(model, Pegawai.LEBAR, Pegawai.KOLOM_STATUS);
        JButton btnTutup = this.buatTombol("Tutup", ABU, 120);
        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 10));
        JLabel lblJumlah = new JLabel("Jumlah riwayat : " + daftar.length);

        for(int i = 0; i < daftar.length; i++){
            model.addRow(daftar[i].outputDalam(i + 1));
        }
        lblJumlah.setFont(TEBAL);
        btnTutup.addActionListener(e -> this.dispose());
        bawah.setBackground(LATAR);
        bawah.add(lblJumlah);
        bawah.add(btnTutup);

        setLayout(new BorderLayout());
        add(this.buatHeader("Riwayat Pegawai yang Dihapus", "Urutan : terbaru ke terlama (hasil Dequeue)"), BorderLayout.NORTH);
        add(new JScrollPane(tabel), BorderLayout.CENTER);
        add(bawah, BorderLayout.SOUTH);

        //FrameGaji dimatikan selama jendela ini terbuka
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        induk.setEnabled(false);
        addWindowListener(new WindowAdapter(){
            @Override
            public void windowClosed(WindowEvent e){
                induk.setEnabled(true);
                induk.toFront();
            }
        });
        setSize(1200, 420);
        setLocationRelativeTo(induk);
    }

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
}
