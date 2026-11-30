package com.example.ecommerce.ui.admin.product;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.ecommerce.R;
import com.example.ecommerce.databinding.ItemAdminProductBinding;
import com.example.ecommerce.model.Product;
import com.example.ecommerce.util.Formatters;
import com.example.ecommerce.util.ImageUrls;

// Một dòng sản phẩm trong danh sách quản trị: ảnh nhỏ, tên, giá và thương hiệu.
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
        holder.binding.productInfo.setText(infoText(product));
        Glide.with(holder.binding.productImage)
                .load(ImageUrls.fix(product.getCoverUrl()))
                .placeholder(R.drawable.ic_image)
                .error(R.drawable.ic_image)
                .into(holder.binding.productImage);
        holder.itemView.setOnClickListener(v -> listener.onProductClick(product));
    }

    // "199.000 ₫ · Routine"
    private String infoText(Product product) {
        String price = Formatters.vnd(product.getPrice());
        if (product.getBrand() == null || product.getBrand().isEmpty()) {
            return price;
        }
        return price + " · " + product.getBrand();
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
