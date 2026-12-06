package com.mycompany.tugas.gaji.parkir.gui.frame;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */

import com.mycompany.tugas.gaji.parkir.gui.database.Database;
import com.mycompany.tugas.gaji.parkir.gui.model.*;

/**
 *
 * @author Farah
 */
public class FormKendaraan extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(FormKendaraan.class.getName());

    /**
     * Creates new form Menu
     */
    private javax.swing.JFrame jendelaInduk;
    private QueueKendaraan antrian;

    public FormKendaraan() {
        this(null, null);
    }

    //jendelaInduk dan antrian diisi FrameParkir (this, antrian). Kosong = form dibuka sendiri (preview NetBeans)
    public FormKendaraan(javax.swing.JFrame jendelaInduk, QueueKendaraan antrian) {
        this.jendelaInduk = jendelaInduk;
        this.antrian = antrian;
        initComponents();
        aturForm();
    }

    //PENGATURAN AWAL (di luar Generated Code, aman dari Form Editor)
    private void aturForm(){
        javax.swing.ButtonGroup grupJK = new javax.swing.ButtonGroup();

        buttonGroup1.add(umumTanpaIdentitasRadioButton);
        buttonGroup1.add(umumDenganIdentitasRadioButton);
        buttonGroup1.add(pegawaiRadioButton);
        umumTanpaIdentitasRadioButton.setSelected(true);
        grupJK.add(perempuanRadioButton);
        grupJK.add(lakiRadioButton);
        perempuanRadioButton.setSelected(true);

        aturSpinner(jamMasukSpinner, 23);
        aturSpinner(menitMasukSpinner, 59);
        aturSpinner(detikMasukSpinner, 59);
        aturSpinner(jamKeluarSpinner, 23);
        aturSpinner(menitKeluarSpinner, 59);
        aturSpinner(detikKeluarSpinner, 59);

        umumTanpaIdentitasRadioButton.addActionListener(e -> aturPemilik());
        umumDenganIdentitasRadioButton.addActionListener(e -> aturPemilik());
        pegawaiRadioButton.addActionListener(e -> aturPemilik());
        jenisKendaraanField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener(){
            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e){ perbaruiInfoTarif(); }
            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e){ perbaruiInfoTarif(); }
            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e){ perbaruiInfoTarif(); }
        });
        simpanButton.addActionListener(e -> simpan());
        batalButton.addActionListener(e -> dispose());
        getRootPane().setDefaultButton(simpanButton);
        aturPemilik();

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
        s.setEditor(new javax.swing.JSpinner.NumberEditor(s, "00"));
    }
    //jenis : 1 = Mobil, 2 = Truk, 3 = Motor, 0 = tidak dikenal
    private int inputJenis(){
        return Kendaraan.bacaKodeJenis(jenisKendaraanField.getText().trim());
    }
    //pemilik : 1 = umum tanpa identitas, 2 = umum dengan identitas, 3 = pegawai
    private int inputTipePemilik(){
        int tipe = 1;

        if(umumDenganIdentitasRadioButton.isSelected()){
            tipe = 2;
        } else if(pegawaiRadioButton.isSelected()){
            tipe = 3;
        }
        return tipe;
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

    //OUTPUT : kolom identitas hanya aktif sesuai tipe pemilik
    private void aturPemilik(){
        int tipe = inputTipePemilik();

        namaField.setEnabled(tipe >= 2);
        alamatField.setEnabled(tipe >= 2);
        perempuanRadioButton.setEnabled(tipe >= 2);
        lakiRadioButton.setEnabled(tipe >= 2);
        nipField.setEnabled(tipe == 3);
        golonganComboBox.setEnabled(tipe == 3);
        perbaruiInfoTarif();
    }
    //OUTPUT : info tarif sesuai jenis (polimorfisme) dan tipe pemilik
    private void perbaruiInfoTarif(){
        int jenis = inputJenis();
        String teks = "Isi jenis dengan Mobil, Truk, atau Motor";

        if(jenis != 0){
            Kendaraan contoh = Kendaraan.buatKendaraan(jenis);

            teks = "Umum Rp " + Waktu.formatRupiah(contoh.tarifPerJam()) + "/jam";
            if(inputTipePemilik() == 3){
                if(contoh.tarifHarianPegawai() > 0){
                    teks = "Pegawai Rp " + Waktu.formatRupiah(contoh.tarifHarianPegawai()) + "/hari";
                } else {
                    teks += " (" + contoh.getJenis() + " pegawai ikut tarif umum)";
                }
            }
        }
        jLabel8.setText(teks);
    }

    //PROSES
    //membuat pemilik sesuai tipe (null = umum tanpa identitas)
    private Person buatPemilik(int tipe){
        Person pemilik = null;
        String nama = namaField.getText().trim();
        String alamat = alamatField.getText().trim();

        if(tipe == 2){
            pemilik = new Person(nama, alamat, inputJenisKelamin());
        } else if(tipe == 3){
            pemilik = new Pegawai(nipField.getText().trim(), nama, alamat, inputJenisKelamin(), inputGolongan());
        }
        return pemilik;
    }
    //cek semua isian sesuai tipe pemilik, hasil : pesan kesalahan ("" jika valid)
    private String cekIsian(int tipe){
        String pesan = "";

        if(inputJenis() == 0){
            pesan = "Jenis kendaraan harus Mobil, Truk, atau Motor!";
        }
        if(pesan.isEmpty()){
            pesan = Kendaraan.cekPlat(platNomorField.getText().trim().toUpperCase());
        }
        if(pesan.isEmpty() && tipe == 3){
            pesan = Pegawai.cekNIP(nipField.getText().trim());
        }
        if(pesan.isEmpty() && tipe >= 2){
            pesan = Person.cekNama(namaField.getText().trim());
        }
        if(pesan.isEmpty() && tipe >= 2){
            pesan = Person.cekAlamat(alamatField.getText().trim());
        }
        return pesan;
    }
    //jika valid kirim Kendaraan ke jendela induk lalu tutup form
    private void simpan(){
        int tipe = inputTipePemilik();
        String pesan = cekIsian(tipe);

        if(pesan.isEmpty()){
            Kendaraan K = Kendaraan.buatKendaraan(inputJenis());

            K.setKendaraan(platNomorField.getText().trim().toUpperCase(), buatPemilik(tipe));
            K.setJamMasuk(inputWaktu(jamMasukSpinner, menitMasukSpinner, detikMasukSpinner));
            K.setJamKeluar(inputWaktu(jamKeluarSpinner, menitKeluarSpinner, detikKeluarSpinner));
            if(antrian != null){
                antrian.enqueue(K);
                if(!Database.simpanKendaraan(K)){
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

        buttonGroup1 = new javax.swing.ButtonGroup();
        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jenisKendaraanLabel = new javax.swing.JLabel();
        platNomorLabel = new javax.swing.JLabel();
        pemilikLabel = new javax.swing.JLabel();
        umumTanpaIdentitasRadioButton = new javax.swing.JRadioButton();
        umumDenganIdentitasRadioButton = new javax.swing.JRadioButton();
        pegawaiRadioButton = new javax.swing.JRadioButton();
        nipLabel1 = new javax.swing.JLabel();
        namaLabel1 = new javax.swing.JLabel();
        alamatLabel1 = new javax.swing.JLabel();
        nipField = new javax.swing.JTextField();
        namaField = new javax.swing.JTextField();
        alamatField = new javax.swing.JTextField();
        jenisKendaraanField = new javax.swing.JTextField();
        platNomorField = new javax.swing.JTextField();
        jenisKelaminLabel = new javax.swing.JLabel();
        perempuanRadioButton = new javax.swing.JRadioButton();
        lakiRadioButton = new javax.swing.JRadioButton();
        golonganLabel = new javax.swing.JLabel();
        golonganComboBox = new javax.swing.JComboBox<>();
        jLabel8 = new javax.swing.JLabel();
        datangLabel = new javax.swing.JLabel();
        jamMasukSpinner = new javax.swing.JSpinner();
        menitMasukSpinner = new javax.swing.JSpinner();
        detikMasukSpinner = new javax.swing.JSpinner();
        pulangLabel = new javax.swing.JLabel();
        jamKeluarSpinner = new javax.swing.JSpinner();
        menitKeluarSpinner = new javax.swing.JSpinner();
        detikKeluarSpinner = new javax.swing.JSpinner();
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
        jLabel1.setText("Tambah Data Kendaraan");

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
                    .addComponent(jLabel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel1, javax.swing.GroupLayout.DEFAULT_SIZE, 483, Short.MAX_VALUE))
                .addContainerGap(29, Short.MAX_VALUE))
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

        jenisKendaraanLabel.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jenisKendaraanLabel.setText("Jenis Kendaraan");

        platNomorLabel.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        platNomorLabel.setText("Plat Nomor");

        pemilikLabel.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        pemilikLabel.setText("Pemilik ");

        umumTanpaIdentitasRadioButton.setText("Umum (tanpa identitas)");

        umumDenganIdentitasRadioButton.setText("Umum (dengan identitas)");

        pegawaiRadioButton.setText("Pegawai");

        nipLabel1.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        nipLabel1.setText("NIP");

        namaLabel1.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        namaLabel1.setText("Nama   ");

        alamatLabel1.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        alamatLabel1.setText("Alamat ");

        nipField.addActionListener(this::nipFieldActionPerformed);

        namaField.addActionListener(this::namaFieldActionPerformed);

        alamatField.addActionListener(this::alamatFieldActionPerformed);

        jenisKendaraanField.addActionListener(this::jenisKendaraanFieldActionPerformed);

        platNomorField.addActionListener(this::platNomorFieldActionPerformed);

        jenisKelaminLabel.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jenisKelaminLabel.setText("Jenis Kelamin");

        perempuanRadioButton.setText("Perempuan (P)");
        perempuanRadioButton.addActionListener(this::perempuanRadioButtonActionPerformed);

        lakiRadioButton.setText("Laki-Laki (L)");

        golonganLabel.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        golonganLabel.setText("Golongan (1-4)");

        golonganComboBox.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "1", "2", "3", "4" }));

        jLabel8.setForeground(new java.awt.Color(102, 102, 102));
        jLabel8.setText("Umum Rp 3.000/jam");

        datangLabel.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        datangLabel.setText("Jam Masuk");

        pulangLabel.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        pulangLabel.setText("Jam Keluar");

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
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(alamatLabel1)
                            .addComponent(namaLabel1)
                            .addComponent(nipLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addGroup(layout.createSequentialGroup()
                                .addGap(68, 68, 68)
                                .addComponent(nipField, javax.swing.GroupLayout.PREFERRED_SIZE, 335, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(alamatField, javax.swing.GroupLayout.PREFERRED_SIZE, 335, javax.swing.GroupLayout.PREFERRED_SIZE))))
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(golonganLabel)
                            .addComponent(datangLabel)
                            .addComponent(pulangLabel)
                            .addComponent(jenisKelaminLabel))
                        .addGap(18, 18, 18)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(perempuanRadioButton, javax.swing.GroupLayout.PREFERRED_SIZE, 127, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(lakiRadioButton, javax.swing.GroupLayout.PREFERRED_SIZE, 98, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                .addComponent(jLabel8, javax.swing.GroupLayout.DEFAULT_SIZE, 335, Short.MAX_VALUE)
                                .addComponent(golonganComboBox, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addGroup(layout.createSequentialGroup()
                                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addGroup(layout.createSequentialGroup()
                                            .addComponent(jamKeluarSpinner, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                            .addComponent(jLabel13, javax.swing.GroupLayout.PREFERRED_SIZE, 12, javax.swing.GroupLayout.PREFERRED_SIZE))
                                        .addGroup(layout.createSequentialGroup()
                                            .addComponent(jamMasukSpinner, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                            .addComponent(jLabel11, javax.swing.GroupLayout.PREFERRED_SIZE, 12, javax.swing.GroupLayout.PREFERRED_SIZE)))
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addGroup(layout.createSequentialGroup()
                                            .addComponent(menitKeluarSpinner, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                            .addComponent(jLabel14, javax.swing.GroupLayout.PREFERRED_SIZE, 12, javax.swing.GroupLayout.PREFERRED_SIZE))
                                        .addGroup(layout.createSequentialGroup()
                                            .addComponent(menitMasukSpinner, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                            .addComponent(jLabel12, javax.swing.GroupLayout.PREFERRED_SIZE, 12, javax.swing.GroupLayout.PREFERRED_SIZE)))
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addComponent(detikKeluarSpinner, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(detikMasukSpinner, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addGap(0, 0, Short.MAX_VALUE))
                                .addGroup(layout.createSequentialGroup()
                                    .addComponent(simpanButton, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(batalButton, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)))))
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(pemilikLabel)
                            .addComponent(platNomorLabel)
                            .addComponent(jenisKendaraanLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                .addComponent(jenisKendaraanField, javax.swing.GroupLayout.DEFAULT_SIZE, 335, Short.MAX_VALUE)
                                .addComponent(platNomorField)
                                .addComponent(umumTanpaIdentitasRadioButton, javax.swing.GroupLayout.PREFERRED_SIZE, 98, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(pegawaiRadioButton, javax.swing.GroupLayout.PREFERRED_SIZE, 98, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(umumDenganIdentitasRadioButton, javax.swing.GroupLayout.PREFERRED_SIZE, 176, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addComponent(namaField, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 335, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(60, Short.MAX_VALUE))
        );

        layout.linkSize(javax.swing.SwingConstants.HORIZONTAL, new java.awt.Component[] {pemilikLabel, platNomorLabel});

        layout.linkSize(javax.swing.SwingConstants.HORIZONTAL, new java.awt.Component[] {lakiRadioButton, perempuanRadioButton});

        layout.linkSize(javax.swing.SwingConstants.HORIZONTAL, new java.awt.Component[] {pegawaiRadioButton, umumDenganIdentitasRadioButton, umumTanpaIdentitasRadioButton});

        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jenisKendaraanLabel)
                    .addComponent(jenisKendaraanField, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(platNomorLabel)
                    .addComponent(platNomorField, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(pemilikLabel)
                    .addComponent(umumTanpaIdentitasRadioButton))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(umumDenganIdentitasRadioButton)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(pegawaiRadioButton)
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(nipLabel1)
                    .addComponent(nipField, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(namaLabel1)
                    .addComponent(namaField, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(alamatLabel1)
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
                    .addComponent(jamMasukSpinner, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(detikMasukSpinner, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(menitMasukSpinner, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel11)
                    .addComponent(jLabel12))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(pulangLabel)
                    .addComponent(jamKeluarSpinner, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(menitKeluarSpinner, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel13)
                    .addComponent(jLabel14)
                    .addComponent(detikKeluarSpinner, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(batalButton, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(simpanButton, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(21, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jenisKendaraanFieldActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jenisKendaraanFieldActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jenisKendaraanFieldActionPerformed

    private void platNomorFieldActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_platNomorFieldActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_platNomorFieldActionPerformed

    private void perempuanRadioButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_perempuanRadioButtonActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_perempuanRadioButtonActionPerformed

    private void alamatFieldActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_alamatFieldActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_alamatFieldActionPerformed

    private void namaFieldActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_namaFieldActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_namaFieldActionPerformed

    private void nipFieldActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_nipFieldActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_nipFieldActionPerformed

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
        java.awt.EventQueue.invokeLater(() -> new FormKendaraan().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JTextField alamatField;
    private javax.swing.JLabel alamatLabel1;
    private javax.swing.JButton batalButton;
    private javax.swing.ButtonGroup buttonGroup1;
    private javax.swing.JLabel datangLabel;
    private javax.swing.JSpinner detikKeluarSpinner;
    private javax.swing.JSpinner detikMasukSpinner;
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
    private javax.swing.JSpinner jamKeluarSpinner;
    private javax.swing.JSpinner jamMasukSpinner;
    private javax.swing.JLabel jenisKelaminLabel;
    private javax.swing.JTextField jenisKendaraanField;
    private javax.swing.JLabel jenisKendaraanLabel;
    private javax.swing.JRadioButton lakiRadioButton;
    private javax.swing.JSpinner menitKeluarSpinner;
    private javax.swing.JSpinner menitMasukSpinner;
    private javax.swing.JTextField namaField;
    private javax.swing.JLabel namaLabel1;
    private javax.swing.JTextField nipField;
    private javax.swing.JLabel nipLabel1;
    private javax.swing.JRadioButton pegawaiRadioButton;
    private javax.swing.JLabel pemilikLabel;
    private javax.swing.JRadioButton perempuanRadioButton;
    private javax.swing.JTextField platNomorField;
    private javax.swing.JLabel platNomorLabel;
    private javax.swing.JLabel pulangLabel;
    private javax.swing.JButton simpanButton;
    private javax.swing.JRadioButton umumDenganIdentitasRadioButton;
    private javax.swing.JRadioButton umumTanpaIdentitasRadioButton;
    // End of variables declaration//GEN-END:variables
}
