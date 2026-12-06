package com.mycompany.tugas.gaji.parkir.gui.frame;

import com.mycompany.tugas.gaji.parkir.gui.database.Database;
import com.mycompany.tugas.gaji.parkir.gui.model.*;

//JFRAME PENGGAJIAN : tabel antrian + laporan + tombol operasi queue
//Tampilan dibuat dengan GUI Builder NetBeans (drag & drop), lihat FrameGaji.form
public class FrameGaji extends javax.swing.JFrame {
    //WARNA DAN FONT untuk tabel (header + renderer tidak bisa diatur di Properties, jadi diatur di aturTabel)
    private static final java.awt.Color BIRU = new java.awt.Color(31, 78, 121);
    private static final java.awt.Color MERAH = new java.awt.Color(153, 0, 0);
    private static final java.awt.Color BARIS_FRONT = new java.awt.Color(220, 242, 222);
    private static final java.awt.Color BARIS_REAR = new java.awt.Color(221, 235, 250);
    private static final java.awt.Font TEBAL = new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 13);

    //ATRIBUT
    private final Menu induk;
    private final QueuePegawai antrian;
    private final javax.swing.table.DefaultTableModel model = new javax.swing.table.DefaultTableModel(Pegawai.KOLOM, 0){
        @Override
        public boolean isCellEditable(int baris, int kolom){
            return false;
        }
    };
    private javax.swing.JLabel[] nilaiKartu;

    //CONSTRUCTOR
    public FrameGaji(Menu induk, QueuePegawai antrian) {
        this.induk = induk;
        this.antrian = antrian;
        initComponents();
        aturFrame();
    }

    //PENGATURAN AWAL (di luar Generated Code, aman dari Form Editor)
    private void aturFrame(){
        nilaiKartu = new javax.swing.JLabel[]{jumlahLabel, totalLabel, rataLabel, tertinggiLabel, terendahLabel};
        aturTabel(Pegawai.LEBAR, Pegawai.KOLOM_STATUS);
        //Menu disembunyikan selama jendela ini terbuka, tampil lagi saat ditutup (formWindowClosed)
        induk.setVisible(false);
        setLocationRelativeTo(null);
        //tabel dimuat ulang tiap jendela ini aktif lagi (misal setelah form tambah data ditutup)
        addWindowListener(new java.awt.event.WindowAdapter(){
            @Override
            public void windowActivated(java.awt.event.WindowEvent e){
                outputDalam();
            }
        });
        outputDalam();
    }

    //tabel hasil drag & drop diberi model, lebar kolom, warna header, dan renderer
    //baris pertama hijau (FRONT), baris terakhir biru (REAR), teks PERINGATAN merah
    private void aturTabel(int[] lebar, int kolomStatus){
        tabel.setModel(model);
        tabel.getTableHeader().setFont(TEBAL);
        tabel.getTableHeader().setBackground(BIRU);
        tabel.getTableHeader().setForeground(java.awt.Color.WHITE);
        tabel.getTableHeader().setReorderingAllowed(false);
        tabel.setDefaultRenderer(Object.class, new javax.swing.table.DefaultTableCellRenderer(){
            @Override
            public java.awt.Component getTableCellRendererComponent(javax.swing.JTable t, Object nilai, boolean dipilih,
                                                                    boolean fokus, int baris, int kolom){
                java.awt.Component c = super.getTableCellRendererComponent(t, nilai, dipilih, fokus, baris, kolom);

                if(!dipilih){
                    c.setForeground(java.awt.Color.BLACK);
                    c.setBackground(java.awt.Color.WHITE);
                    if(baris == 0){
                        c.setBackground(BARIS_FRONT);
                    } else if(baris == t.getRowCount() - 1){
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
            tabel.getColumnModel().getColumn(i).setPreferredWidth(lebar[i]);
        }
    }

    //OUTPUT DALAM CLASS : isi ulang tabel dan kartu laporan dari queue
    private void outputDalam(){
        Pegawai[] daftar = antrian.ambilDaftar();
        String[] laporan = antrian.outputLaporan();

        model.setRowCount(0);
        for(int i = 0; i < daftar.length; i++){
            model.addRow(daftar[i].outputDalam(i + 1));
        }
        for(int i = 0; i < nilaiKartu.length; i++){
            nilaiKartu[i].setText(laporan[i]);
        }
    }

    //OUTPUT LUAR CLASS (pesan)
    private void outputPesanInfo(String judul, String pesan){
        javax.swing.JOptionPane.showMessageDialog(this, pesan, judul, javax.swing.JOptionPane.INFORMATION_MESSAGE);
    }
    private void outputPesanDatabase(String pesan){
        javax.swing.JOptionPane.showMessageDialog(this, "Gagal mencatat ke database (data di antrian tetap diproses):\n" + pesan,
            "Database", javax.swing.JOptionPane.WARNING_MESSAGE);
    }
    private void outputPeekPegawai(Pegawai p){
        if(p == null){
            outputPesanInfo("Queue Kosong", "Queue pegawai kosong!");
        } else {
            outputPesanInfo("Data Paling Depan (Front)", "Data terdepan : " + p.getNama()
                + "\nNIP : " + p.getNIP()
                + "\nTotal gaji : Rp " + Waktu.formatRupiah(p.hitungTotalGaji()));
        }
    }
    //p = null berarti queue kosong, kosong = kondisi queue setelah dequeue
    private void outputDequeuePegawai(Pegawai p, boolean kosong){
        if(p == null){
            outputPesanInfo("Queue Kosong", "Queue pegawai kosong!");
        } else {
            String pesan = "Data pegawai " + p.getNama() + " berhasil dihapus dan disimpan ke riwayat.";

            if(kosong){
                pesan += "\nQueue pegawai sekarang kosong.";
            }
            outputPesanInfo("Dequeue Berhasil", pesan);
        }
    }
    private void outputHasilCari(Pegawai p, String NIP){
        if(p == null){
            outputPesanInfo("Hasil Pencarian", "Pegawai dengan NIP " + NIP + " tidak ditemukan.");
        } else {
            outputPesanInfo("Pegawai Ditemukan", p.outputDetail());
        }
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        headerPanel = new javax.swing.JPanel();
        judulLabel = new javax.swing.JLabel();
        subLabel = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tabel = new javax.swing.JTable();
        bawahPanel = new javax.swing.JPanel();
        legendaPanel = new javax.swing.JPanel();
        frontLabel = new javax.swing.JLabel();
        rearLabel = new javax.swing.JLabel();
        kartuPanel = new javax.swing.JPanel();
        kartu1Panel = new javax.swing.JPanel();
        judulKartu1Label = new javax.swing.JLabel();
        jumlahLabel = new javax.swing.JLabel();
        kartu2Panel = new javax.swing.JPanel();
        judulKartu2Label = new javax.swing.JLabel();
        totalLabel = new javax.swing.JLabel();
        kartu3Panel = new javax.swing.JPanel();
        judulKartu3Label = new javax.swing.JLabel();
        rataLabel = new javax.swing.JLabel();
        kartu4Panel = new javax.swing.JPanel();
        judulKartu4Label = new javax.swing.JLabel();
        tertinggiLabel = new javax.swing.JLabel();
        kartu5Panel = new javax.swing.JPanel();
        judulKartu5Label = new javax.swing.JLabel();
        terendahLabel = new javax.swing.JLabel();
        tombolPanel = new javax.swing.JPanel();
        tambahButton = new javax.swing.JButton();
        peekButton = new javax.swing.JButton();
        hapusButton = new javax.swing.JButton();
        riwayatButton = new javax.swing.JButton();
        cariButton = new javax.swing.JButton();
        kembaliButton = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Penggajian Pegawai");
        addWindowListener(new java.awt.event.WindowAdapter() {
            public void windowClosed(java.awt.event.WindowEvent evt) {
                formWindowClosed(evt);
            }
        });

        headerPanel.setBackground(new java.awt.Color(31, 78, 121));
        headerPanel.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 20, 14, 20));
        headerPanel.setLayout(new java.awt.GridLayout(2, 1));

        judulLabel.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        judulLabel.setForeground(new java.awt.Color(255, 255, 255));
        judulLabel.setText("Penggajian Pegawai");
        headerPanel.add(judulLabel);

        subLabel.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        subLabel.setForeground(new java.awt.Color(229, 229, 229));
        subLabel.setText("Queue (FIFO) : masuk di belakang, keluar dari depan");
        headerPanel.add(subLabel);

        getContentPane().add(headerPanel, java.awt.BorderLayout.NORTH);

        tabel.setAutoResizeMode(javax.swing.JTable.AUTO_RESIZE_OFF);
        tabel.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        tabel.setRowHeight(26);
        jScrollPane1.setViewportView(tabel);

        getContentPane().add(jScrollPane1, java.awt.BorderLayout.CENTER);

        bawahPanel.setBackground(new java.awt.Color(245, 247, 250));
        bawahPanel.setLayout(new javax.swing.BoxLayout(bawahPanel, javax.swing.BoxLayout.Y_AXIS));

        legendaPanel.setBackground(new java.awt.Color(245, 247, 250));
        legendaPanel.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 8, 4));

        frontLabel.setBackground(new java.awt.Color(220, 242, 222));
        frontLabel.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        frontLabel.setText("  FRONT (keluar duluan)  ");
        frontLabel.setOpaque(true);
        legendaPanel.add(frontLabel);

        rearLabel.setBackground(new java.awt.Color(221, 235, 250));
        rearLabel.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        rearLabel.setText("  REAR (masuk terakhir)  ");
        rearLabel.setOpaque(true);
        legendaPanel.add(rearLabel);

        bawahPanel.add(legendaPanel);

        kartuPanel.setBackground(new java.awt.Color(245, 247, 250));
        kartuPanel.setBorder(javax.swing.BorderFactory.createEmptyBorder(4, 12, 4, 12));
        kartuPanel.setLayout(new java.awt.GridLayout(1, 5, 10, 0));

        kartu1Panel.setBackground(new java.awt.Color(255, 255, 255));
        kartu1Panel.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(207, 216, 220)), javax.swing.BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        kartu1Panel.setLayout(new java.awt.GridLayout(2, 1));

        judulKartu1Label.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        judulKartu1Label.setForeground(new java.awt.Color(69, 90, 100));
        judulKartu1Label.setText("Jumlah pegawai");
        kartu1Panel.add(judulKartu1Label);

        jumlahLabel.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        jumlahLabel.setText("-");
        kartu1Panel.add(jumlahLabel);

        kartuPanel.add(kartu1Panel);

        kartu2Panel.setBackground(new java.awt.Color(255, 255, 255));
        kartu2Panel.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(207, 216, 220)), javax.swing.BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        kartu2Panel.setLayout(new java.awt.GridLayout(2, 1));

        judulKartu2Label.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        judulKartu2Label.setForeground(new java.awt.Color(69, 90, 100));
        judulKartu2Label.setText("Total gaji");
        kartu2Panel.add(judulKartu2Label);

        totalLabel.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        totalLabel.setText("-");
        kartu2Panel.add(totalLabel);

        kartuPanel.add(kartu2Panel);

        kartu3Panel.setBackground(new java.awt.Color(255, 255, 255));
        kartu3Panel.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(207, 216, 220)), javax.swing.BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        kartu3Panel.setLayout(new java.awt.GridLayout(2, 1));

        judulKartu3Label.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        judulKartu3Label.setForeground(new java.awt.Color(69, 90, 100));
        judulKartu3Label.setText("Rata-rata gaji");
        kartu3Panel.add(judulKartu3Label);

        rataLabel.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        rataLabel.setText("-");
        kartu3Panel.add(rataLabel);

        kartuPanel.add(kartu3Panel);

        kartu4Panel.setBackground(new java.awt.Color(255, 255, 255));
        kartu4Panel.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(207, 216, 220)), javax.swing.BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        kartu4Panel.setLayout(new java.awt.GridLayout(2, 1));

        judulKartu4Label.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        judulKartu4Label.setForeground(new java.awt.Color(69, 90, 100));
        judulKartu4Label.setText("Gaji tertinggi");
        kartu4Panel.add(judulKartu4Label);

        tertinggiLabel.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        tertinggiLabel.setText("-");
        kartu4Panel.add(tertinggiLabel);

        kartuPanel.add(kartu4Panel);

        kartu5Panel.setBackground(new java.awt.Color(255, 255, 255));
        kartu5Panel.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(207, 216, 220)), javax.swing.BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        kartu5Panel.setLayout(new java.awt.GridLayout(2, 1));

        judulKartu5Label.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        judulKartu5Label.setForeground(new java.awt.Color(69, 90, 100));
        judulKartu5Label.setText("Gaji terendah");
        kartu5Panel.add(judulKartu5Label);

        terendahLabel.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        terendahLabel.setText("-");
        kartu5Panel.add(terendahLabel);

        kartuPanel.add(kartu5Panel);

        bawahPanel.add(kartuPanel);

        tombolPanel.setBackground(new java.awt.Color(245, 247, 250));
        tombolPanel.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.CENTER, 10, 10));

        tambahButton.setBackground(new java.awt.Color(0, 102, 0));
        tambahButton.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        tambahButton.setForeground(new java.awt.Color(255, 255, 255));
        tambahButton.setText("Tambah (Enqueue)");
        tambahButton.setBorderPainted(false);
        tambahButton.setFocusPainted(false);
        tambahButton.setOpaque(true);
        tambahButton.setPreferredSize(new java.awt.Dimension(190, 36));
        tambahButton.addActionListener(this::tambahButtonActionPerformed);
        tombolPanel.add(tambahButton);

        peekButton.setBackground(new java.awt.Color(31, 78, 121));
        peekButton.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        peekButton.setForeground(new java.awt.Color(255, 255, 255));
        peekButton.setText("Lihat Depan (Peek)");
        peekButton.setBorderPainted(false);
        peekButton.setFocusPainted(false);
        peekButton.setOpaque(true);
        peekButton.setPreferredSize(new java.awt.Dimension(190, 36));
        peekButton.addActionListener(this::peekButtonActionPerformed);
        tombolPanel.add(peekButton);

        hapusButton.setBackground(new java.awt.Color(153, 0, 0));
        hapusButton.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        hapusButton.setForeground(new java.awt.Color(255, 255, 255));
        hapusButton.setText("Hapus Depan (Dequeue)");
        hapusButton.setBorderPainted(false);
        hapusButton.setFocusPainted(false);
        hapusButton.setOpaque(true);
        hapusButton.setPreferredSize(new java.awt.Dimension(190, 36));
        hapusButton.addActionListener(this::hapusButtonActionPerformed);
        tombolPanel.add(hapusButton);

        riwayatButton.setBackground(new java.awt.Color(230, 108, 0));
        riwayatButton.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        riwayatButton.setForeground(new java.awt.Color(255, 255, 255));
        riwayatButton.setText("Riwayat Dihapus");
        riwayatButton.setBorderPainted(false);
        riwayatButton.setFocusPainted(false);
        riwayatButton.setOpaque(true);
        riwayatButton.setPreferredSize(new java.awt.Dimension(190, 36));
        riwayatButton.addActionListener(this::riwayatButtonActionPerformed);
        tombolPanel.add(riwayatButton);

        cariButton.setBackground(new java.awt.Color(31, 78, 121));
        cariButton.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        cariButton.setForeground(new java.awt.Color(255, 255, 255));
        cariButton.setText("Cari NIP");
        cariButton.setBorderPainted(false);
        cariButton.setFocusPainted(false);
        cariButton.setOpaque(true);
        cariButton.setPreferredSize(new java.awt.Dimension(190, 36));
        cariButton.addActionListener(this::cariButtonActionPerformed);
        tombolPanel.add(cariButton);

        kembaliButton.setBackground(new java.awt.Color(96, 125, 139));
        kembaliButton.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        kembaliButton.setForeground(new java.awt.Color(255, 255, 255));
        kembaliButton.setText("Kembali");
        kembaliButton.setBorderPainted(false);
        kembaliButton.setFocusPainted(false);
        kembaliButton.setOpaque(true);
        kembaliButton.setPreferredSize(new java.awt.Dimension(190, 36));
        kembaliButton.addActionListener(this::kembaliButtonActionPerformed);
        tombolPanel.add(kembaliButton);

        bawahPanel.add(tombolPanel);

        getContentPane().add(bawahPanel, java.awt.BorderLayout.SOUTH);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void formWindowClosed(java.awt.event.WindowEvent evt) {//GEN-FIRST:event_formWindowClosed
        induk.setVisible(true);
        induk.toFront();
    }//GEN-LAST:event_formWindowClosed

    private void tambahButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_tambahButtonActionPerformed
        new FormPegawai(this, antrian).setVisible(true);
    }//GEN-LAST:event_tambahButtonActionPerformed

    private void peekButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_peekButtonActionPerformed
        outputPeekPegawai(antrian.peek());
    }//GEN-LAST:event_peekButtonActionPerformed

    private void hapusButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_hapusButtonActionPerformed
        Pegawai p = antrian.dequeue();
        boolean tercatat = true;
        
        if(p != null){
            tercatat = Database.tandaiPegawaiDihapus(p);
        }
        outputDequeuePegawai(p, antrian.isEmpty());
        outputDalam();
        if(!tercatat){
            outputPesanDatabase(Database.getPesanError());
        }
    }//GEN-LAST:event_hapusButtonActionPerformed

    private void riwayatButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_riwayatButtonActionPerformed
        if(antrian.isRiwayatEmpty()){
            outputPesanInfo("Riwayat", "Riwayat pegawai yang dihapus masih kosong.");
        } else {
            new FrameRiwayat(this, antrian.ambilRiwayat()).setVisible(true);
        }
    }//GEN-LAST:event_riwayatButtonActionPerformed

    private void cariButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cariButtonActionPerformed
        //linear search NIP ada di QueuePegawai.cariNIP
        String masukan = javax.swing.JOptionPane.showInputDialog(this, "Masukkan NIP yang dicari :",
            "Cari Pegawai (Linear Search)", javax.swing.JOptionPane.QUESTION_MESSAGE);
        
        if(masukan != null){
            String NIP = masukan.trim();
            String pesan = Pegawai.cekNIP(NIP);
        
            if(pesan.isEmpty()){
                outputHasilCari(antrian.cariNIP(NIP), NIP);
            } else {
                javax.swing.JOptionPane.showMessageDialog(this, pesan, "Input tidak valid", javax.swing.JOptionPane.WARNING_MESSAGE);
            }
        }
    }//GEN-LAST:event_cariButtonActionPerformed

    private void kembaliButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_kembaliButtonActionPerformed
        dispose();
    }//GEN-LAST:event_kembaliButtonActionPerformed

    //dipanggil FormPegawai setelah data valid : masuk ke queue, lalu dicatat ke database
    public void terimaPegawai(Pegawai p){
        antrian.enqueue(p);
        outputDalam();
        if(!Database.simpanPegawai(p)){
            outputPesanDatabase(Database.getPesanError());
        }
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel bawahPanel;
    private javax.swing.JButton cariButton;
    private javax.swing.JLabel frontLabel;
    private javax.swing.JButton hapusButton;
    private javax.swing.JPanel headerPanel;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel judulKartu1Label;
    private javax.swing.JLabel judulKartu2Label;
    private javax.swing.JLabel judulKartu3Label;
    private javax.swing.JLabel judulKartu4Label;
    private javax.swing.JLabel judulKartu5Label;
    private javax.swing.JLabel judulLabel;
    private javax.swing.JLabel jumlahLabel;
    private javax.swing.JPanel kartu1Panel;
    private javax.swing.JPanel kartu2Panel;
    private javax.swing.JPanel kartu3Panel;
    private javax.swing.JPanel kartu4Panel;
    private javax.swing.JPanel kartu5Panel;
    private javax.swing.JPanel kartuPanel;
    private javax.swing.JButton kembaliButton;
    private javax.swing.JPanel legendaPanel;
    private javax.swing.JButton peekButton;
    private javax.swing.JLabel rataLabel;
    private javax.swing.JLabel rearLabel;
    private javax.swing.JButton riwayatButton;
    private javax.swing.JLabel subLabel;
    private javax.swing.JTable tabel;
    private javax.swing.JButton tambahButton;
    private javax.swing.JLabel terendahLabel;
    private javax.swing.JLabel tertinggiLabel;
    private javax.swing.JPanel tombolPanel;
    private javax.swing.JLabel totalLabel;
    // End of variables declaration//GEN-END:variables
}
