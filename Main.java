// Main.java (Modifikasi)

import javax.swing.*;
import java.awt.*;
import gui.DownloadPage;
import gui.DownloadedPage;
import gui.ZipPage;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("File Manager Downloader");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(700, 500);

            CardLayout cardLayout = new CardLayout();
            JPanel mainPanel = new JPanel(cardLayout);

            DownloadPage downloadPage = new DownloadPage(cardLayout, mainPanel);
            ZipPage zipPage = new ZipPage(cardLayout, mainPanel); // Inisialisasi ZipPage

            // Kirim instance ZipPage ke DownloadedPage
            DownloadedPage downloadedPage = new DownloadedPage(cardLayout, mainPanel, zipPage); 

            mainPanel.add(downloadPage, "DownloadPage");
            mainPanel.add(downloadedPage, "DownloadedPage");
            mainPanel.add(zipPage, "ZipPage");

            frame.add(mainPanel);
            frame.setVisible(true);
        });
    }
}