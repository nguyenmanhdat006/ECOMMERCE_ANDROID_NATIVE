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

/**
 * C7 - Thẻ sản phẩm (ô lưới): ảnh, nhãn giá, tim yêu thích, tồn kho, điểm đánh giá, tên.
 * Dùng cho Trang chủ và Tìm kiếm.
 *
 * ListAdapter tự so sánh danh sách cũ và mới (nhờ DIFF ở cuối file) rồi chỉ vẽ lại ô thay đổi.
 * Màn hình chỉ cần gọi submitList(danh sách).
 */
public class ProductAdapter extends ListAdapter<Product, ProductAdapter.ViewHolder> {

    /** Báo cho màn hình biết người dùng bấm vào sản phẩm nào. */
    public interface OnProductClickListener {
        void onProductClick(Product product);
    }

    private final OnProductClickListener listener;

    public ProductAdapter(OnProductClickListener listener) {
        super(DIFF);
        this.listener = listener;
    }

    /** Tạo một thẻ trống từ layout item_product.xml. */
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        ItemProductBinding binding = ItemProductBinding.inflate(inflater, parent, false);
        return new ViewHolder(binding);
    }

    /** Đổ dữ liệu sản phẩm thứ "position" vào thẻ. */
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

        /** Dòng tồn kho: "Còn N sản phẩm", "Hết hàng", hoặc ẩn đi. */
        void showStock(Product product) {
            // Danh sách từ API tìm kiếm không có tồn kho, nên ẩn dòng này
            if (!product.hasStockInfo()) {
                binding.productStock.setVisibility(View.GONE);
                return;
            }

            // Phải đặt lại VISIBLE vì thẻ được dùng lại cho sản phẩm khác khi cuộn
            binding.productStock.setVisibility(View.VISIBLE);

            int stock = product.getTotalStock();
            if (stock > 0) {
                binding.productStock.setText(context.getString(R.string.stock_left, stock));
                binding.productStock.setTextColor(color(R.color.danger));
            } else {
                binding.productStock.setText(R.string.out_of_stock);
                binding.productStock.setTextColor(color(R.color.text_hint));
            }
        }

        /** Glide tải ảnh từ mạng; trong lúc chờ hoặc khi lỗi thì hiện ảnh giữ chỗ. */
        void showImage(Product product) {
            Glide.with(binding.productImage)
                    .load(ImageUrls.fix(product.getCoverUrl()))
                    .placeholder(R.drawable.ic_image)
                    .error(R.drawable.ic_image)
                    .into(binding.productImage);
        }

        /** Nút tim: lưu yêu thích ngay trên máy. */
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

    /** Quy tắc so sánh hai sản phẩm để ListAdapter biết ô nào cần vẽ lại. */
    private static final DiffUtil.ItemCallback<Product> DIFF = new DiffUtil.ItemCallback<Product>() {
        /** Có phải cùng một sản phẩm không? */
        @Override
        public boolean areItemsTheSame(@NonNull Product oldItem, @NonNull Product newItem) {
            return oldItem.getId().equals(newItem.getId());
        }

        /** Cùng sản phẩm rồi, nội dung hiển thị có đổi không? */
        @Override
        public boolean areContentsTheSame(@NonNull Product oldItem, @NonNull Product newItem) {
            return oldItem.getName().equals(newItem.getName())
                    && oldItem.getPrice() == newItem.getPrice()
                    && oldItem.getTotalStock() == newItem.getTotalStock();
        }
    };
}
