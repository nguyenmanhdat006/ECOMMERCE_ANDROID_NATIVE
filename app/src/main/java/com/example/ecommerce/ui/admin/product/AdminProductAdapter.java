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
        holder.binding.productMeta.setText(metaText(product));
        holder.binding.productPrice.setText(Formatters.vnd(product.getPrice()));
        bindStock(holder, product);
        Glide.with(holder.binding.productImage)
                .load(ImageUrls.fix(product.getCoverUrl()))
                .placeholder(R.drawable.ic_image)
                .error(R.drawable.ic_image)
                .into(holder.binding.productImage);
        holder.itemView.setOnClickListener(v -> listener.onProductClick(product));
    }

    private String metaText(Product product) {
        String brand = product.getBrand();
        String type = product.getCategoryTypeName();
        String label = brand == null || brand.trim().isEmpty() ? type : brand;
        int variantCount = product.getVariants().size();
        if (variantCount > 0) {
            return (label == null || label.trim().isEmpty() ? "" : label + " · ")
                    + variantCount + " biến thể";
        }
        return label == null ? "" : label;
    }

    private void bindStock(ViewHolder holder, Product product) {
        if (!product.hasStockInfo()) {
            holder.binding.stockBadge.setVisibility(android.view.View.GONE);
            return;
        }
        int stock = product.getTotalStock();
        holder.binding.stockBadge.setVisibility(android.view.View.VISIBLE);
        if (stock <= 0) {
            holder.binding.stockBadge.setText("Hết hàng");
            holder.binding.stockBadge.setBackgroundResource(R.drawable.bg_stock_empty);
            holder.binding.stockBadge.setTextColor(holder.itemView.getContext().getColor(R.color.text_secondary));
        } else if (stock <= 5) {
            holder.binding.stockBadge.setText("Sắp hết · " + stock);
            holder.binding.stockBadge.setBackgroundResource(R.drawable.bg_stock_low);
            holder.binding.stockBadge.setTextColor(holder.itemView.getContext().getColor(R.color.warning));
        } else {
            holder.binding.stockBadge.setText("Kho " + stock);
            holder.binding.stockBadge.setBackgroundResource(R.drawable.bg_stock_ok);
            holder.binding.stockBadge.setTextColor(holder.itemView.getContext().getColor(R.color.success));
        }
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
                    && oldItem.getPrice() == newItem.getPrice()
                    && oldItem.getTotalStock() == newItem.getTotalStock()
                    && oldItem.getVariants().size() == newItem.getVariants().size()
                    && java.util.Objects.equals(oldItem.getBrand(), newItem.getBrand())
                    && java.util.Objects.equals(oldItem.getCategoryTypeName(), newItem.getCategoryTypeName());
        }
    };
}
