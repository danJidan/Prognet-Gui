package util;

import java.io.*;
import java.net.*;
import javax.swing.*;

/**
 * Downloader dengan dukungan nama file custom, progress bar, dan validasi URL.
 */
public class Downloader {

    public static void downloadFile(String fileURL, String saveDir, JProgressBar progressBar, JButton button, String fileNameOverride) {
        String originalButtonText = button.getText();

        progressBar.setStringPainted(true);
        progressBar.setValue(0);
        button.setEnabled(false);
        button.setText("Mengunduh...");

        SwingWorker<Void, Integer> worker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() throws Exception {
                try {
                    URL url = new URL(fileURL);
                    HttpURLConnection httpConn = (HttpURLConnection) url.openConnection();
                    int responseCode = httpConn.getResponseCode();

                    if (responseCode != HttpURLConnection.HTTP_OK) {
                        throw new IOException("Server mengembalikan kode respons: " + responseCode);
                    }

                    String fileName;
                    if (fileNameOverride != null && !fileNameOverride.trim().isEmpty()) {
                        fileName = fileNameOverride;
                    } else {
                        String disposition = httpConn.getHeaderField("Content-Disposition");
                        if (disposition != null && disposition.contains("filename=")) {
                            fileName = disposition.split("filename=")[1].replace("\"", "").trim();
                        } else {
                            fileName = fileURL.substring(fileURL.lastIndexOf("/") + 1);
                        }
                    }

                    if (fileName.contains("?")) {
                        fileName = fileName.substring(0, fileName.indexOf("?"));
                    }

                    long contentLength = httpConn.getContentLengthLong();
                    InputStream inputStream = httpConn.getInputStream();

                    // Buat folder penyimpanan jika belum ada
                    File dir = new File(saveDir);
                    if (!dir.exists()) dir.mkdirs();

                    File saveFile = new File(saveDir, fileName);
                    int i = 1;
                    String baseName = fileName.contains(".") ? fileName.substring(0, fileName.lastIndexOf(".")) : fileName;
                    String extension = fileName.contains(".") ? fileName.substring(fileName.lastIndexOf(".")) : "";

                    while (saveFile.exists()) {
                        saveFile = new File(saveDir, baseName + "(" + i++ + ")" + extension);
                    }

                    try (FileOutputStream outputStream = new FileOutputStream(saveFile)) {
                        byte[] buffer = new byte[4096];
                        long totalRead = 0;
                        int bytesRead;

                        while ((bytesRead = inputStream.read(buffer)) != -1) {
                            outputStream.write(buffer, 0, bytesRead);
                            totalRead += bytesRead;

                            if (contentLength > 0) {
                                int progress = (int) (totalRead * 100 / contentLength);
                                publish(progress);
                            } else {
                                publish(-1);
                            }
                        }
                    }

                    inputStream.close();
                    httpConn.disconnect();

                } catch (Exception e) {
                    JOptionPane.showMessageDialog(null, "❌ Gagal mengunduh file: " + e.getMessage(),
                            "Error", JOptionPane.ERROR_MESSAGE);
                }
                return null;
            }

            @Override
            protected void process(java.util.List<Integer> chunks) {
                int progress = chunks.get(chunks.size() - 1);
                if (progress == -1) {
                    progressBar.setIndeterminate(true);
                    progressBar.setString("Mengunduh...");
                } else {
                    progressBar.setIndeterminate(false);
                    progressBar.setValue(progress);
                    progressBar.setString(progress + "%");
                }
            }

            @Override
            protected void done() {
                button.setEnabled(true);
                button.setText(originalButtonText.contains("Download") ? "Lihat File" : originalButtonText);
                progressBar.setIndeterminate(false);
                progressBar.setValue(100);
                progressBar.setString("100% Selesai ✅");
                JOptionPane.showMessageDialog(null, "✅ Download selesai!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
            }
        };

        worker.execute();
    }
}
