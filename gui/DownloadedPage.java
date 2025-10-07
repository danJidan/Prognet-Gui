package gui;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.io.IOException;
import javax.swing.*;

public class DownloadedPage extends JPanel {

    private DefaultListModel<String> model;
    private final String DOWNLOAD_DIR = "downloads";
    private ZipPage zipPage; // Field untuk menyimpan instance ZipPage

    // KONSTRUKTOR DENGAN PARAMETER TAMBAHAN ZipPage
    public DownloadedPage(CardLayout cardLayout, JPanel parent, ZipPage zipPage) {
        setLayout(new BorderLayout());

        this.zipPage = zipPage; // Simpan instance ZipPage

        JLabel title = new JLabel("📂 Daftar File yang Sudah Diunduh");
        title.setFont(new Font("Arial", Font.BOLD, 16));
        add(title, BorderLayout.NORTH);

        model = new DefaultListModel<>();
        JList<String> list = new JList<>(model);
        
        // Tambahkan fitur klik ganda untuk membuka file
        list.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent evt) {
                JList list = (JList)evt.getSource();
                if (evt.getClickCount() == 2) { // Mendeteksi klik ganda
                    int index = list.locationToIndex(evt.getPoint());
                    if (index >= 0) {
                        String fileName = model.getElementAt(index);
                        // Hindari mencoba membuka pesan "Belum ada file..."
                        if (!fileName.contains("(Belum ada file")) { 
                            openFile(fileName);
                        }
                    }
                }
            }
        });
        
        JScrollPane scrollPane = new JScrollPane(list);
        add(scrollPane, BorderLayout.CENTER);

        JButton refresh = new JButton("🔄 Refresh");
        refresh.addActionListener(e -> loadFiles());
        
        // Panggil refreshContent() di ZipPage sebelum pindah halaman
        JButton toZipPage = new JButton("➡ Pergi ke Halaman ZIP");
        toZipPage.addActionListener(e -> {
            this.zipPage.refreshContent(); // Memuat ulang daftar file di ZipPage
            cardLayout.show(parent, "ZipPage");
        });
        
        JButton toDownload = new JButton("⬅ Kembali ke Download Page");
        toDownload.addActionListener(e -> cardLayout.show(parent, "DownloadPage"));

        JPanel bottom = new JPanel();
        bottom.add(refresh);
        bottom.add(toZipPage);
        bottom.add(toDownload);

        add(bottom, BorderLayout.SOUTH);

        // load pertama kali
        loadFiles();
    }

    /**
     * Metode untuk membuka file menggunakan aplikasi bawaan sistem (Desktop API).
     */
    private void openFile(String fileName) {
        try {
            File file = new File(DOWNLOAD_DIR + File.separator + fileName);
            // Cek apakah Desktop API didukung dan file ada
            if (file.exists() && Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(file);
            } else {
                JOptionPane.showMessageDialog(this, 
                    "Tidak dapat membuka file. Fitur Desktop tidak didukung atau file tidak ada.", 
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, 
                "Gagal membuka file: " + e.getMessage(), 
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Metode untuk memuat ulang daftar file dari direktori 'downloads'.
     */
    private void loadFiles() {
        model.clear();
        File dir = new File(DOWNLOAD_DIR);
        if (!dir.exists()) dir.mkdirs();

        File[] files = dir.listFiles();
        if (files == null || files.length == 0) {
            model.addElement("(Belum ada file yang diunduh)");
        } else {
            for (File file : files) {
                // Hanya tambahkan file, abaikan direktori (opsional)
                if(file.isFile()) { 
                    model.addElement(file.getName());
                }
            }
        }
    }
}