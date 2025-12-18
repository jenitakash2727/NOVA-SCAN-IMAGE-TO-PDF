package com.example.nova_scan_akash_tech1;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import java.util.ArrayList;

public class GalleryAdapter extends RecyclerView.Adapter<GalleryAdapter.ViewHolder> {

    private ArrayList<String> galleryImages;
    private ArrayList<String> selectedImages;
    private boolean selectionMode;

    public GalleryAdapter(ArrayList<String> galleryImages,
                          ArrayList<String> selectedImages,
                          boolean selectionMode) {
        this.galleryImages = galleryImages;
        this.selectedImages = selectedImages;
        this.selectionMode = selectionMode;
    }

    public void setSelectionMode(boolean selectionMode) {
        this.selectionMode = selectionMode;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_gallery, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        String imagePath = galleryImages.get(position);

        // Load image
        try {
            // Load thumbnail to avoid memory issues
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inSampleSize = 4; // Load smaller version
            Bitmap bitmap = BitmapFactory.decodeFile(imagePath, options);
            if (bitmap != null) {
                holder.imageView.setImageBitmap(bitmap);
            } else {
                holder.imageView.setImageResource(android.R.drawable.ic_menu_gallery);
            }
        } catch (Exception e) {
            holder.imageView.setImageResource(android.R.drawable.ic_menu_gallery);
        }

        // Check if selected
        boolean isSelected = selectedImages.contains(imagePath);
        if (isSelected) {
            holder.selectionOverlay.setVisibility(View.VISIBLE);
            holder.checkmark.setVisibility(View.VISIBLE);
        } else {
            holder.selectionOverlay.setVisibility(View.GONE);
            holder.checkmark.setVisibility(View.GONE);
        }

        // Click listener
        holder.itemView.setOnClickListener(v -> {
            if (selectionMode) {
                if (selectedImages.contains(imagePath)) {
                    selectedImages.remove(imagePath);
                } else {
                    selectedImages.add(imagePath);
                }
                notifyItemChanged(position);
            }
        });
    }

    @Override
    public int getItemCount() {
        return galleryImages.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imageView;
        View selectionOverlay;
        ImageView checkmark;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            imageView = itemView.findViewById(R.id.imageViewGallery);
            selectionOverlay = itemView.findViewById(R.id.selectionOverlay);
            checkmark = itemView.findViewById(R.id.checkmark);
        }
    }
}