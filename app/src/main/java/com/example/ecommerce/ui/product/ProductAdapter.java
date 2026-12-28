package com.example.ecommerce.ui.product;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.core.widget.ImageViewCompat;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.ecommerce.R;
import com.example.ecommerce.databinding.ItemProductBinding;
import com.example.ecommerce.model.Product;
import com.example.ecommerce.util.FavoriteStore;
import com.example.ecommerce.util.Formatters;
import com.example.ecommerce.util.ImageUrls;

import java.util.Objects;

// Thứ tự trong file: tạo thẻ → đổ chữ, tồn kho, ảnh, nút tim vào thẻ → so sánh để vẽ lại.
public class ProductAdapter extends ListAdapter<Product, ProductAdapter.ViewHolder> {

    public interface OnProductClickListener {
        void onProductClick(Product product);
    }

    private final OnProductClickListener listener;

    public ProductAdapter(OnProductClickListener listener) {
        super(DIFF);
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        ItemProductBinding binding = ItemProductBinding.inflate(inflater, parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Product product = getItem(position);
        holder.showText(product);
        holder.showStock(product);
        holder.showImage(product);
        holder.setupFavoriteButton(product);
        holder.itemView.setOnClickListener(v -> listener.onProductClick(product));
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        private final ItemProductBinding binding;
        private final Context context;

        ViewHolder(ItemProductBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
            this.context = binding.getRoot().getContext();
        }

        void showText(Product product) {
            binding.productName.setText(product.getName());
            binding.productPrice.setText(Formatters.vnd(product.getPrice()));
            binding.productRating.setText(Formatters.rating(product.getRating()));
        }

        void showStock(Product product) {
            if (!product.hasStockInfo()) {
                binding.productStock.setVisibility(View.GONE);
                return;
            }

            binding.productStock.setVisibility(View.VISIBLE);

            int stock = product.getTotalStock();
            if (stock > 0) {
                binding.productStock.setText(" · " + context.getString(R.string.stock_short, stock));
                binding.productStock.setTextColor(color(R.color.text_secondary));
            } else {
                binding.productStock.setText(" · " + context.getString(R.string.out_of_stock));
                binding.productStock.setTextColor(color(R.color.danger));
            }
        }

        void showImage(Product product) {
            Glide.with(binding.productImage)
                    .load(ImageUrls.fix(product.getCoverUrl()))
                    .placeholder(R.drawable.ic_image)
                    .error(R.drawable.ic_image)
                    .into(binding.productImage);
        }

        void setupFavoriteButton(Product product) {
            showFavorite(FavoriteStore.isFavorite(context, product.getId()));

            binding.productFavorite.setOnClickListener(v -> {
                boolean isFavorite = FavoriteStore.toggle(context, product.getId());
                showFavorite(isFavorite);
            });
        }

        private void showFavorite(boolean isFavorite) {
            if (isFavorite) {
                setHeart(R.drawable.ic_heart_filled, R.color.danger);
            } else {
                setHeart(R.drawable.ic_heart, R.color.text_secondary);
            }
        }

        private void setHeart(int iconId, int colorId) {
            binding.productFavorite.setImageResource(iconId);
            ImageViewCompat.setImageTintList(binding.productFavorite, ColorStateList.valueOf(color(colorId)));
        }

        private int color(int colorId) {
            return ContextCompat.getColor(context, colorId);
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
                    && Objects.equals(oldItem.getRating(), newItem.getRating())
                    && oldItem.getTotalStock() == newItem.getTotalStock();
        }
    };
}
