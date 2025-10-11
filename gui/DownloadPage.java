package gui;

import java.awt.*;
import java.io.File;
import java.net.URL;
import javax.swing.*;
import util.Downloader;

public class DownloadPage extends JPanel {

    private JTextField fileNameInput;
    private JTextField urlInput;
    private JProgressBar customProgressBar;
    private JButton customDownloadButton;
    private DownloadedPage downloadedPage;

    public DownloadPage(CardLayout cardLayout, JPanel parent, DownloadedPage downloadedPage) {
        this.downloadedPage = downloadedPage;
        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(245, 245, 250));

        // Panel Input Dinamis
        JPanel customPanel = new JPanel(new GridBagLayout());
        customPanel.setBackground(new Color(235, 245, 255));
        customPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(90, 140, 255), 2),
                "📥 Download",
                0, 0, new Font("Arial", Font.BOLD, 14),
                new Color(40, 90, 200)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 10, 5, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        fileNameInput = new JTextField("contoh_file.pdf", 20);
        urlInput = new JTextField("https://www.example.com/file.pdf", 30);
        customDownloadButton = new JButton("Download");
        customProgressBar = new JProgressBar();
        customProgressBar.setPreferredSize(new Dimension(200, 20));
        customProgressBar.setForeground(new Color(0, 150, 0));

        customDownloadButton.setBackground(new Color(70, 150, 255));
        customDownloadButton.setForeground(Color.WHITE);
        customDownloadButton.addActionListener(e -> handleCustomDownload());

        gbc.gridx = 0; gbc.gridy = 0; customPanel.add(new JLabel("Nama File:"), gbc);
        gbc.gridx = 1; customPanel.add(fileNameInput, gbc);
        gbc.gridx = 0; gbc.gridy = 1; customPanel.add(new JLabel("URL File:"), gbc);
        gbc.gridx = 1; customPanel.add(urlInput, gbc);
        gbc.gridx = 2; gbc.gridy = 0; gbc.gridheight = 2;
        customPanel.add(customDownloadButton, gbc);
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 3;
        customPanel.add(customProgressBar, gbc);

        // Panel Daftar File Contoh
        String[][] files = {
                {"Sample PDF", "https://www.w3.org/WAI/ER/tests/xhtml/testfiles/resources/pdf/dummy.pdf"},
                {"Contoh Gambar", "https://upload.wikimedia.org/wikipedia/commons/3/3f/JPEG_example_flower.jpg"},
                {"Contoh Audio 1", "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-4.mp3"}
        };

        JPanel listPanel = new JPanel();
        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
        listPanel.setBorder(BorderFactory.createTitledBorder("📁 File Contoh"));

        for (String[] file : files) {
            JPanel item = new JPanel(new GridBagLayout());
            item.setBackground(Color.WHITE);
            GridBagConstraints c = new GridBagConstraints();
            c.insets = new Insets(5, 10, 5, 10);

            JLabel name = new JLabel(file[0]);
            name.setFont(new Font("Arial", Font.BOLD, 12));
            JButton btn = new JButton("Download");
            btn.setBackground(new Color(150, 220, 150));
            JProgressBar bar = new JProgressBar();
            bar.setPreferredSize(new Dimension(180, 20));

            btn.addActionListener(e -> {
                if (btn.getText().equals("Lihat File")) {
                    downloadedPage.loadFiles();
                    cardLayout.show(parent, "DownloadedPage");
                } else {
                    File dir = new File("downloads");
                    dir.mkdirs();
                    Downloader.downloadFile(file[1], "downloads", bar, btn, null);
                }
            });

            c.gridx = 0; c.gridy = 0; c.weightx = 0.5; item.add(name, c);
            c.gridx = 1; c.weightx = 0.1; item.add(btn, c);
            c.gridx = 2; c.weightx = 0.4; item.add(bar, c);
            listPanel.add(item);
        }

        JScrollPane scrollPane = new JScrollPane(listPanel);
        add(customPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        JButton toDownloads = new JButton("➡ Lihat File Downloaded");
        toDownloads.setBackground(new Color(255, 120, 100));
        toDownloads.setForeground(Color.WHITE);
        toDownloads.addActionListener(e -> {
            downloadedPage.loadFiles();
            cardLayout.show(parent, "DownloadedPage");
        });
        add(toDownloads, BorderLayout.SOUTH);
    }

    private void handleCustomDownload() {
        String url = urlInput.getText().trim();
        String fileName = fileNameInput.getText().trim();

        if (url.isEmpty() || fileName.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nama file dan URL wajib diisi!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            new URL(url);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "URL tidak valid!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        File dir = new File("downloads");
        dir.mkdirs();
        Downloader.downloadFile(url, "downloads", customProgressBar, customDownloadButton, fileName);
    }
}
