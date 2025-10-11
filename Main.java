// Main.java (Modifikasi)

import gui.DownloadPage;
import gui.DownloadedPage;
import gui.ZipPage;
import java.awt.*;
import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("File Manager Downloader & Compressor 📂");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(850, 600); // Ukuran sedikit diperbesar

            CardLayout cardLayout = new CardLayout();
            JPanel mainPanel = new JPanel(cardLayout);
            
            // Inisialisasi halaman
            ZipPage zipPage = new ZipPage(cardLayout, mainPanel); 
            DownloadedPage downloadedPage = new DownloadedPage(cardLayout, mainPanel, zipPage); 
            DownloadPage downloadPage = new DownloadPage(cardLayout, mainPanel, downloadedPage); // Kirim DownloadedPage

            mainPanel.add(downloadPage, "DownloadPage");
            mainPanel.add(downloadedPage, "DownloadedPage");
            mainPanel.add(zipPage, "ZipPage");

            frame.add(mainPanel);
            frame.setLocationRelativeTo(null); // Posisikan di tengah
            frame.setVisible(true);
        });
    }
}