package gui;

import java.awt.*;
import java.io.File;
import java.util.ArrayList;
import javax.swing.*;
import util.Zipper;

public class ZipPage extends JPanel {

    private JPanel filePanel;
    private ArrayList<JCheckBox> checkBoxes;

    public ZipPage(CardLayout cardLayout, JPanel parent) {
        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(245, 245, 245));

        JLabel title = new JLabel("🗜️ Pilih File untuk Dijadikan ZIP");
        title.setFont(new Font("Arial", Font.BOLD, 18));
        add(title, BorderLayout.NORTH);

        filePanel = new JPanel();
        filePanel.setLayout(new BoxLayout(filePanel, BoxLayout.Y_AXIS));
        checkBoxes = new ArrayList<>();
        refreshContent();

        JScrollPane scrollPane = new JScrollPane(filePanel);
        add(scrollPane, BorderLayout.CENTER);

        JButton createZip = new JButton("🧩 Buat ZIP");
        createZip.addActionListener(e -> createZipAction());
        JButton back = new JButton("⬅ Kembali");
        back.addActionListener(e -> cardLayout.show(parent, "DownloadedPage"));

        JPanel bottom = new JPanel();
        bottom.add(createZip);
        bottom.add(back);
        add(bottom, BorderLayout.SOUTH);
    }

    private void createZipAction() {
        ArrayList<File> selected = new ArrayList<>();
        for (JCheckBox box : checkBoxes)
            if (box.isSelected()) selected.add(new File("downloads/" + box.getText()));

        if (selected.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Pilih minimal satu file!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String zipName = JOptionPane.showInputDialog(this, "Nama file ZIP (tanpa .zip):");
        if (zipName == null || zipName.trim().isEmpty()) return;

        File zipDir = new File("zipped");
        zipDir.mkdirs();
        File output = new File(zipDir, zipName.replaceAll("[^a-zA-Z0-9_\\-]", "_") + ".zip");

        if (output.exists()) {
            int confirm = JOptionPane.showConfirmDialog(this, "File ZIP sudah ada. Timpa?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
            if (confirm != JOptionPane.YES_OPTION) return;
        }

        try {
            Zipper.createZip(selected.toArray(new File[0]), output);
            JOptionPane.showMessageDialog(this, "ZIP berhasil dibuat di:\n" + output.getAbsolutePath());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal membuat ZIP: " + ex.getMessage());
        }
    }

    public void refreshContent() {
        filePanel.removeAll();
        checkBoxes.clear();

        File dir = new File("downloads");
        if (!dir.exists()) dir.mkdirs();

        File[] files = dir.listFiles();
        if (files != null && files.length > 0) {
            for (File f : files) {
                if (f.isFile()) {
                    JCheckBox cb = new JCheckBox(f.getName());
                    checkBoxes.add(cb);
                    filePanel.add(cb);
                }
            }
        } else {
            filePanel.add(new JLabel("(Belum ada file yang dapat di-zip)"));
        }

        filePanel.revalidate();
        filePanel.repaint();
    }
}
