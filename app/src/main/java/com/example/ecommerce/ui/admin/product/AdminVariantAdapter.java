package com.example.ecommerce.ui.admin.product;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ecommerce.R;
import com.example.ecommerce.databinding.ItemAdminVariantBinding;
import com.example.ecommerce.model.ProductVariant;
import com.example.ecommerce.ui.product.ColorNames;

import java.util.ArrayList;
import java.util.List;

// Một dòng biến thể: "M · Trắng" và số tồn kho.
public class AdminVariantAdapter extends RecyclerView.Adapter<AdminVariantAdapter.ViewHolder> {

    public interface OnVariantClickListener {
        void onVariantClick(ProductVariant variant);
    }

    private final List<ProductVariant> variants = new ArrayList<>();
    private final OnVariantClickListener listener;

    public AdminVariantAdapter(OnVariantClickListener listener) {
        this.listener = listener;
    }

    public void submit(List<ProductVariant> newVariants) {
        variants.clear();
        variants.addAll(newVariants);
        notifyDataSetChanged();
    }

    @Override
    public int getItemCount() {
        return variants.size();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        return new ViewHolder(ItemAdminVariantBinding.inflate(inflater, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ProductVariant variant = variants.get(position);
        ItemAdminVariantBinding b = holder.binding;

        b.variantName.setText(variant.getSize() + " · " + variant.getColor());

        b.variantSku.setText("Màu " + variant.getColor() + " · Size " + variant.getSize());
        b.colorDot.setBackgroundTintList(ColorStateList.valueOf(ColorNames.toColor(variant.getColor())));
        showStock(b, variant.getStockQuantity());

        holder.itemView.setOnClickListener(v -> listener.onVariantClick(variant));
    }

    // Nhãn tồn kho giống danh sách sản phẩm: xanh "Kho 14", đỏ "Sắp hết · 3", xám "Hết hàng"
    private void showStock(ItemAdminVariantBinding b, int stock) {
        Context context = b.getRoot().getContext();
        int textColor;
        int backgroundColor;
        if (stock == 0) {
            b.variantStock.setText("Hết hàng");
            textColor = R.color.text_secondary;
            backgroundColor = R.color.gray_fill;
        } else if (stock <= 5) {
            b.variantStock.setText("Sắp hết · " + stock);
            textColor = R.color.danger;
            backgroundColor = R.color.danger_bg;
        } else {
            b.variantStock.setText("Kho " + stock);
            textColor = R.color.success;
            backgroundColor = R.color.success_bg;
        }
        b.variantStock.setTextColor(ContextCompat.getColor(context, textColor));
        b.variantStock.setBackgroundTintList(ContextCompat.getColorStateList(context, backgroundColor));
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final ItemAdminVariantBinding binding;

        ViewHolder(ItemAdminVariantBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
