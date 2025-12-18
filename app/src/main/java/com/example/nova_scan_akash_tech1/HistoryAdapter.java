package com.example.nova_scan_akash_tech1;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Locale;

public class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.ViewHolder> {

    private final ArrayList<PdfItem> pdfList;
    private final OnHistoryClickListener listener;

    public interface OnHistoryClickListener {
        void onHistoryClick(int position);
        void onHistoryShareClick(int position);
        void onHistoryDeleteClick(int position);
    }

    public HistoryAdapter(ArrayList<PdfItem> pdfList, OnHistoryClickListener listener) {
        this.pdfList = pdfList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_pdf_history, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        PdfItem pdfItem = pdfList.get(position);

        // Set file name (remove extension for display)
        String displayName = pdfItem.getFileName();
        if (displayName.toLowerCase().endsWith(".pdf")) {
            displayName = displayName.substring(0, displayName.length() - 4);
        }
        holder.tvFileName.setText(displayName);

        // Set file size and date
        holder.tvFileSize.setText(formatFileSize(pdfItem.getFileSize()));
        holder.tvDate.setText(formatDate(pdfItem.getCreatedDate()));

        // Set click listeners
        holder.btnOpen.setOnClickListener(v -> {
            if (listener != null) {
                listener.onHistoryClick(position);
            }
        });

        holder.btnShare.setOnClickListener(v -> {
            if (listener != null) {
                listener.onHistoryShareClick(position);
            }
        });

        holder.btnDelete.setOnClickListener(v -> {
            if (listener != null) {
                listener.onHistoryDeleteClick(position);
            }
        });
    }

    @Override
    public int getItemCount() {
        return pdfList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvFileName, tvFileSize, tvDate;
        Button btnOpen, btnShare, btnDelete;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvFileName = itemView.findViewById(R.id.tvFileName);
            tvFileSize = itemView.findViewById(R.id.tvFileSize);
            tvDate = itemView.findViewById(R.id.tvDate);
            btnOpen = itemView.findViewById(R.id.btnOpen);
            btnShare = itemView.findViewById(R.id.btnShare);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }

    private String formatFileSize(long size) {
        if (size <= 0) return "0 B";
        final String[] units = new String[]{"B", "KB", "MB", "GB"};
        int digitGroups = (int) (Math.log10(size) / Math.log10(1024));
        return String.format(Locale.getDefault(), "%.1f %s",
                size / Math.pow(1024, digitGroups), units[digitGroups]);
    }

    private String formatDate(java.util.Date date) {
        SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault());
        return sdf.format(date);
    }
}