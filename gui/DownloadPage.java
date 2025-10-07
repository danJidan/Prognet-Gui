package gui;

import javax.swing.*;
import java.awt.*;
import util.Downloader;
import java.io.File;

public class DownloadPage extends JPanel {
    public DownloadPage(CardLayout cardLayout, JPanel parent) {
        setLayout(new BorderLayout());
        
        String[][] files = {
            {"Sample PDF", "https://www.w3.org/WAI/ER/tests/xhtml/testfiles/resources/pdf/dummy.pdf"},
            {"Image Sample", "https://upload.wikimedia.org/wikipedia/commons/3/3f/JPEG_example_flower.jpg"},
            {"Audio1 Example", "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-4.mp3"},
            {"Audio2 Example", "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-5.mp3"}
        };

        JPanel filePanel = new JPanel();
        filePanel.setLayout(new BoxLayout(filePanel, BoxLayout.Y_AXIS));

        for (String[] file : files) {
            JPanel item = new JPanel(new GridBagLayout());
            item.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(2, 5, 2, 5); 

            JLabel name = new JLabel(file[0]);
            name.setFont(new Font("Arial", Font.BOLD, 12));
            JButton btn = new JButton("Download");
            JProgressBar bar = new JProgressBar();
            bar.setPreferredSize(new Dimension(200, 20));

            // PERBAIKAN LOGIKA TOMBOL "LIHAT FILE"
            btn.addActionListener(e -> {
                if (btn.getText().equals("Lihat File")) {
                    // Jika tombol bertuliskan "Lihat File", pindah ke DownloadedPage
                    cardLayout.show(parent, "DownloadedPage");
                } else {
                    // Jika tombol bertuliskan "Download", mulai proses download
                    File dir = new File("downloads");
                    dir.mkdirs();
                    Downloader.downloadFile(file[1], "downloads", bar, btn);
                }
            });

            // Tata letak komponen
            gbc.gridx = 0;
            gbc.gridy = 0;
            gbc.weightx = 0.5;
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.anchor = GridBagConstraints.WEST;
            item.add(name, gbc);

            gbc.gridx = 1;
            gbc.gridy = 0;
            gbc.weightx = 0.0;
            gbc.fill = GridBagConstraints.NONE;
            item.add(btn, gbc);

            gbc.gridx = 2;
            gbc.gridy = 0;
            gbc.weightx = 0.5;
            gbc.fill = GridBagConstraints.HORIZONTAL;
            item.add(bar, gbc);

            filePanel.add(item);
            filePanel.add(Box.createRigidArea(new Dimension(0, 1)));
        }
        
        JScrollPane scrollPane = new JScrollPane(filePanel);
        add(scrollPane, BorderLayout.CENTER);

        JButton toDownloads = new JButton("Lihat File Downloaded");
        toDownloads.addActionListener(e -> cardLayout.show(parent, "DownloadedPage"));
        add(toDownloads, BorderLayout.SOUTH);
    }
}