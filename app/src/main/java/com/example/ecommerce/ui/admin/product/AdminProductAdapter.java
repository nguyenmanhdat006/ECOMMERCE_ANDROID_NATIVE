package com.example.ecommerce.ui.admin.product;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.ecommerce.R;
import com.example.ecommerce.databinding.ItemAdminProductBinding;
import com.example.ecommerce.model.Product;
import com.example.ecommerce.util.Formatters;
import com.example.ecommerce.util.ImageUrls;

// Một dòng sản phẩm trong danh sách quản trị: ảnh nhỏ, tên, thương hiệu, giá và tồn kho.
public class AdminProductAdapter extends ListAdapter<Product, AdminProductAdapter.ViewHolder> {

    public interface OnProductClickListener {
        void onProductClick(Product product);
    }

    private final OnProductClickListener listener;

    public AdminProductAdapter(OnProductClickListener listener) {
        super(DIFF);
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        return new ViewHolder(ItemAdminProductBinding.inflate(inflater, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Product product = getItem(position);
        holder.binding.productName.setText(product.getName());
        holder.binding.productInfo.setText(product.getBrand());
        holder.binding.productPrice.setText(Formatters.vnd(product.getPrice()));
        showStock(holder.binding, product);
        Glide.with(holder.binding.productImage)
                .load(ImageUrls.fix(product.getCoverUrl()))
                .placeholder(R.drawable.ic_image)
                .error(R.drawable.ic_image)
                .into(holder.binding.productImage);
        holder.itemView.setOnClickListener(v -> listener.onProductClick(product));
    }

    // Nhãn tồn kho: "Kho 27" (xanh), "Sắp hết · 3" (đỏ), "Hết hàng" (xám)
    private void showStock(ItemAdminProductBinding binding, Product product) {
        if (!product.hasStockInfo()) {
            binding.productStock.setVisibility(View.GONE);
            return;
        }
        binding.productStock.setVisibility(View.VISIBLE);

        Context context = binding.getRoot().getContext();
        int stock = product.getTotalStock();
        int textColor;
        int backgroundColor;
        if (stock == 0) {
            binding.productStock.setText("Hết hàng");
            textColor = R.color.text_secondary;
            backgroundColor = R.color.gray_fill;
        } else if (stock <= 5) {
            binding.productStock.setText("Sắp hết · " + stock);
            textColor = R.color.danger;
            backgroundColor = R.color.danger_bg;
        } else {
            binding.productStock.setText("Kho " + stock);
            textColor = R.color.success;
            backgroundColor = R.color.success_bg;
        }
        binding.productStock.setTextColor(ContextCompat.getColor(context, textColor));
        binding.productStock.setBackgroundTintList(ContextCompat.getColorStateList(context, backgroundColor));
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final ItemAdminProductBinding binding;

        ViewHolder(ItemAdminProductBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }

    private static final DiffUtil.ItemCallback<Product> DIFF = new DiffUtil.ItemCallback<Product>() {
        @Override
        public boolean areItemsTheSame(@NonNull Product oldItem, @NonNull Product newItem) {
            return oldItem.getId().equals(newItem.getId());
        }

        @Override
        public boolean areContentsTheSame(@NonNull Product oldItem, @NonNull Product newItem) {
            return oldItem.getName().equals(newItem.getName())
                    && oldItem.getPrice() == newItem.getPrice();
        }
    };
}
