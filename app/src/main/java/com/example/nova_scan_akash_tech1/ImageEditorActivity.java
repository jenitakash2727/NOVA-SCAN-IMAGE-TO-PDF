package com.example.nova_scan_akash_tech1;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;
import java.io.File;
import java.io.FileOutputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;

public class ImageEditorActivity extends AppCompatActivity {

    private ImageView imageView;
    private TextView tvImageCount;
    private TextView tvImageDimensions;
    private EditText etX, etY, etWidth, etHeight;
    private SeekBar seekBarBrightness, seekBarContrast, seekBarSaturation;
    private TextView tvBrightnessValue, tvContrastValue, tvSaturationValue;

    private LinearLayout cropToolsCard;
    private LinearLayout pageSizeCard;
    private LinearLayout enhancementCard;

    private ArrayList<String> imagePaths;
    private int currentImageIndex = 0;
    private Bitmap originalBitmap;
    private Bitmap currentBitmap;

    // Image transformations
    private float currentRotation = 0f;
    private float currentBrightness = 1.0f;
    private float currentContrast = 1.0f;
    private float currentSaturation = 1.0f;

    // Crop state
    private boolean isCropApplied = false;
    private int originalWidth, originalHeight;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_image_editor);

        // Initialize views
        initializeViews();

        // Get selected images from intent
        getImagesFromIntent();

        // Load first image
        loadCurrentImage();

        // Setup all controls
        setupControls();

        // Setup card visibility
        setupCardVisibility();
    }

    private void initializeViews() {
        imageView = findViewById(R.id.imageView);
        tvImageCount = findViewById(R.id.tvImageCount);
        tvImageDimensions = findViewById(R.id.tvImageDimensions);
        etX = findViewById(R.id.etX);
        etY = findViewById(R.id.etY);
        etWidth = findViewById(R.id.etWidth);
        etHeight = findViewById(R.id.etHeight);

        // SeekBars
        seekBarBrightness = findViewById(R.id.seekBarBrightness);
        seekBarContrast = findViewById(R.id.seekBarContrast);
        seekBarSaturation = findViewById(R.id.seekBarSaturation);

        // Value displays
        tvBrightnessValue = findViewById(R.id.tvBrightnessValue);
        tvContrastValue = findViewById(R.id.tvContrastValue);
        tvSaturationValue = findViewById(R.id.tvSaturationValue);

        // Card views
        cropToolsCard = findViewById(R.id.cropToolsCard);
        pageSizeCard = findViewById(R.id.pageSizeCard);
        enhancementCard = findViewById(R.id.enhancementCard);
    }

    private void setupCardVisibility() {
        // Show enhancement card by default
        showCard(enhancementCard);
    }

    private void showCard(LinearLayout cardToShow) {
        // Hide all cards
        cropToolsCard.setVisibility(View.GONE);
        pageSizeCard.setVisibility(View.GONE);
        enhancementCard.setVisibility(View.GONE);

        // Show selected card
        cardToShow.setVisibility(View.VISIBLE);
    }

    private void getImagesFromIntent() {
        Intent intent = getIntent();
        if (intent != null && intent.hasExtra("selectedImages")) {
            imagePaths = intent.getStringArrayListExtra("selectedImages");
            if (imagePaths == null || imagePaths.isEmpty()) {
                Toast.makeText(this, "No images selected", Toast.LENGTH_SHORT).show();
                finish();
                return;
            }
        } else {
            Toast.makeText(this, "No images to edit", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void loadCurrentImage() {
        if (imagePaths == null || imagePaths.isEmpty() || currentImageIndex >= imagePaths.size()) return;

        String imagePath = imagePaths.get(currentImageIndex);
        File imgFile = new File(imagePath);

        if (imgFile.exists()) {
            // Clear previous bitmaps
            if (originalBitmap != null && !originalBitmap.isRecycled()) {
                originalBitmap.recycle();
            }
            if (currentBitmap != null && !currentBitmap.isRecycled()) {
                currentBitmap.recycle();
            }

            try {
                // Load original bitmap
                BitmapFactory.Options options = new BitmapFactory.Options();
                options.inSampleSize = 2; // Reduce memory usage
                originalBitmap = BitmapFactory.decodeFile(imagePath, options);

                if (originalBitmap != null) {
                    // Reset transformations
                    resetTransformations();

                    // Set current bitmap to original
                    currentBitmap = originalBitmap.copy(originalBitmap.getConfig(), true);

                    // Store original dimensions
                    originalWidth = originalBitmap.getWidth();
                    originalHeight = originalBitmap.getHeight();

                    // Display image
                    applyAllFilters();
                    updateImageInfo();

                    Toast.makeText(this, "Image loaded", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "Failed to load image", Toast.LENGTH_SHORT).show();
                }
            } catch (Exception e) {
                Toast.makeText(this, "Error loading image", Toast.LENGTH_SHORT).show();
                e.printStackTrace();
            }
        } else {
            Toast.makeText(this, "Image not found", Toast.LENGTH_SHORT).show();
        }
    }

    private void resetTransformations() {
        currentRotation = 0f;
        currentBrightness = 1.0f;
        currentContrast = 1.0f;
        currentSaturation = 1.0f;

        // Reset seekbars
        seekBarBrightness.setProgress(100);
        seekBarContrast.setProgress(100);
        seekBarSaturation.setProgress(100);

        // Reset values
        tvBrightnessValue.setText("1.0");
        tvContrastValue.setText("1.0");
        tvSaturationValue.setText("1.0");

        // Reset crop fields
        if (originalBitmap != null) {
            etX.setText("0");
            etY.setText("0");
            etWidth.setText(String.valueOf(originalBitmap.getWidth()));
            etHeight.setText(String.valueOf(originalBitmap.getHeight()));
        }

        isCropApplied = false;
    }

    private void applyAllFilters() {
        if (originalBitmap == null) return;

        // Create a working copy of original bitmap
        Bitmap workingBitmap = originalBitmap.copy(originalBitmap.getConfig(), true);

        // Apply rotation
        if (currentRotation != 0) {
            Matrix matrix = new Matrix();
            matrix.postRotate(currentRotation);
            workingBitmap = Bitmap.createBitmap(
                    workingBitmap,
                    0, 0,
                    workingBitmap.getWidth(),
                    workingBitmap.getHeight(),
                    matrix,
                    true
            );
        }

        // Apply crop if needed
        if (isCropApplied) {
            try {
                int x = Integer.parseInt(etX.getText().toString());
                int y = Integer.parseInt(etY.getText().toString());
                int width = Integer.parseInt(etWidth.getText().toString());
                int height = Integer.parseInt(etHeight.getText().toString());

                if (x >= 0 && y >= 0 &&
                        x + width <= workingBitmap.getWidth() &&
                        y + height <= workingBitmap.getHeight()) {

                    workingBitmap = Bitmap.createBitmap(workingBitmap, x, y, width, height);
                }
            } catch (Exception e) {
                // Ignore crop errors
            }
        }

        // Apply color filters (brightness, contrast, saturation)
        workingBitmap = applyColorFilters(workingBitmap);

        // Update current bitmap
        if (currentBitmap != null && !currentBitmap.isRecycled()) {
            currentBitmap.recycle();
        }
        currentBitmap = workingBitmap;

        // Display the result
        imageView.setImageBitmap(currentBitmap);
    }

    private Bitmap applyColorFilters(Bitmap bitmap) {
        if (bitmap == null) return null;

        Bitmap result = bitmap.copy(bitmap.getConfig(), true);
        Canvas canvas = new Canvas(result);
        Paint paint = new Paint();

        // Create color matrix
        ColorMatrix colorMatrix = new ColorMatrix();

        // Apply brightness
        float brightness = currentBrightness - 1.0f;
        float[] brightnessMatrix = {
                1, 0, 0, 0, brightness * 255,
                0, 1, 0, 0, brightness * 255,
                0, 0, 1, 0, brightness * 255,
                0, 0, 0, 1, 0
        };
        colorMatrix.postConcat(new ColorMatrix(brightnessMatrix));

        // Apply contrast
        float contrast = currentContrast;
        float scale = contrast;
        float translate = (1.0f - contrast) * 0.5f * 255;
        float[] contrastMatrix = {
                scale, 0, 0, 0, translate,
                0, scale, 0, 0, translate,
                0, 0, scale, 0, translate,
                0, 0, 0, 1, 0
        };
        colorMatrix.postConcat(new ColorMatrix(contrastMatrix));

        // Apply saturation
        float saturation = currentSaturation;
        float rWeight = 0.299f;
        float gWeight = 0.587f;
        float bWeight = 0.114f;

        float a = (1.0f - saturation) * rWeight + saturation;
        float b = (1.0f - saturation) * rWeight;
        float c = (1.0f - saturation) * rWeight;
        float d = (1.0f - saturation) * gWeight;
        float e = (1.0f - saturation) * gWeight + saturation;
        float f = (1.0f - saturation) * gWeight;
        float g = (1.0f - saturation) * bWeight;
        float h = (1.0f - saturation) * bWeight;
        float i = (1.0f - saturation) * bWeight + saturation;

        float[] saturationMatrix = {
                a, b, c, 0, 0,
                d, e, f, 0, 0,
                g, h, i, 0, 0,
                0, 0, 0, 1, 0
        };
        colorMatrix.postConcat(new ColorMatrix(saturationMatrix));

        // Apply the combined color matrix
        paint.setColorFilter(new ColorMatrixColorFilter(colorMatrix));
        canvas.drawBitmap(bitmap, 0, 0, paint);

        return result;
    }

    private void updateImageInfo() {
        // Update counter
        String countText = (currentImageIndex + 1) + " / " + imagePaths.size();
        tvImageCount.setText(countText);

        // Update dimensions
        if (currentBitmap != null) {
            String dimensions = currentBitmap.getWidth() + " × " + currentBitmap.getHeight() + " pixels";
            tvImageDimensions.setText(dimensions);
        }
    }

    private void setupControls() {
        setupNavigationButtons();
        setupEditButtons();
        setupCropControls();
        setupColorControls();
        setupCardButtons();
    }

    private void setupNavigationButtons() {
        Button btnPrev = findViewById(R.id.btnPrevImage);
        Button btnNext = findViewById(R.id.btnNextImage);
        Button btnBackEditor = findViewById(R.id.btnBackEditor);
        Button btnSave = findViewById(R.id.btnSave);

        // Previous Image Button
        btnPrev.setOnClickListener(v -> {
            if (currentImageIndex > 0) {
                currentImageIndex--;
                loadCurrentImage();
            } else {
                Toast.makeText(this, "This is the first image", Toast.LENGTH_SHORT).show();
            }
        });

        // Next Image Button
        btnNext.setOnClickListener(v -> {
            if (currentImageIndex < imagePaths.size() - 1) {
                currentImageIndex++;
                loadCurrentImage();
            } else {
                Toast.makeText(this, "This is the last image", Toast.LENGTH_SHORT).show();
            }
        });

        // Back Button
        btnBackEditor.setOnClickListener(v -> {
            finish();
        });

        // Save Button
        btnSave.setOnClickListener(v -> saveCurrentImage());
    }

    private void setupCardButtons() {
        // Card toggle buttons
        findViewById(R.id.btnShowCrop).setOnClickListener(v -> {
            showCard(cropToolsCard);
        });

        findViewById(R.id.btnShowPageSize).setOnClickListener(v -> {
            showCard(pageSizeCard);
        });

        findViewById(R.id.btnShowEnhancement).setOnClickListener(v -> {
            showCard(enhancementCard);
        });
    }

    private void setupEditButtons() {
        // Rotate Left
        findViewById(R.id.btnRotateLeft).setOnClickListener(v -> {
            currentRotation -= 90;
            applyAllFilters();
            Toast.makeText(this, "Rotated 90° left", Toast.LENGTH_SHORT).show();
        });

        // Rotate Right
        findViewById(R.id.btnRotateRight).setOnClickListener(v -> {
            currentRotation += 90;
            applyAllFilters();
            Toast.makeText(this, "Rotated 90° right", Toast.LENGTH_SHORT).show();
        });

        // Enhancement Buttons
        findViewById(R.id.btnAutoEnhance).setOnClickListener(v -> {
            autoEnhance();
            Toast.makeText(this, "Auto enhancement applied", Toast.LENGTH_SHORT).show();
        });

        findViewById(R.id.btnBlackWhite).setOnClickListener(v -> {
            applyBlackWhite();
            Toast.makeText(this, "Black & White applied", Toast.LENGTH_SHORT).show();
        });

        findViewById(R.id.btnColor).setOnClickListener(v -> {
            applyColorBoost();
            Toast.makeText(this, "Color boost applied", Toast.LENGTH_SHORT).show();
        });

        // Reset Button
        findViewById(R.id.btnReset).setOnClickListener(v -> {
            resetTransformations();
            applyAllFilters();
            Toast.makeText(this, "All changes reset", Toast.LENGTH_SHORT).show();
        });
    }

    private void setupCropControls() {
        // Auto Crop Button
        findViewById(R.id.btnAutoCrop).setOnClickListener(v -> {
            autoDetectCrop();
            Toast.makeText(this, "Auto crop detected", Toast.LENGTH_SHORT).show();
        });

        // Apply Crop Button
        findViewById(R.id.btnApplyCrop).setOnClickListener(v -> {
            applyCrop();
            Toast.makeText(this, "Crop applied", Toast.LENGTH_SHORT).show();
        });

        // Page Size Buttons
        findViewById(R.id.btnA4).setOnClickListener(v -> setPageSize("A4"));
        findViewById(R.id.btnLetter).setOnClickListener(v -> setPageSize("Letter"));
        findViewById(R.id.btnA5).setOnClickListener(v -> setPageSize("A5"));
        findViewById(R.id.btnLegal).setOnClickListener(v -> setPageSize("Legal"));
    }

    private void setupColorControls() {
        // Brightness Control
        seekBarBrightness.setProgress(100);
        tvBrightnessValue.setText("1.0");
        seekBarBrightness.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                currentBrightness = progress / 100.0f;
                tvBrightnessValue.setText(String.format("%.1f", currentBrightness));
                applyAllFilters();
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        // Contrast Control
        seekBarContrast.setProgress(100);
        tvContrastValue.setText("1.0");
        seekBarContrast.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                currentContrast = progress / 100.0f;
                tvContrastValue.setText(String.format("%.1f", currentContrast));
                applyAllFilters();
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        // Saturation Control
        seekBarSaturation.setProgress(100);
        tvSaturationValue.setText("1.0");
        seekBarSaturation.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                currentSaturation = progress / 100.0f;
                tvSaturationValue.setText(String.format("%.1f", currentSaturation));
                applyAllFilters();
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });
    }

    // Enhancement methods
    private void autoEnhance() {
        currentBrightness = 1.2f;
        currentContrast = 1.3f;
        currentSaturation = 1.2f;

        seekBarBrightness.setProgress((int)(currentBrightness * 100));
        seekBarContrast.setProgress((int)(currentContrast * 100));
        seekBarSaturation.setProgress((int)(currentSaturation * 100));

        applyAllFilters();
    }

    private void applyBlackWhite() {
        currentSaturation = 0.0f;
        seekBarSaturation.setProgress(0);
        applyAllFilters();
    }

    private void applyColorBoost() {
        currentSaturation = 1.5f;
        currentContrast = 1.2f;

        seekBarSaturation.setProgress((int)(currentSaturation * 100));
        seekBarContrast.setProgress((int)(currentContrast * 100));

        applyAllFilters();
    }

    private void autoDetectCrop() {
        if (originalBitmap != null) {
            int width = originalBitmap.getWidth();
            int height = originalBitmap.getHeight();

            // Auto-detect edges (simplified)
            int cropX = width / 15;
            int cropY = height / 15;
            int cropWidth = width - (2 * cropX);
            int cropHeight = height - (2 * cropY);

            etX.setText(String.valueOf(cropX));
            etY.setText(String.valueOf(cropY));
            etWidth.setText(String.valueOf(cropWidth));
            etHeight.setText(String.valueOf(cropHeight));
        }
    }

    private void applyCrop() {
        try {
            int x = Integer.parseInt(etX.getText().toString());
            int y = Integer.parseInt(etY.getText().toString());
            int width = Integer.parseInt(etWidth.getText().toString());
            int height = Integer.parseInt(etHeight.getText().toString());

            if (originalBitmap != null) {
                if (x >= 0 && y >= 0 &&
                        x + width <= originalBitmap.getWidth() &&
                        y + height <= originalBitmap.getHeight()) {

                    isCropApplied = true;
                    applyAllFilters();

                    Toast.makeText(this,
                            String.format("Crop applied: %dx%d at (%d,%d)",
                                    width, height, x, y),
                            Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "Crop bounds are invalid", Toast.LENGTH_SHORT).show();
                }
            }
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Please enter valid numbers", Toast.LENGTH_SHORT).show();
        }
    }

    private void setPageSize(String pageSize) {
        switch (pageSize) {
            case "A4":
                etWidth.setText("2480");
                etHeight.setText("3508");
                break;
            case "Letter":
                etWidth.setText("2550");
                etHeight.setText("3300");
                break;
            case "A5":
                etWidth.setText("1748");
                etHeight.setText("2480");
                break;
            case "Legal":
                etWidth.setText("2550");
                etHeight.setText("4200");
                break;
        }
        Toast.makeText(this, "Page size: " + pageSize, Toast.LENGTH_SHORT).show();
    }

    private void saveCurrentImage() {
        if (currentBitmap == null) return;

        try {
            String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
            String fileName = "Edited_Image_" + timeStamp + ".jpg";
            File file = new File(getExternalFilesDir(null), fileName);

            FileOutputStream fos = new FileOutputStream(file);
            currentBitmap.compress(Bitmap.CompressFormat.JPEG, 90, fos);
            fos.close();

            Toast.makeText(this, "Image saved: " + fileName, Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(this, "Error saving image", Toast.LENGTH_SHORT).show();
            e.printStackTrace();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Clean up bitmaps
        if (originalBitmap != null && !originalBitmap.isRecycled()) {
            originalBitmap.recycle();
        }
        if (currentBitmap != null && !currentBitmap.isRecycled()) {
            currentBitmap.recycle();
        }
        System.gc();
    }
}