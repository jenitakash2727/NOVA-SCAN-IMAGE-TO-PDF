package com.example.nova_scan_akash_tech1;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class ImageAdapter extends RecyclerView.Adapter<ImageAdapter.ViewHolder> {

    private ArrayList<String> imageList;
    private ArrayList<String> selectedImages;
    private OnImageClickListener listener;

    public interface OnImageClickListener {
        void onImageClick(int position);
        void onImageLongClick(int position);
    }

    public ImageAdapter(ArrayList<String> imageList,
                        ArrayList<String> selectedImages,
                        OnImageClickListener listener) {
        this.imageList = imageList;
        this.selectedImages = selectedImages;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_image, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        String imagePath = imageList.get(position);
        File imageFile = new File(imagePath);

        // Load actual image
        if (imageFile.exists()) {
            // Load thumbnail
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inSampleSize = 4; // Load smaller version for grid
            Bitmap bitmap = BitmapFactory.decodeFile(imagePath, options);
            if (bitmap != null) {
                holder.imageView.setImageBitmap(bitmap);
            } else {
                holder.imageView.setImageResource(R.drawable.ic_image_placeholder);
            }
        } else {
            holder.imageView.setImageResource(R.drawable.ic_image_placeholder);
        }

        // Set image name
        String fileName = imageFile.getName();
        if (fileName.length() > 15) {
            fileName = fileName.substring(0, 12) + "...";
        }
        holder.tvImageName.setText(fileName);

        // Set image info (size and date)
        if (imageFile.exists()) {
            String size = formatFileSize(imageFile.length());
            String date = formatDate(imageFile.lastModified());
            holder.tvImageInfo.setText(size + " • " + date);
        }

        // Check if selected
        boolean isSelected = selectedImages.contains(imagePath);
        holder.selectionOverlay.setVisibility(isSelected ? View.VISIBLE : View.GONE);
        holder.selectionCheckmark.setVisibility(isSelected ? View.VISIBLE : View.GONE);

        // Set click listeners
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onImageClick(position);
            }
        });

        holder.itemView.setOnLongClickListener(v -> {
            if (listener != null) {
                listener.onImageLongClick(position);
                return true;
            }
            return false;
        });
    }

    @Override
    public int getItemCount() {
        return imageList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imageView;
        TextView tvImageName;
        TextView tvImageInfo;
        View selectionOverlay;
        ImageView selectionCheckmark;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            imageView = itemView.findViewById(R.id.imageViewItem);
            tvImageName = itemView.findViewById(R.id.tvImageName);
            tvImageInfo = itemView.findViewById(R.id.tvImageInfo);
            selectionOverlay = itemView.findViewById(R.id.selectionOverlay);
            selectionCheckmark = itemView.findViewById(R.id.selectionCheckmark);
        }
    }

    // Helper methods
    private String formatFileSize(long size) {
        if (size <= 0) return "0 B";
        final String[] units = new String[]{"B", "KB", "MB", "GB"};
        int digitGroups = (int) (Math.log10(size) / Math.log10(1024));
        return String.format(Locale.getDefault(), "%.1f %s",
                size / Math.pow(1024, digitGroups), units[digitGroups]);
    }

    private String formatDate(long timestamp) {
        SimpleDateFormat sdf = new SimpleDateFormat("MMM dd", Locale.getDefault());
        return sdf.format(new Date(timestamp));
    }

    // Update methods for data changes
    public void updateData(ArrayList<String> newList) {
        this.imageList = newList;
        notifyDataSetChanged();
    }

    public void clearSelection() {
        selectedImages.clear();
        notifyDataSetChanged();
    }

    public ArrayList<String> getSelectedImages() {
        return new ArrayList<>(selectedImages);
    }
}