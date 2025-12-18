package com.example.nova_scan_akash_tech1;

import android.content.Context;
import android.os.Build;
import android.os.Environment;
import android.widget.Toast;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class StorageManager {

    private Context context;

    public StorageManager(Context context) {
        this.context = context;
    }

    public boolean hasStoragePermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return context.checkSelfPermission(android.Manifest.permission.READ_MEDIA_IMAGES)
                    == android.content.pm.PackageManager.PERMISSION_GRANTED;
        } else {
            return context.checkSelfPermission(android.Manifest.permission.WRITE_EXTERNAL_STORAGE)
                    == android.content.pm.PackageManager.PERMISSION_GRANTED;
        }
    }

    // Get PDF directory
    public File getPdfDirectory() {
        File pdfDir = new File(context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS),
                "NovaScan_PDFs");

        if (!pdfDir.exists()) {
            if (!pdfDir.mkdirs()) {
                // Fallback to internal storage
                pdfDir = new File(context.getFilesDir(), "NovaScan_PDFs");
                pdfDir.mkdirs();
            }
        }

        return pdfDir;
    }

    // Get Images directory
    public File getImagesDirectory() {
        File imagesDir = context.getExternalFilesDir(Environment.DIRECTORY_PICTURES);

        if (imagesDir == null || !imagesDir.exists()) {
            imagesDir = new File(context.getFilesDir(), "Images");
            imagesDir.mkdirs();
        }

        return imagesDir;
    }

    // Generate professional PDF name
    public String generatePdfName(String customName) {
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault())
                .format(new Date());

        if (customName != null && !customName.trim().isEmpty()) {
            if (!customName.toLowerCase().endsWith(".pdf")) {
                customName = customName + ".pdf";
            }
            return customName;
        }

        return "Document_" + timeStamp + ".pdf";
    }

    // Save PDF file
    public File savePdfFile(byte[] pdfData, String fileName) throws IOException {
        File pdfDir = getPdfDirectory();
        File pdfFile = new File(pdfDir, fileName);

        FileOutputStream fos = new FileOutputStream(pdfFile);
        fos.write(pdfData);
        fos.close();

        return pdfFile;
    }

    // Save Image file
    public File saveImageFile(byte[] imageData, String fileName) throws IOException {
        File imagesDir = getImagesDirectory();
        File imageFile = new File(imagesDir, fileName);

        FileOutputStream fos = new FileOutputStream(imageFile);
        fos.write(imageData);
        fos.close();

        return imageFile;
    }

    // Get saved PDFs
    public File[] getSavedPdfs() {
        File pdfDir = getPdfDirectory();
        if (pdfDir.exists()) {
            return pdfDir.listFiles((dir, name) -> name.toLowerCase().endsWith(".pdf"));
        }
        return new File[0];
    }

    // Clear all files
    public void clearAllFiles() {
        File pdfDir = getPdfDirectory();
        File imagesDir = getImagesDirectory();

        deleteDirectory(pdfDir);
        deleteDirectory(imagesDir);
    }

    private void deleteDirectory(File directory) {
        if (directory != null && directory.exists()) {
            File[] files = directory.listFiles();
            if (files != null) {
                for (File file : files) {
                    file.delete();
                }
            }
        }
    }

    // Get available storage
    public String getAvailableStorageInfo() {
        File path = Environment.getDataDirectory();
        android.os.StatFs stat = new android.os.StatFs(path.getPath());
        long blockSize = stat.getBlockSizeLong();
        long availableBlocks = stat.getAvailableBlocksLong();
        long availableBytes = availableBlocks * blockSize;

        double availableMB = availableBytes / (1024.0 * 1024.0);
        double availableGB = availableMB / 1024.0;

        if (availableGB >= 1) {
            return String.format("%.2f GB", availableGB);
        } else {
            return String.format("%.2f MB", availableMB);
        }
    }

    public void showStorageToast() {
        String info = getAvailableStorageInfo();
        Toast.makeText(context, "Storage available: " + info, Toast.LENGTH_SHORT).show();
    }
}