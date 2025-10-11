package util;

import java.io.*;
import java.util.zip.*;

/**
 * Utilitas kompresi file ke format ZIP.
 */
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
