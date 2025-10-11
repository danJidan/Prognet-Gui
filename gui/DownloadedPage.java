package gui;

import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.io.IOException;
import javax.swing.*;

public class DownloadedPage extends JPanel {

    private DefaultListModel<String> model;
    private final String DOWNLOAD_DIR = "downloads";
    private ZipPage zipPage;

    public DownloadedPage(CardLayout cardLayout, JPanel parent, ZipPage zipPage) {
        this.zipPage = zipPage;
        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(240, 240, 240));

        JLabel title = new JLabel("📂 Daftar File yang Sudah Diunduh");
        title.setFont(new Font("Arial", Font.BOLD, 18));
        add(title, BorderLayout.NORTH);

        model = new DefaultListModel<>();
        JList<String> list = new JList<>(model);
        list.setBackground(Color.WHITE);
        list.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent evt) {
                if (evt.getClickCount() == 2) {
                    int index = list.locationToIndex(evt.getPoint());
                    if (index >= 0) openFile(model.get(index));
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(list);
        add(scrollPane, BorderLayout.CENTER);

        JButton refresh = new JButton("🔄 Refresh");
        refresh.addActionListener(e -> loadFiles());
        JButton toZip = new JButton("➡ Kompres File");
        toZip.addActionListener(e -> {
            zipPage.refreshContent();
            cardLayout.show(parent, "ZipPage");
        });
        JButton back = new JButton("⬅ Kembali");
        back.addActionListener(e -> cardLayout.show(parent, "DownloadPage"));

        JPanel bottom = new JPanel();
        bottom.add(refresh);
        bottom.add(toZip);
        bottom.add(back);
        add(bottom, BorderLayout.SOUTH);

        loadFiles();
    }

    private void openFile(String fileName) {
        File file = new File(DOWNLOAD_DIR, fileName);
        if (!file.exists()) {
            JOptionPane.showMessageDialog(this, "File tidak ditemukan!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (!Desktop.isDesktopSupported()) {
            JOptionPane.showMessageDialog(this, "Fitur membuka file tidak didukung.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        try {
            Desktop.getDesktop().open(file);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Gagal membuka file: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void loadFiles() {
        model.clear();
        File dir = new File(DOWNLOAD_DIR);
        if (!dir.exists()) dir.mkdirs();

        File[] files = dir.listFiles();
        if (files == null || files.length == 0) {
            model.addElement("(Belum ada file)");
        } else {
            for (File f : files) {
                if (f.isFile()) model.addElement(f.getName());
            }
        }
    }
}
