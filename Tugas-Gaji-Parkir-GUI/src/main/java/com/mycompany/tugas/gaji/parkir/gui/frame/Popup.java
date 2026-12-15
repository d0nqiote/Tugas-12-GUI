package com.mycompany.tugas.gaji.parkir.gui.frame;

//POPUP SERAGAM : semua dialog (info, peringatan, detail, input) dibuat di sini supaya tampilannya sama di semua jendela
//Dibuat manual (bukan lewat GUI Builder), jadi aman dari Form Editor
final class Popup {
    private static final java.awt.Color MERAH = new java.awt.Color(153, 0, 0);
    private static final java.awt.Color ABU = new java.awt.Color(69, 90, 100);
    private static final java.awt.Font BIASA = new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 13);
    private static final java.awt.Font TEBAL = new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 13);
    private static final int LEBAR_TEKS = 320;      //lebar maksimal teks pesan sebelum turun baris (piksel)
    private static final int LEBAR_NILAI = 260;     //lebar maksimal nilai pada popup detail
    private static final String[] TOMBOL_OK = {"OK"};

    private Popup(){
    }

    //PESAN BIASA
    static void info(java.awt.Component induk, String judul, String pesan){
        tampil(induk, judul, buatTeks(pesan, LEBAR_TEKS), javax.swing.JOptionPane.INFORMATION_MESSAGE);
    }
    static void peringatan(java.awt.Component induk, String judul, String pesan){
        tampil(induk, judul, buatTeks(pesan, LEBAR_TEKS), javax.swing.JOptionPane.WARNING_MESSAGE);
    }
    //data sudah diproses di antrian, tetapi gagal dicatat ke database
    static void databaseGagal(java.awt.Component induk, String kejadian, String penyebab){
        peringatan(induk, "Database", kejadian + "\n\nPenyebab : " + penyebab);
    }

    //POPUP DETAIL : baris[i] = {label, nilai}, label di kiri dan nilai di kanan, selalu sejajar
    static void detail(java.awt.Component induk, String judul, String[][] baris){
        javax.swing.JPanel isi = new javax.swing.JPanel(new java.awt.GridBagLayout());

        isi.setOpaque(false);
        for(int i = 0; i < baris.length; i++){
            java.awt.GridBagConstraints kiri = new java.awt.GridBagConstraints();
            java.awt.GridBagConstraints kanan = new java.awt.GridBagConstraints();
            javax.swing.JLabel label = new javax.swing.JLabel(baris[i][0]);
            javax.swing.JLabel nilai = new javax.swing.JLabel(buatHtml(baris[i][1], LEBAR_NILAI));

            label.setFont(BIASA);
            label.setForeground(ABU);
            nilai.setFont(TEBAL);
            if("PERINGATAN".equals(baris[i][1])){
                nilai.setForeground(MERAH);
            }

            kiri.gridx = 0;
            kiri.gridy = i;
            kiri.anchor = java.awt.GridBagConstraints.NORTHWEST;
            kiri.insets = new java.awt.Insets(3, 0, 3, 18);
            kanan.gridx = 1;
            kanan.gridy = i;
            kanan.weightx = 1;
            kanan.anchor = java.awt.GridBagConstraints.NORTHWEST;
            kanan.insets = new java.awt.Insets(3, 0, 3, 0);
            isi.add(label, kiri);
            isi.add(nilai, kanan);
        }
        tampil(induk, judul, isi, javax.swing.JOptionPane.INFORMATION_MESSAGE);
    }

    //POPUP INPUT : hasil teks yang diketik, null jika dibatalkan
    static String tanyaTeks(java.awt.Component induk, String judul, String label, String petunjuk, String tombolOk){
        javax.swing.JPanel isi = new javax.swing.JPanel();
        javax.swing.JLabel judulLabel = new javax.swing.JLabel(label);
        javax.swing.JLabel petunjukLabel = new javax.swing.JLabel(petunjuk);
        javax.swing.JTextField kolom = new javax.swing.JTextField(22);
        String[] tombol = {tombolOk, "Batal"};
        javax.swing.JOptionPane pane;
        javax.swing.JDialog dialog;
        String hasil = null;

        isi.setLayout(new javax.swing.BoxLayout(isi, javax.swing.BoxLayout.Y_AXIS));
        isi.setOpaque(false);
        judulLabel.setFont(TEBAL);
        judulLabel.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
        kolom.setFont(BIASA);
        kolom.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
        petunjukLabel.setFont(BIASA);
        petunjukLabel.setForeground(ABU);
        petunjukLabel.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
        isi.add(judulLabel);
        isi.add(javax.swing.Box.createVerticalStrut(8));
        isi.add(kolom);
        isi.add(javax.swing.Box.createVerticalStrut(6));
        isi.add(petunjukLabel);

        pane = new javax.swing.JOptionPane(isi, javax.swing.JOptionPane.QUESTION_MESSAGE,
            javax.swing.JOptionPane.DEFAULT_OPTION, null, tombol, tombol[0]);
        dialog = pane.createDialog(induk, judul);
        //kursor langsung di kolom isian, dan Enter sama dengan menekan tombol utama
        dialog.addWindowListener(new java.awt.event.WindowAdapter(){
            @Override
            public void windowOpened(java.awt.event.WindowEvent e){
                kolom.requestFocusInWindow();
            }
        });
        kolom.addActionListener(e -> pane.setValue(tombol[0]));
        dialog.setVisible(true);
        if(tombol[0].equals(pane.getValue())){
            hasil = kolom.getText();
        }
        dialog.dispose();
        return hasil;
    }

    //INTERNAL
    private static void tampil(java.awt.Component induk, String judul, java.awt.Component isi, int jenis){
        javax.swing.JOptionPane.showOptionDialog(induk, isi, judul, javax.swing.JOptionPane.DEFAULT_OPTION,
            jenis, null, TOMBOL_OK, TOMBOL_OK[0]);
    }
    private static javax.swing.JLabel buatTeks(String pesan, int lebar){
        javax.swing.JLabel hasil = new javax.swing.JLabel(buatHtml(pesan, lebar));

        hasil.setFont(BIASA);
        return hasil;
    }
    //teks dibungkus HTML supaya turun baris otomatis (karakter khusus HTML diamankan, \n jadi baris baru)
    private static String buatHtml(String teks, int lebar){
        String aman = teks.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\n", "<br>");

        return "<html><div style='width:" + lebar + "px'>" + aman + "</div></html>";
    }
}
