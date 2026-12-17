package com.example.ecommerce.ui.admin.receipt;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ecommerce.databinding.ItemVariantPickBinding;
import com.example.ecommerce.model.Product;
import com.example.ecommerce.model.ProductVariant;

import java.util.ArrayList;
import java.util.List;

// Danh sách biến thể trong hộp chọn. Mỗi sản phẩm có nhiều biến thể (màu, size),
// nên ta "trải phẳng": mỗi biến thể là một dòng "tên sản phẩm - màu, size - tồn kho".
public class VariantPickAdapter extends RecyclerView.Adapter<VariantPickAdapter.ViewHolder> {

    public interface OnVariantClickListener {
        void onVariantClick(Product product, ProductVariant variant);
    }

    // Một dòng = một cặp (sản phẩm, biến thể)
    private static class Row {
        final Product product;
        final ProductVariant variant;

        Row(Product product, ProductVariant variant) {
            this.product = product;
            this.variant = variant;
        }
    }

    private final List<Row> rows = new ArrayList<>();
    private final OnVariantClickListener listener;

    public VariantPickAdapter(OnVariantClickListener listener) {
        this.listener = listener;
    }

    // Nhận danh sách sản phẩm rồi trải phẳng thành các dòng biến thể
    public void submit(List<Product> products) {
        rows.clear();
        for (Product product : products) {
            for (ProductVariant variant : product.getVariants()) {
                rows.add(new Row(product, variant));
            }
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        return new ViewHolder(ItemVariantPickBinding.inflate(inflater, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        final Row row = rows.get(position);
        String variantText = row.variant.getColor() + ", " + row.variant.getSize();
        holder.binding.lineItem.bind(row.product.getCoverUrl(), row.product.getName(), variantText,
                "Tồn: " + row.variant.getStockQuantity());
        holder.itemView.setOnClickListener(v -> listener.onVariantClick(row.product, row.variant));
    }

    @Override
    public int getItemCount() {
        return rows.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final ItemVariantPickBinding binding;

        ViewHolder(ItemVariantPickBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}