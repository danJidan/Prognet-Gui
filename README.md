# Java File Downloader & Zipper

## Overview

Aplikasi ini memiliki tiga fungsi utama:

1. **Mengunduh file** dari internet berdasarkan URL yang dimasukkan pengguna dan URL static tersedia.
2. **Menampilkan file** yang sudah diunduh pada halaman khusus.
3. **Mengompres file** hasil unduhan ke format `.zip`.

Menggunakan `CardLayout`, agar seperti navigasi tab di aplikasi desktop.

---

## Struktur Direktori

```
/src
 ├── gui/
 │   ├── DownloadPage.java      → Tampilan utama untuk mengunduh file
 │   ├── DownloadedPage.java    → Menampilkan file hasil unduhan
 │   ├── ZipPage.java           → Menyediakan fitur kompres file ke ZIP
 │
 ├── util/
 │   ├── Downloader.java        → Logika proses download
 │   ├── Zipper.java            → Logika proses kompresi ZIP
 │
 └── Main.java                  → Entry point program
```

---

## Cara Menjalankan

1. Pastikan **JDK 17 atau lebih baru** sudah terinstal.
2. Kompilasi semua file:

   ```bash
   javac -d bin src/**/*.java
   ```
3. Jalankan program:

   ```bash
   java -cp bin Main
   ```

---

## Potongan Kode

### 🧠 Main.java

```java
ublic class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
        .
        .
        .
        mainPanel.add(downloadPage, "DownloadPage");
        mainPanel.add(downloadedPage, "DownloadedPage");
        mainPanel.add(zipPage, "ZipPage");
        frame.add(mainPanel);
        frame.setLocationRelativeTo(null); // Posisikan di tengah
        frame.setVisible(true);
       });
   }
}
```

**Penjelasan:**

* `SwingUtilities.invokeLater()` memastikan GUI dijalankan di thread khusus untuk event Swing.
* `mainPanel` adalah JFrame utama yang menampung tiga halaman (DownloadPage, DownloadedPage, dan ZipPage) menggunakan `CardLayout`.

---

### Downloader.java

```java
public class Downloader {
    public static void downloadFile(String fileURL, String saveDir, JProgressBar progressBar, JButton button, String fileNameOverride) {
        String originalButtonText = button.getText();
        ....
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
    }
}
```

**Penjelasan:**

* Membaca data per 4KB (buffer 1024 byte) untuk efisiensi memori.
* Menulis data ke file lokal hingga selesai.
* `try-with-resources` memastikan stream otomatis tertutup meskipun terjadi error.

---

### 📦 Zipper.java

```java
public class Zipper {

    public static void createZip(File[] files, File outputZip) throws IOException {
        try (FileOutputStream fos = new FileOutputStream(outputZip);
             ZipOutputStream zos = new ZipOutputStream(fos)) {

            for (File file : files) {
                if (!file.exists() || !file.isFile()) continue;

                try (FileInputStream fis = new FileInputStream(file)) {
                    ZipEntry entry = new ZipEntry(file.getName());
                    zos.putNextEntry(entry);

                    byte[] buffer = new byte[4096];
                    int len;
                    while ((len = fis.read(buffer)) > 0) {
                        zos.write(buffer, 0, len);
                    }
                } catch (IOException e) {
                    System.err.println("⚠️ Gagal menambahkan file ke ZIP: " + file.getName());
                }
            }
        }
    }
}
```

**Penjelasan:**

* Membuat `ZipOutputStream` yang menulis file ZIP baru.
* Setiap file dimasukkan sebagai `ZipEntry`.
* Data dibaca dari file sumber lalu ditulis ke dalam ZIP.
* Setelah semua file selesai, `ZipOutputStream` otomatis ditutup.

---

## 💾 Hasil Run (Contoh Tampilan)

📄 Download Page:
----------------------------------
<img width="1046" height="742" alt="image" src="https://github.com/user-attachments/assets/7525545f-1654-449f-a98c-131dba93ca98" />


📂 Downloaded Page:
----------------------------------
<img width="1046" height="742" alt="image" src="https://github.com/user-attachments/assets/50ce34a8-a89a-4f88-b3ce-a96967dd1820" />

🗜️ Zip Page:
----------------------------------
<img width="1046" height="742" alt="image" src="https://github.com/user-attachments/assets/12347148-f6ab-4d83-b7bf-e790d74cf58e" />

---

### 🔹 Alur Program

1. **Main.java** – Membuka jendela utama (MainFrame).
2. **DownloadPage.java** – Menangani proses input URL & unduhan.
3. **DownloadedPage.java** – Menampilkan hasil unduhan.
4. **ZipPage.java** – Melakukan kompresi ke ZIP.

