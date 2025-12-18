package com.example.nova_scan_akash_tech1;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import java.util.ArrayList;

public class GalleryActivity extends AppCompatActivity {

    private ArrayList<String> selectedImages = new ArrayList<>();
    private GalleryAdapter galleryAdapter;
    private boolean isSelectionMode = false;
    private ArrayList<String> galleryImages = new ArrayList<>();
    private static final int PERMISSION_REQUEST_CODE = 1001;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_gallery);

        // Initialize views
        TextView tvTitle = findViewById(R.id.tvGalleryTitle);
        Button btnSelect = findViewById(R.id.btnSelectImages);
        Button btnDone = findViewById(R.id.btnDone);
        RecyclerView recyclerView = findViewById(R.id.recyclerViewGallery);

        // Check mode from intent
        String mode = getIntent().getStringExtra("mode");
        if (mode != null) {
            isSelectionMode = mode.equals("select");
        }

        if (isSelectionMode) {
            tvTitle.setText("Select Images");
            btnSelect.setVisibility(View.VISIBLE);
            btnDone.setVisibility(View.VISIBLE);
        } else {
            tvTitle.setText("Gallery");
            btnSelect.setVisibility(View.GONE);
            btnDone.setVisibility(View.GONE);
        }

        // Check permission and load images
        if (checkPermission()) {
            loadGalleryImages();
        } else {
            requestPermission();
        }

        // Setup RecyclerView
        recyclerView.setLayoutManager(new GridLayoutManager(this, 3));
        galleryAdapter = new GalleryAdapter(galleryImages, selectedImages, isSelectionMode);
        recyclerView.setAdapter(galleryAdapter);

        // Select Images Button
        btnSelect.setOnClickListener(v -> {
            isSelectionMode = !isSelectionMode;
            galleryAdapter.setSelectionMode(isSelectionMode);

            if (isSelectionMode) {
                tvTitle.setText("Select Images");
                btnSelect.setText("Cancel");
            } else {
                tvTitle.setText("Gallery");
                btnSelect.setText("Select");
            }
        });

        // Done Button
        btnDone.setOnClickListener(v -> {
            if (selectedImages.isEmpty()) {
                Toast.makeText(this, "Please select at least one image", Toast.LENGTH_SHORT).show();
                return;
            }
            Intent resultIntent = new Intent();
            resultIntent.putStringArrayListExtra("selectedImages", selectedImages);
            setResult(RESULT_OK, resultIntent);
            finish();
        });

        // Back Button
        findViewById(R.id.btnBackGallery).setOnClickListener(v -> {
            setResult(RESULT_CANCELED);
            finish();
        });
    }

    private boolean checkPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return ContextCompat.checkSelfPermission(this,
                    Manifest.permission.READ_MEDIA_IMAGES) == PackageManager.PERMISSION_GRANTED;
        } else {
            return ContextCompat.checkSelfPermission(this,
                    Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED;
        }
    }

    private void requestPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.READ_MEDIA_IMAGES},
                    PERMISSION_REQUEST_CODE);
        } else {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.READ_EXTERNAL_STORAGE},
                    PERMISSION_REQUEST_CODE);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                loadGalleryImages();
                galleryAdapter.notifyDataSetChanged();
            } else {
                Toast.makeText(this, "Permission denied. Cannot access gallery.", Toast.LENGTH_SHORT).show();
                finish();
            }
        }
    }

    private void loadGalleryImages() {
        galleryImages.clear();

        // Query for images from gallery
        String[] projection = {MediaStore.Images.Media.DATA};
        String sortOrder = MediaStore.Images.Media.DATE_MODIFIED + " DESC";

        try (Cursor cursor = getContentResolver().query(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                projection,
                null,
                null,
                sortOrder)) {

            if (cursor != null) {
                int columnIndex = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATA);

                while (cursor.moveToNext()) {
                    String imagePath = cursor.getString(columnIndex);
                    if (imagePath != null && !imagePath.isEmpty()) {
                        galleryImages.add(imagePath);
                    }

                    // Limit to 100 images for performance
                    if (galleryImages.size() >= 100) {
                        break;
                    }
                }

                if (galleryImages.isEmpty()) {
                    Toast.makeText(this, "No images found in gallery", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(this, "Cannot access gallery", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Error loading images", Toast.LENGTH_SHORT).show();
        }
    }
}