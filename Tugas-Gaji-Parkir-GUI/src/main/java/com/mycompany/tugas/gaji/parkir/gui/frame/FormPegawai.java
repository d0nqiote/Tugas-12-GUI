/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package com.mycompany.tugas.gaji.parkir.gui.frame;

import com.mycompany.tugas.gaji.parkir.gui.database.Database;
import com.mycompany.tugas.gaji.parkir.gui.model.*;

/**
 *
 * @author Farah
 */
public class FormPegawai extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(FormPegawai.class.getName());

    /**
     * Creates new form Menu
     */
    private javax.swing.JFrame jendelaInduk;
    private QueuePegawai antrian;

    public FormPegawai() {
        this(null, null);
    }

    //jendelaInduk dan antrian diisi FrameGaji (this, antrian). Kosong = form dibuka sendiri (preview NetBeans)
    public FormPegawai(javax.swing.JFrame jendelaInduk, QueuePegawai antrian) {
        this.jendelaInduk = jendelaInduk;
        this.antrian = antrian;
        initComponents();
        aturForm();
    }

    //PENGATURAN AWAL (di luar Generated Code, aman dari Form Editor)
    private void aturForm(){
        javax.swing.ButtonGroup grupJK = new javax.swing.ButtonGroup();

        grupJK.add(perempuanRadioButton);
        grupJK.add(lakiRadioButton);
        perempuanRadioButton.setSelected(true);

        aturSpinner(jamDatangSpinner, 23);
        aturSpinner(menitDatangSpinner, 59);
        aturSpinner(detikDatangSpinner, 59);
        aturSpinner(jamPulangSpinner, 23);
        aturSpinner(menitPulangSpinner, 59);
        aturSpinner(detikPulangSpinner, 59);

        golonganComboBox.addActionListener(e -> outputInfoGol());
        simpanButton.addActionListener(e -> simpan());
        batalButton.addActionListener(e -> dispose());
        getRootPane().setDefaultButton(simpanButton);
        outputInfoGol();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        if(jendelaInduk != null){
            jendelaInduk.setEnabled(false);   //jendela induk dimatikan selama form terbuka
            addWindowListener(new java.awt.event.WindowAdapter(){
                @Override
                public void windowClosed(java.awt.event.WindowEvent e){
                    jendelaInduk.setEnabled(true);
                    jendelaInduk.toFront();
                    //beri tahu induk agar tabelnya dimuat ulang (induk mendengarkan windowActivated)
                    jendelaInduk.dispatchEvent(new java.awt.event.WindowEvent(jendelaInduk, java.awt.event.WindowEvent.WINDOW_ACTIVATED));
                }
            });
        }
        pack();
        setLocationRelativeTo(jendelaInduk);
    }

    //INPUT
    private static void aturSpinner(javax.swing.JSpinner s, int maks){
        s.setModel(new javax.swing.SpinnerNumberModel(0, 0, maks, 1));
        javax.swing.JSpinner.NumberEditor editor = new javax.swing.JSpinner.NumberEditor(s, "00");
        //huruf dan angka di luar 0 - maks (misal 60 pada jam) langsung ditolak saat diketik
        ((javax.swing.text.NumberFormatter) editor.getTextField().getFormatter()).setAllowsInvalid(false);
        s.setEditor(editor);
    }
    private char inputJenisKelamin(){
        char jk = 'P';

        if(lakiRadioButton.isSelected()){
            jk = 'L';
        }
        return jk;
    }
    private int inputGolongan(){
        return Integer.parseInt((String) golonganComboBox.getSelectedItem());
    }
    private Waktu inputWaktu(javax.swing.JSpinner jam, javax.swing.JSpinner menit, javax.swing.JSpinner detik){
        return new Waktu((Integer) jam.getValue(), (Integer) menit.getValue(), (Integer) detik.getValue());
    }

    //OUTPUT : gaji pokok dan tarif lembur sesuai golongan
    private void outputInfoGol(){
        Pegawai contoh = new Pegawai("", "", "", 'P', inputGolongan());

        jLabel8.setText("Gaji pokok Rp " + Waktu.formatRupiah(contoh.hitungGajiPokok())
            + "  |  lembur Rp " + Waktu.formatRupiah(contoh.hitungTarifLembur()) + "/jam");
    }

    //PROSES : cek semua isian, jika valid kirim Pegawai ke jendela induk lalu tutup form
    private void simpan(){
        String NIP = nipField.getText().trim();
        String nama = namaField.getText().trim();
        String alamat = alamatField.getText().trim();
        String pesan = Pegawai.cekNIP(NIP);

        if(pesan.isEmpty()){
            pesan = Person.cekNama(nama);
        }
        if(pesan.isEmpty()){
            pesan = Person.cekAlamat(alamat);
        }

        if(pesan.isEmpty()){
            Pegawai p = new Pegawai(NIP, nama, alamat, inputJenisKelamin(), inputGolongan(),
                inputWaktu(jamDatangSpinner, menitDatangSpinner, detikDatangSpinner),
                inputWaktu(jamPulangSpinner, menitPulangSpinner, detikPulangSpinner));

            if(antrian != null){
                antrian.enqueue(p);
                if(!Database.simpanPegawai(p)){
                    javax.swing.JOptionPane.showMessageDialog(this, "Data masuk antrian, tetapi gagal dicatat ke database:\n" + Database.getPesanError(), "Database", javax.swing.JOptionPane.WARNING_MESSAGE);
                }
            }
            dispose();
        } else {
            javax.swing.JOptionPane.showMessageDialog(this, pesan, "Input tidak valid", javax.swing.JOptionPane.WARNING_MESSAGE);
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

        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        nipLabel = new javax.swing.JLabel();
        namaLabel = new javax.swing.JLabel();
        alamatLabel = new javax.swing.JLabel();
        nipField = new javax.swing.JTextField();
        namaField = new javax.swing.JTextField();
        alamatField = new javax.swing.JTextField();
        jenisKelaminLabel = new javax.swing.JLabel();
        perempuanRadioButton = new javax.swing.JRadioButton();
        lakiRadioButton = new javax.swing.JRadioButton();
        golonganLabel = new javax.swing.JLabel();
        golonganComboBox = new javax.swing.JComboBox<>();
        jLabel8 = new javax.swing.JLabel();
        datangLabel = new javax.swing.JLabel();
        jamDatangSpinner = new javax.swing.JSpinner();
        menitDatangSpinner = new javax.swing.JSpinner();
        detikDatangSpinner = new javax.swing.JSpinner();
        pulangLabel = new javax.swing.JLabel();
        jamPulangSpinner = new javax.swing.JSpinner();
        menitPulangSpinner = new javax.swing.JSpinner();
        detikPulangSpinner = new javax.swing.JSpinner();
        simpanButton = new javax.swing.JButton();
        batalButton = new javax.swing.JButton();
        jLabel11 = new javax.swing.JLabel();
        jLabel12 = new javax.swing.JLabel();
        jLabel13 = new javax.swing.JLabel();
        jLabel14 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setBackground(new java.awt.Color(0, 51, 51));

        jPanel1.setBackground(new java.awt.Color(31, 78, 121));
        jPanel1.setBorder(javax.swing.BorderFactory.createEtchedBorder());

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        jLabel1.setText("Tambah Data Pegawai");

        jLabel2.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(229, 229, 229));
        jLabel2.setText("Data masuk ke belakang antrian");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                    .addComponent(jLabel1, javax.swing.GroupLayout.DEFAULT_SIZE, 490, Short.MAX_VALUE)
                    .addComponent(jLabel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap(22, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel2)
                .addContainerGap(15, Short.MAX_VALUE))
        );

        nipLabel.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        nipLabel.setText("NIP");

        namaLabel.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        namaLabel.setText("Nama   ");

        alamatLabel.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        alamatLabel.setText("Alamat ");

        nipField.addActionListener(this::nipFieldActionPerformed);

        namaField.addActionListener(this::namaFieldActionPerformed);

        alamatField.addActionListener(this::alamatFieldActionPerformed);

        jenisKelaminLabel.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jenisKelaminLabel.setText("Jenis Kelamin");

        perempuanRadioButton.setText("Perempuan (P)");
        perempuanRadioButton.addActionListener(this::perempuanRadioButtonActionPerformed);

        lakiRadioButton.setText("Laki-Laki (L)");

        golonganLabel.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        golonganLabel.setText("Golongan (1-4)");

        golonganComboBox.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "1", "2", "3", "4" }));

        jLabel8.setForeground(new java.awt.Color(102, 102, 102));
        jLabel8.setText("Gaji pokok Rp 150.000              |              lembur Rp 50.000/jam");

        datangLabel.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        datangLabel.setText("Jam Datang");

        pulangLabel.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        pulangLabel.setText("Jam Pulang");

        simpanButton.setBackground(new java.awt.Color(0, 102, 0));
        simpanButton.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        simpanButton.setForeground(new java.awt.Color(255, 255, 255));
        simpanButton.setText("Simpan");

        batalButton.setBackground(new java.awt.Color(153, 0, 0));
        batalButton.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        batalButton.setForeground(new java.awt.Color(255, 255, 255));
        batalButton.setText("Batal");

        jLabel11.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel11.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel11.setText(":");

        jLabel12.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel12.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel12.setText(":");

        jLabel13.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel13.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel13.setText(":");

        jLabel14.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel14.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel14.setText(":");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(layout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jenisKelaminLabel)
                            .addComponent(alamatLabel)
                            .addComponent(namaLabel)
                            .addComponent(nipLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(28, 28, 28)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(nipField, javax.swing.GroupLayout.DEFAULT_SIZE, 335, Short.MAX_VALUE)
                            .addComponent(namaField)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(perempuanRadioButton, javax.swing.GroupLayout.PREFERRED_SIZE, 127, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(lakiRadioButton, javax.swing.GroupLayout.PREFERRED_SIZE, 98, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(alamatField)))
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(golonganLabel)
                            .addComponent(datangLabel)
                            .addComponent(pulangLabel))
                        .addGap(18, 18, 18)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel8, javax.swing.GroupLayout.DEFAULT_SIZE, 335, Short.MAX_VALUE)
                            .addComponent(golonganComboBox, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addGroup(layout.createSequentialGroup()
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(layout.createSequentialGroup()
                                        .addComponent(jamPulangSpinner, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(jLabel13, javax.swing.GroupLayout.PREFERRED_SIZE, 12, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addGroup(layout.createSequentialGroup()
                                        .addComponent(jamDatangSpinner, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(jLabel11, javax.swing.GroupLayout.PREFERRED_SIZE, 12, javax.swing.GroupLayout.PREFERRED_SIZE)))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(layout.createSequentialGroup()
                                        .addComponent(menitPulangSpinner, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(jLabel14, javax.swing.GroupLayout.PREFERRED_SIZE, 12, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addGroup(layout.createSequentialGroup()
                                        .addComponent(menitDatangSpinner, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(jLabel12, javax.swing.GroupLayout.PREFERRED_SIZE, 12, javax.swing.GroupLayout.PREFERRED_SIZE)))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(detikPulangSpinner, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(detikDatangSpinner, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(0, 0, Short.MAX_VALUE))
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(simpanButton, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(batalButton, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)))))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        layout.linkSize(javax.swing.SwingConstants.HORIZONTAL, new java.awt.Component[] {alamatLabel, namaLabel, nipLabel});

        layout.linkSize(javax.swing.SwingConstants.HORIZONTAL, new java.awt.Component[] {lakiRadioButton, perempuanRadioButton});

        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(nipLabel)
                    .addComponent(nipField, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(namaLabel)
                    .addComponent(namaField, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(alamatLabel)
                    .addComponent(alamatField, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jenisKelaminLabel)
                    .addComponent(lakiRadioButton)
                    .addComponent(perempuanRadioButton))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(golonganLabel)
                    .addComponent(golonganComboBox, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel8)
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(datangLabel)
                    .addComponent(jamDatangSpinner, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(detikDatangSpinner, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(menitDatangSpinner, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel11)
                    .addComponent(jLabel12))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(pulangLabel)
                    .addComponent(jamPulangSpinner, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(menitPulangSpinner, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel13)
                    .addComponent(jLabel14)
                    .addComponent(detikPulangSpinner, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(batalButton, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(simpanButton, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void nipFieldActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_nipFieldActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_nipFieldActionPerformed

    private void namaFieldActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_namaFieldActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_namaFieldActionPerformed

    private void alamatFieldActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_alamatFieldActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_alamatFieldActionPerformed

    private void perempuanRadioButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_perempuanRadioButtonActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_perempuanRadioButtonActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new FormPegawai().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JTextField alamatField;
    private javax.swing.JLabel alamatLabel;
    private javax.swing.JButton batalButton;
    private javax.swing.JLabel datangLabel;
    private javax.swing.JSpinner detikDatangSpinner;
    private javax.swing.JSpinner detikPulangSpinner;
    private javax.swing.JComboBox<String> golonganComboBox;
    private javax.swing.JLabel golonganLabel;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JSpinner jamDatangSpinner;
    private javax.swing.JSpinner jamPulangSpinner;
    private javax.swing.JLabel jenisKelaminLabel;
    private javax.swing.JRadioButton lakiRadioButton;
    private javax.swing.JSpinner menitDatangSpinner;
    private javax.swing.JSpinner menitPulangSpinner;
    private javax.swing.JTextField namaField;
    private javax.swing.JLabel namaLabel;
    private javax.swing.JTextField nipField;
    private javax.swing.JLabel nipLabel;
    private javax.swing.JRadioButton perempuanRadioButton;
    private javax.swing.JLabel pulangLabel;
    private javax.swing.JButton simpanButton;
    // End of variables declaration//GEN-END:variables
}
