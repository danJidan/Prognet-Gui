// util/Downloader.java

package util;

import java.io.*;
import java.net.*;
import javax.swing.*;

public class Downloader {

    public static void downloadFile(String fileURL, String saveDir, JProgressBar progressBar, JButton button) {
        // 1. Tampilkan persentase di progress bar
        progressBar.setStringPainted(true);
        progressBar.setValue(0);
        button.setEnabled(false); // Menonaktifkan tombol saat download

        SwingWorker<Void, Integer> worker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() throws Exception {
                URL url = new URL(fileURL);
                HttpURLConnection httpConn = (HttpURLConnection) url.openConnection();
                int responseCode = httpConn.getResponseCode();

                if (responseCode == HttpURLConnection.HTTP_OK) {
                    String fileName = "";
                    String disposition = httpConn.getHeaderField("Content-Disposition");
                    String contentType = httpConn.getContentType();
                    // 2. Menggunakan 'long' untuk contentLength agar aman dari overflow
                    long contentLength = httpConn.getContentLengthLong(); 

                    if (disposition != null && disposition.contains("filename=")) {
                        // Perbaikan regex untuk membersihkan filename yang lebih baik
                        fileName = disposition.split("filename=")[1].replace("\"", "").trim();
                    } else {
                        fileName = fileURL.substring(fileURL.lastIndexOf("/") + 1);
                    }

                    // Menghapus query string jika ada
                    if (fileName.contains("?")) {
                         fileName = fileName.substring(0, fileName.indexOf("?"));
                    }

                    InputStream inputStream = httpConn.getInputStream();
                    String saveFilePath = saveDir + File.separator + fileName;

                    FileOutputStream outputStream = new FileOutputStream(saveFilePath);

                    byte[] buffer = new byte[4096];
                    long totalRead = 0;
                    int bytesRead = -1;
                    while ((bytesRead = inputStream.read(buffer)) != -1) {
                        outputStream.write(buffer, 0, bytesRead);
                        totalRead += bytesRead;
                        // 3. Pastikan contentLength > 0 sebelum menghitung persentase
                        if (contentLength > 0) {
                            int progress = (int) (totalRead * 100 / contentLength);
                            publish(progress);
                        } else {
                            // Jika ukuran tidak diketahui, set ke -1 atau gunakan indeterminate
                            publish(-1); 
                        }
                        
                    }

                    outputStream.close();
                    inputStream.close();
                }
                httpConn.disconnect();
                return null;
            }

            @Override
            protected void process(java.util.List<Integer> chunks) {
                int progress = chunks.get(chunks.size() - 1);
                if (progress == -1) {
                    // Jika ukuran tidak diketahui
                    progressBar.setIndeterminate(true);
                    progressBar.setString("Mengunduh...");
                } else {
                    progressBar.setIndeterminate(false);
                    progressBar.setValue(progress);
                }
            }

            @Override
            protected void done() {
                // Mengatur ulang tampilan setelah selesai
                button.setText("Lihat File");
                button.setEnabled(true);
                progressBar.setValue(100);
                progressBar.setString("100% Selesai");
                JOptionPane.showMessageDialog(null, "Download selesai!");
            }
        };
        worker.execute();
    }
}