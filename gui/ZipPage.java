package gui;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import util.Zipper;
import java.util.ArrayList;

public class ZipPage extends JPanel {

    private JPanel filePanel;
    private ArrayList<JCheckBox> checkBoxes;
    
    public ZipPage(CardLayout cardLayout, JPanel parent) {
        setLayout(new BorderLayout());

        JLabel title = new JLabel("🗜️ Pilih File untuk Dijadikan ZIP");
        title.setFont(new Font("Arial", Font.BOLD, 16));
        add(title, BorderLayout.NORTH);

        filePanel = new JPanel();
        filePanel.setLayout(new BoxLayout(filePanel, BoxLayout.Y_AXIS));
        checkBoxes = new ArrayList<>();

        refreshContent(); 

        JScrollPane scrollPane = new JScrollPane(filePanel);
        add(scrollPane, BorderLayout.CENTER);

        JButton createZip = new JButton("🧩 Buat ZIP");
        createZip.addActionListener(e -> {
            ArrayList<File> selected = new ArrayList<>();
            for (JCheckBox box : checkBoxes) {
                if (box.isSelected()) {
                    selected.add(new File("downloads/" + box.getText()));
                }
            }

            if (selected.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Pilih minimal satu file untuk di-zip!");
                return;
            }

            // 1. MEMINTA NAMA FILE ZIP DARI PENGGUNA
            String zipName = JOptionPane.showInputDialog(this, "Masukkan Nama File ZIP (tanpa .zip):", "Nama ZIP", JOptionPane.QUESTION_MESSAGE);

            // Cek jika pengguna membatalkan atau memasukkan nama kosong
            if (zipName == null || zipName.trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Pembuatan ZIP dibatalkan atau nama tidak valid.", "Dibatalkan", JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            // 2. Bersihkan nama file dan tambahkan ekstensi .zip
            String safeZipName = zipName.replaceAll("[^a-zA-Z0-9\\s_\\-]", "_").trim() + ".zip";

            File zipDir = new File("zipped");
            zipDir.mkdirs();

            // 3. Gunakan nama yang dimasukkan pengguna
            File outputZip = new File(zipDir, safeZipName);

            try {
                Zipper.createZip(selected.toArray(new File[0]), outputZip);
                JOptionPane.showMessageDialog(this, 
                    "ZIP berhasil dibuat!\nLokasi: " + outputZip.getAbsolutePath());
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Gagal membuat ZIP: " + ex.getMessage());
            }
        });

        JButton back = new JButton("⬅ Kembali");
        back.addActionListener(e -> cardLayout.show(parent, "DownloadedPage")); 

        JPanel bottom = new JPanel();
        bottom.add(createZip);
        bottom.add(back);
        add(bottom, BorderLayout.SOUTH);
    }

    public void refreshContent() {
        filePanel.removeAll();
        checkBoxes.clear();

        File dir = new File("downloads");
        if (!dir.exists()) dir.mkdirs();
        File[] files = dir.listFiles();

        if (files != null && files.length > 0) {
            for (File file : files) {
                if(file.isFile()) { 
                    JCheckBox box = new JCheckBox(file.getName());
                    checkBoxes.add(box);
                    filePanel.add(box);
                }
            }
        } else {
            filePanel.add(new JLabel("(Belum ada file yang bisa di-zip)"));
        }
        
        filePanel.revalidate();
        filePanel.repaint();
    }
}