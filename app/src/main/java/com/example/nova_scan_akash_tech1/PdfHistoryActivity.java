package com.example.nova_scan_akash_tech1;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;

public class PdfHistoryActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private HistoryAdapter historyAdapter;
    private final ArrayList<PdfItem> pdfHistoryList = new ArrayList<>();
    private TextView tvEmptyHistory;
    private Button btnBackHistory;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pdf_history);

        // Initialize views
        recyclerView = findViewById(R.id.recyclerViewHistoryFull);
        tvEmptyHistory = findViewById(R.id.tvEmptyHistory);
        btnBackHistory = findViewById(R.id.btnBackHistory);

        // Setup RecyclerView
        setupRecyclerView();

        // Load PDF history
        loadAllPdfHistory();

        // Setup back button
        btnBackHistory.setOnClickListener(v -> finish());
    }

    private void setupRecyclerView() {
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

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

        recyclerView.setAdapter(historyAdapter);
    }

    private void loadAllPdfHistory() {
        pdfHistoryList.clear();

        // Create PDF directory if it doesn't exist
        File pdfDir = new File(getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS), "NovaScan_PDFs");
        if (!pdfDir.exists()) {
            if (!pdfDir.mkdirs()) {
                Toast.makeText(this, "Cannot create PDF directory", Toast.LENGTH_SHORT).show();
            }
        }

        // Load all PDF files
        File[] pdfFiles = pdfDir.listFiles((dir, name) -> name.toLowerCase().endsWith(".pdf"));

        if (pdfFiles != null && pdfFiles.length > 0) {
            // Add all PDFs to list
            for (File pdfFile : pdfFiles) {
                PdfItem pdfItem = new PdfItem(
                        pdfFile.getName(),
                        pdfFile.getAbsolutePath(),
                        new Date(pdfFile.lastModified()),
                        pdfFile.length()
                );
                pdfHistoryList.add(pdfItem);
            }

            // Sort by date (newest first)
            Collections.sort(pdfHistoryList, new Comparator<PdfItem>() {
                @Override
                public int compare(PdfItem o1, PdfItem o2) {
                    return o2.getCreatedDate().compareTo(o1.getCreatedDate());
                }
            });

            // Update UI
            tvEmptyHistory.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
        } else {
            // No PDFs found
            tvEmptyHistory.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        }

        // Notify adapter
        historyAdapter.notifyDataSetChanged();
    }

    private void openPdfFile(String filePath) {
        File file = new File(filePath);
        if (file.exists()) {
            try {
                Intent intent = new Intent(Intent.ACTION_VIEW);
                Uri uri = Uri.fromFile(file);
                intent.setDataAndType(uri, "application/pdf");
                intent.setFlags(Intent.FLAG_ACTIVITY_NO_HISTORY);
                intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

                if (intent.resolveActivity(getPackageManager()) != null) {
                    startActivity(intent);
                } else {
                    Toast.makeText(this, "No PDF viewer app found", Toast.LENGTH_SHORT).show();
                }
            } catch (Exception e) {
                Toast.makeText(this, "Cannot open PDF: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                e.printStackTrace();
            }
        } else {
            Toast.makeText(this, "PDF file not found", Toast.LENGTH_SHORT).show();
            // Refresh list
            loadAllPdfHistory();
        }
    }

    private void sharePdfFile(String filePath) {
        File file = new File(filePath);
        if (file.exists()) {
            try {
                Intent shareIntent = new Intent(Intent.ACTION_SEND);
                shareIntent.setType("application/pdf");
                Uri uri = Uri.fromFile(file);
                shareIntent.putExtra(Intent.EXTRA_STREAM, uri);
                shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                startActivity(Intent.createChooser(shareIntent, "Share PDF via"));
            } catch (Exception e) {
                Toast.makeText(this, "Cannot share PDF: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                e.printStackTrace();
            }
        } else {
            Toast.makeText(this, "PDF file not found", Toast.LENGTH_SHORT).show();
            loadAllPdfHistory();
        }
    }

    private void deletePdfFile(int position) {
        if (position >= 0 && position < pdfHistoryList.size()) {
            PdfItem pdfItem = pdfHistoryList.get(position);
            File file = new File(pdfItem.getFilePath());

            if (file.exists()) {
                if (file.delete()) {
                    // Remove from list
                    pdfHistoryList.remove(position);
                    historyAdapter.notifyItemRemoved(position);

                    // Update empty state
                    if (pdfHistoryList.isEmpty()) {
                        tvEmptyHistory.setVisibility(View.VISIBLE);
                        recyclerView.setVisibility(View.GONE);
                    }

                    Toast.makeText(this, "PDF deleted successfully", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "Failed to delete PDF", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(this, "PDF file not found", Toast.LENGTH_SHORT).show();
                loadAllPdfHistory();
            }
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh history when returning to this activity
        loadAllPdfHistory();
    }
}