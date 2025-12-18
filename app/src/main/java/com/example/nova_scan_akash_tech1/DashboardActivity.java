package com.example.nova_scan_akash_tech1;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.Manifest;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.text.InputType;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class DashboardActivity extends AppCompatActivity {

    private RecyclerView recyclerViewImages;
    private RecyclerView recyclerViewHistory;
    private ImageAdapter imageAdapter;
    private HistoryAdapter historyAdapter;
    private ArrayList<String> selectedImages = new ArrayList<>();
    private ArrayList<String> imageList = new ArrayList<>();
    private ArrayList<PdfItem> pdfHistoryList = new ArrayList<>();

    private TextView tvSelectedCount;
    private Button btnEditImages;
    private TextView tvNoImages;
    private TextView tvNoHistory;
    private LinearLayout historySection;

    // Permissions
    private static final int PERMISSION_REQUEST_CODE = 100;
    private static final int CAMERA_REQUEST_CODE = 200;
    private static final int GALLERY_SELECT_CODE = 300;
    private static final int REQUEST_MANAGE_EXTERNAL_STORAGE = 400;

    // Camera
    private String currentPhotoPath;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        // Initialize all views
        initializeViews();

        // Setup RecyclerViews
        setupRecyclerViewImages();
        setupRecyclerViewHistory();

        // Check and request permissions
        checkAndRequestPermissions();

        // Setup button click listeners
        setupButtonListeners();

        // Load PDF history
        loadPdfHistory();

        // Update UI state
        updateUIState();
    }

    private void initializeViews() {
        recyclerViewImages = findViewById(R.id.recyclerViewImages);
        recyclerViewHistory = findViewById(R.id.recyclerViewHistory);
        tvSelectedCount = findViewById(R.id.tvSelectedCount);
        btnEditImages = findViewById(R.id.btnEditImages);
        tvNoImages = findViewById(R.id.tvNoImages);
        tvNoHistory = findViewById(R.id.tvNoHistory);
        historySection = findViewById(R.id.historySection);
    }

    private void setupRecyclerViewImages() {
        recyclerViewImages.setLayoutManager(new GridLayoutManager(this, 3));

        imageAdapter = new ImageAdapter(imageList, selectedImages, new ImageAdapter.OnImageClickListener() {
            @Override
            public void onImageClick(int position) {
                String imagePath = imageList.get(position);
                if (selectedImages.contains(imagePath)) {
                    selectedImages.remove(imagePath);
                } else {
                    selectedImages.add(imagePath);
                }
                updateUIState();
                imageAdapter.notifyItemChanged(position);
            }

            @Override
            public void onImageLongClick(int position) {
                String imagePath = imageList.get(position);
                Toast.makeText(DashboardActivity.this,
                        "Preview: " + new File(imagePath).getName(),
                        Toast.LENGTH_SHORT).show();
            }
        });

        recyclerViewImages.setAdapter(imageAdapter);
        updateEmptyState();
    }

    private void setupRecyclerViewHistory() {
        recyclerViewHistory.setLayoutManager(new GridLayoutManager(this, 2));

        historyAdapter = new HistoryAdapter(pdfHistoryList, new HistoryAdapter.OnHistoryClickListener() {
            @Override
            public void onHistoryClick(int position) {
                if (position >= 0 && position < pdfHistoryList.size()) {
                    PdfItem pdfItem = pdfHistoryList.get(position);
                    openPdfFile(pdfItem.getFilePath());
                }
            }

            @Override
            public void onHistoryShareClick(int position) {
                if (position >= 0 && position < pdfHistoryList.size()) {
                    PdfItem pdfItem = pdfHistoryList.get(position);
                    sharePdfFile(pdfItem.getFilePath());
                }
            }

            @Override
            public void onHistoryDeleteClick(int position) {
                if (position >= 0 && position < pdfHistoryList.size()) {
                    deletePdfFile(position);
                }
            }
        });

        recyclerViewHistory.setAdapter(historyAdapter);
        updateHistoryState();
    }

    private void checkAndRequestPermissions() {
        ArrayList<String> permissionsNeeded = new ArrayList<>();

        if (!hasCameraPermission()) {
            permissionsNeeded.add(Manifest.permission.CAMERA);
        }

        if (!hasStoragePermission()) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                permissionsNeeded.add(Manifest.permission.READ_MEDIA_IMAGES);
            } else {
                permissionsNeeded.add(Manifest.permission.READ_EXTERNAL_STORAGE);
                permissionsNeeded.add(Manifest.permission.WRITE_EXTERNAL_STORAGE);
            }
        }

        if (!permissionsNeeded.isEmpty()) {
            ActivityCompat.requestPermissions(this,
                    permissionsNeeded.toArray(new String[0]),
                    PERMISSION_REQUEST_CODE);
        }
    }

    private boolean hasCameraPermission() {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED;
    }

    private boolean hasStoragePermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return ContextCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_IMAGES)
                    == PackageManager.PERMISSION_GRANTED;
        } else {
            return ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)
                    == PackageManager.PERMISSION_GRANTED
                    && ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE)
                    == PackageManager.PERMISSION_GRANTED;
        }
    }

    private void setupButtonListeners() {
        // Add Images Button
        findViewById(R.id.btnAddImages).setOnClickListener(v -> {
            if (hasStoragePermission()) {
                openGalleryForSelection();
            } else {
                requestStoragePermission();
            }
        });

        // Edit Images Button
        btnEditImages.setOnClickListener(v -> {
            if (selectedImages.isEmpty()) {
                Toast.makeText(this, "Please select images first", Toast.LENGTH_SHORT).show();
                return;
            }

            Intent intent = new Intent(DashboardActivity.this, ImageEditorActivity.class);
            intent.putStringArrayListExtra("selectedImages", new ArrayList<>(selectedImages));
            startActivity(intent);

            selectedImages.clear();
            updateUIState();
            imageAdapter.notifyDataSetChanged();
        });

        // Remove All Button
        findViewById(R.id.btnRemoveAll).setOnClickListener(v -> {
            if (imageList.isEmpty()) {
                Toast.makeText(this, "No images to remove", Toast.LENGTH_SHORT).show();
                return;
            }

            new AlertDialog.Builder(this)
                    .setTitle("Clear All Images")
                    .setMessage("Are you sure you want to remove all images?")
                    .setPositiveButton("Yes", (dialog, which) -> {
                        imageList.clear();
                        selectedImages.clear();
                        imageAdapter.notifyDataSetChanged();
                        updateUIState();
                        updateEmptyState();
                        Toast.makeText(this, "All images removed", Toast.LENGTH_SHORT).show();
                    })
                    .setNegativeButton("No", null)
                    .show();
        });

        // Camera Button
        findViewById(R.id.btnCamera).setOnClickListener(v -> {
            if (hasCameraPermission()) {
                openCamera();
            } else {
                requestCameraPermission();
            }
        });

        // Create PDF Button
        findViewById(R.id.btnCreatePdf).setOnClickListener(v -> {
            if (selectedImages.isEmpty()) {
                Toast.makeText(this, "Please select images to create PDF", Toast.LENGTH_SHORT).show();
                return;
            }
            showSaveLocationDialog();
        });

        // View All History Button
        findViewById(R.id.btnViewAllHistory).setOnClickListener(v -> {
            Intent intent = new Intent(this, PdfHistoryActivity.class);
            startActivity(intent);
        });
    }

    private void showSaveLocationDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Save PDF As");

        // Create custom layout for dialog
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(50, 20, 50, 20);

        // PDF Name input
        final EditText pdfNameInput = new EditText(this);
        String defaultName = "Document_" + new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
        pdfNameInput.setText(defaultName);
        pdfNameInput.setHint("Enter PDF name");
        pdfNameInput.setInputType(InputType.TYPE_CLASS_TEXT);
        pdfNameInput.setMinEms(12);

        // Save location info
        TextView locationText = new TextView(this);
        locationText.setText("Save to: Documents/NovaScan_PDFs/");
        locationText.setTextColor(getResources().getColor(android.R.color.darker_gray));
        locationText.setTextSize(12);

        layout.addView(pdfNameInput);
        layout.addView(locationText);

        builder.setView(layout);

        builder.setPositiveButton("Save", (dialog, which) -> {
            String pdfName = pdfNameInput.getText().toString().trim();
            if (pdfName.isEmpty()) {
                pdfName = defaultName;
            }
            // Ensure .pdf extension
            if (!pdfName.toLowerCase().endsWith(".pdf")) {
                pdfName += ".pdf";
            }
            createPDFFromSelectedImages(pdfName);
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.cancel());

        builder.show();
    }

    private void requestCameraPermission() {
        ActivityCompat.requestPermissions(this,
                new String[]{Manifest.permission.CAMERA},
                CAMERA_REQUEST_CODE);
    }

    private void requestStoragePermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.READ_MEDIA_IMAGES},
                    PERMISSION_REQUEST_CODE);
        } else {
            ActivityCompat.requestPermissions(this,
                    new String[]{
                            Manifest.permission.READ_EXTERNAL_STORAGE,
                            Manifest.permission.WRITE_EXTERNAL_STORAGE
                    },
                    PERMISSION_REQUEST_CODE);
        }
    }

    private void openGalleryForSelection() {
        Intent intent = new Intent(DashboardActivity.this, GalleryActivity.class);
        intent.putExtra("mode", "select");
        startActivityForResult(intent, GALLERY_SELECT_CODE);
    }

    private void openCamera() {
        Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);

        if (takePictureIntent.resolveActivity(getPackageManager()) != null) {
            File photoFile = null;
            try {
                photoFile = createImageFile();
            } catch (IOException ex) {
                Toast.makeText(this, "Error creating file", Toast.LENGTH_SHORT).show();
                return;
            }

            if (photoFile != null) {
                currentPhotoPath = photoFile.getAbsolutePath();
                Uri photoURI = androidx.core.content.FileProvider.getUriForFile(this,
                        getPackageName() + ".provider",
                        photoFile);

                takePictureIntent.putExtra(MediaStore.EXTRA_OUTPUT, photoURI);
                takePictureIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                startActivityForResult(takePictureIntent, CAMERA_REQUEST_CODE);
            }
        } else {
            Toast.makeText(this, "No camera app found", Toast.LENGTH_SHORT).show();
        }
    }

    private File createImageFile() throws IOException {
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
        String imageFileName = "NOVASCAN_" + timeStamp;

        File storageDir = getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        if (!storageDir.exists()) {
            storageDir.mkdirs();
        }

        return File.createTempFile(imageFileName, ".jpg", storageDir);
    }

    private void galleryAddPic() {
        if (currentPhotoPath == null) return;

        Intent mediaScanIntent = new Intent(Intent.ACTION_MEDIA_SCANNER_SCAN_FILE);
        File f = new File(currentPhotoPath);
        Uri contentUri = Uri.fromFile(f);
        mediaScanIntent.setData(contentUri);
        sendBroadcast(mediaScanIntent);
    }

    private void createPDFFromSelectedImages(String pdfFileName) {
        if (selectedImages.isEmpty()) return;

        // Show progress
        Toast.makeText(this, "Creating PDF: " + pdfFileName, Toast.LENGTH_SHORT).show();

        new Thread(() -> {
            try {
                // Create PDF document using Android's built-in PdfDocument
                android.graphics.pdf.PdfDocument document = new android.graphics.pdf.PdfDocument();

                for (String imagePath : selectedImages) {
                    try {
                        // Load image
                        android.graphics.BitmapFactory.Options options = new android.graphics.BitmapFactory.Options();
                        options.inSampleSize = 2; // Reduce memory usage
                        android.graphics.Bitmap bitmap = android.graphics.BitmapFactory.decodeFile(imagePath, options);

                        if (bitmap != null) {
                            // Create page info
                            android.graphics.pdf.PdfDocument.PageInfo pageInfo = new android.graphics.pdf.PdfDocument.PageInfo.Builder(
                                    bitmap.getWidth(),
                                    bitmap.getHeight(),
                                    document.getPages().size() + 1
                            ).create();

                            // Start page
                            android.graphics.pdf.PdfDocument.Page page = document.startPage(pageInfo);

                            // Draw image on page
                            android.graphics.Canvas canvas = page.getCanvas();
                            canvas.drawBitmap(bitmap, 0, 0, null);

                            // Finish page
                            document.finishPage(page);

                            // Recycle bitmap
                            bitmap.recycle();
                        }
                    } catch (Exception e) {
                        Log.e("PDFCreator", "Error adding image to PDF: " + imagePath, e);
                    }
                }

                // Create PDF directory
                File pdfDir = new File(getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS), "NovaScan_PDFs");
                if (!pdfDir.exists()) {
                    pdfDir.mkdirs();
                }

                // Create PDF file
                File pdfFile = new File(pdfDir, pdfFileName);
                FileOutputStream fos = new FileOutputStream(pdfFile);
                document.writeTo(fos);
                document.close();
                fos.close();

                // Update UI on main thread
                runOnUiThread(() -> {
                    // Add to history
                    PdfItem pdfItem = new PdfItem(
                            pdfFileName,
                            pdfFile.getAbsolutePath(),
                            new Date(),
                            pdfFile.length()
                    );
                    pdfHistoryList.add(0, pdfItem);
                    historyAdapter.notifyItemInserted(0);
                    updateHistoryState();

                    // Show success message
                    String successMsg = "PDF created successfully!\n" +
                            "Saved as: " + pdfFileName +
                            "\nSize: " + formatFileSize(pdfFile.length());
                    Toast.makeText(DashboardActivity.this, successMsg, Toast.LENGTH_LONG).show();

                    // Clear selection
                    selectedImages.clear();
                    updateUIState();
                    imageAdapter.notifyDataSetChanged();

                    // Open PDF immediately
                    openPdfFile(pdfFile.getAbsolutePath());
                });

            } catch (Exception e) {
                runOnUiThread(() -> {
                    Toast.makeText(DashboardActivity.this, "Error creating PDF: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    e.printStackTrace();
                });
            }
        }).start();
    }

    private String formatFileSize(long size) {
        if (size <= 0) return "0 B";
        final String[] units = new String[]{"B", "KB", "MB", "GB"};
        int digitGroups = (int) (Math.log10(size) / Math.log10(1024));
        return String.format(Locale.getDefault(), "%.1f %s",
                size / Math.pow(1024, digitGroups), units[digitGroups]);
    }

    private void openPdfFile(String filePath) {
        File file = new File(filePath);
        if (file.exists()) {
            try {
                // Use FileProvider for secure file sharing
                Uri uri = androidx.core.content.FileProvider.getUriForFile(
                        this,
                        getPackageName() + ".provider",
                        file
                );

                Intent intent = new Intent(Intent.ACTION_VIEW);
                intent.setDataAndType(uri, "application/pdf");
                intent.setFlags(Intent.FLAG_ACTIVITY_NO_HISTORY);
                intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

                if (intent.resolveActivity(getPackageManager()) != null) {
                    startActivity(intent);
                } else {
                    // No PDF viewer, suggest downloading one
                    showNoPdfViewerDialog();
                }
            } catch (Exception e) {
                Toast.makeText(this, "Cannot open PDF", Toast.LENGTH_SHORT).show();
                e.printStackTrace();
            }
        } else {
            Toast.makeText(this, "PDF file not found", Toast.LENGTH_SHORT).show();
        }
    }

    private void showNoPdfViewerDialog() {
        new AlertDialog.Builder(this)
                .setTitle("No PDF Viewer")
                .setMessage("No PDF viewer app found on your device. Would you like to download one from Play Store?")
                .setPositiveButton("Download", (dialog, which) -> {
                    openPlayStoreForPdfViewer();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void openPlayStoreForPdfViewer() {
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setData(Uri.parse("market://details?id=com.adobe.reader"));
            startActivity(intent);
        } catch (Exception e) {
            // Fallback to web
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setData(Uri.parse("https://play.google.com/store/apps/details?id=com.adobe.reader"));
            startActivity(intent);
        }
    }

    private void sharePdfFile(String filePath) {
        File file = new File(filePath);
        if (file.exists()) {
            try {
                // Use FileProvider for secure sharing
                Uri uri = androidx.core.content.FileProvider.getUriForFile(
                        this,
                        getPackageName() + ".provider",
                        file
                );

                Intent shareIntent = new Intent(Intent.ACTION_SEND);
                shareIntent.setType("application/pdf");
                shareIntent.putExtra(Intent.EXTRA_STREAM, uri);
                shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                startActivity(Intent.createChooser(shareIntent, "Share PDF via"));
            } catch (Exception e) {
                Toast.makeText(this, "Cannot share PDF", Toast.LENGTH_SHORT).show();
                e.printStackTrace();
            }
        }
    }

    private void deletePdfFile(int position) {
        if (position >= 0 && position < pdfHistoryList.size()) {
            PdfItem pdfItem = pdfHistoryList.get(position);
            File file = new File(pdfItem.getFilePath());

            // Confirm deletion
            new AlertDialog.Builder(this)
                    .setTitle("Delete PDF")
                    .setMessage("Are you sure you want to delete: " + pdfItem.getFileName())
                    .setPositiveButton("Delete", (dialog, which) -> {
                        if (file.exists() && file.delete()) {
                            pdfHistoryList.remove(position);
                            historyAdapter.notifyItemRemoved(position);
                            updateHistoryState();
                            Toast.makeText(this, "PDF deleted", Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(this, "Failed to delete PDF", Toast.LENGTH_SHORT).show();
                        }
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        }
    }

    private void updateUIState() {
        String countText = selectedImages.size() + " images selected";
        tvSelectedCount.setText(countText);

        if (selectedImages.isEmpty()) {
            btnEditImages.setAlpha(0.7f);
            btnEditImages.setEnabled(false);
        } else {
            btnEditImages.setAlpha(1.0f);
            btnEditImages.setEnabled(true);
        }

        Button btnCreatePdf = findViewById(R.id.btnCreatePdf);
        if (selectedImages.isEmpty()) {
            btnCreatePdf.setAlpha(0.7f);
            btnCreatePdf.setEnabled(false);
        } else {
            btnCreatePdf.setAlpha(1.0f);
            btnCreatePdf.setEnabled(true);
        }
    }

    private void updateEmptyState() {
        if (imageList.isEmpty()) {
            tvNoImages.setVisibility(View.VISIBLE);
            recyclerViewImages.setVisibility(View.GONE);
        } else {
            tvNoImages.setVisibility(View.GONE);
            recyclerViewImages.setVisibility(View.VISIBLE);
        }
    }

    private void updateHistoryState() {
        if (pdfHistoryList.isEmpty()) {
            tvNoHistory.setVisibility(View.VISIBLE);
            recyclerViewHistory.setVisibility(View.GONE);
            historySection.setVisibility(View.GONE);
        } else {
            tvNoHistory.setVisibility(View.GONE);
            recyclerViewHistory.setVisibility(View.VISIBLE);
            historySection.setVisibility(View.VISIBLE);
        }
    }

    private void loadPdfHistory() {
        pdfHistoryList.clear();

        File pdfDir = new File(getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS), "NovaScan_PDFs");
        if (!pdfDir.exists()) {
            pdfDir.mkdirs();
        }

        File[] pdfFiles = pdfDir.listFiles((dir, name) -> name.toLowerCase().endsWith(".pdf"));

        if (pdfFiles != null) {
            for (File pdfFile : pdfFiles) {
                PdfItem pdfItem = new PdfItem(
                        pdfFile.getName(),
                        pdfFile.getAbsolutePath(),
                        new Date(pdfFile.lastModified()),
                        pdfFile.length()
                );
                pdfHistoryList.add(0, pdfItem);
            }
        }

        historyAdapter.notifyDataSetChanged();
        updateHistoryState();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == PERMISSION_REQUEST_CODE || requestCode == CAMERA_REQUEST_CODE) {
            boolean allGranted = true;
            for (int result : grantResults) {
                if (result != PackageManager.PERMISSION_GRANTED) {
                    allGranted = false;
                    break;
                }
            }

            if (allGranted) {
                Toast.makeText(this, "Permissions granted", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Some permissions denied. Features may not work.", Toast.LENGTH_LONG).show();
            }
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == GALLERY_SELECT_CODE && resultCode == RESULT_OK && data != null) {
            ArrayList<String> newImages = data.getStringArrayListExtra("selectedImages");
            if (newImages != null && !newImages.isEmpty()) {
                for (String image : newImages) {
                    if (!imageList.contains(image)) {
                        imageList.add(image);
                    }
                }
                imageAdapter.notifyDataSetChanged();
                updateUIState();
                updateEmptyState();
                Toast.makeText(this, "Added " + newImages.size() + " images", Toast.LENGTH_SHORT).show();
            }
        } else if (requestCode == CAMERA_REQUEST_CODE && resultCode == RESULT_OK) {
            galleryAddPic();
            if (currentPhotoPath != null) {
                imageList.add(currentPhotoPath);
                selectedImages.add(currentPhotoPath);
                imageAdapter.notifyDataSetChanged();
                updateUIState();
                updateEmptyState();
                Toast.makeText(this, "Photo captured successfully", Toast.LENGTH_SHORT).show();
            }
        } else if (requestCode == REQUEST_MANAGE_EXTERNAL_STORAGE && resultCode == RESULT_OK && data != null) {
            // Handle custom save location selection
            Uri treeUri = data.getData();
            if (treeUri != null) {
                getContentResolver().takePersistableUriPermission(
                        treeUri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                );
                Toast.makeText(this, "Custom location selected", Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        imageAdapter.notifyDataSetChanged();
        updateUIState();
        updateEmptyState();
        loadPdfHistory();
    }
}