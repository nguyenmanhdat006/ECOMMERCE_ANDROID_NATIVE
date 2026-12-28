package com.example.ecommerce.ui.admin.product;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.ecommerce.R;
import com.example.ecommerce.databinding.ItemAdminImageBinding;
import com.example.ecommerce.model.ProductResource;
import com.example.ecommerce.util.ImageUrls;

import java.util.ArrayList;
import java.util.List;

// Một ô ảnh trong màn Ảnh sản phẩm: ảnh, nhãn "Ảnh chính", nút Đặt làm chính và Xóa.
public class AdminImageAdapter extends RecyclerView.Adapter<AdminImageAdapter.ViewHolder> {

    public interface Listener {
        void onSetPrimary(ProductResource image);

        void onDelete(ProductResource image);
    }

    private final List<ProductResource> images = new ArrayList<>();
    private final Listener listener;

    public AdminImageAdapter(Listener listener) {
        this.listener = listener;
    }

    public void submit(List<ProductResource> newImages) {
        images.clear();
        images.addAll(newImages);
        notifyDataSetChanged();
    }

    @Override
    public int getItemCount() {
        return images.size();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        return new ViewHolder(ItemAdminImageBinding.inflate(inflater, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ProductResource image = images.get(position);
        ItemAdminImageBinding b = holder.binding;

        Glide.with(b.image)
                .load(ImageUrls.fix(image.getUrl()))
                .placeholder(R.drawable.ic_image)
                .error(R.drawable.ic_image)
                .into(b.image);

        b.getRoot().setSelected(image.isPrimary()); // ảnh bìa có viền xanh
        if (image.isPrimary()) {
            b.primaryTag.setVisibility(View.VISIBLE);
            b.setPrimaryButton.setText("Đang là ảnh bìa");
            b.setPrimaryButton.setTextColor(ContextCompat.getColor(b.getRoot().getContext(), R.color.text_hint));
            b.setPrimaryButton.setOnClickListener(null);
        } else {
            b.primaryTag.setVisibility(View.GONE);
            b.setPrimaryButton.setText("Đặt làm ảnh bìa");
            b.setPrimaryButton.setTextColor(ContextCompat.getColor(b.getRoot().getContext(), R.color.primary));
            b.setPrimaryButton.setOnClickListener(v -> listener.onSetPrimary(image));
        }
        b.deleteButton.setOnClickListener(v -> listener.onDelete(image));
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final ItemAdminImageBinding binding;

        ViewHolder(ItemAdminImageBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
