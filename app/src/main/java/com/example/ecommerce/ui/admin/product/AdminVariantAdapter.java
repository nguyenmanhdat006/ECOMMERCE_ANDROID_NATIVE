package com.example.ecommerce.ui.admin.product;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ecommerce.R;
import com.example.ecommerce.databinding.ItemAdminVariantBinding;
import com.example.ecommerce.model.ProductVariant;
import com.example.ecommerce.util.Formatters;

import java.util.ArrayList;
import java.util.List;


public class AdminVariantAdapter extends RecyclerView.Adapter<AdminVariantAdapter.ViewHolder> {

    public interface OnVariantClickListener {
        void onVariantClick(ProductVariant variant);
    }

    private final List<ProductVariant> variants = new ArrayList<>();
    private final OnVariantClickListener listener;
    private double productPrice;

    public AdminVariantAdapter(OnVariantClickListener listener) {
        this.listener = listener;
    }

    public void submit(List<ProductVariant> newVariants, double productPrice) {
        variants.clear();
        variants.addAll(newVariants);
        this.productPrice = productPrice;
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

        b.variantName.setText(variant.getColor() + " · " + variant.getSize());
        b.variantPrice.setText(Formatters.vnd(productPrice));
        GradientDrawable swatch = new GradientDrawable();
        swatch.setShape(GradientDrawable.OVAL);
        swatch.setColor(colorForName(variant.getColor()));
        b.colorSwatch.setBackground(swatch);

        int stock = variant.getStockQuantity();
        if (stock > 5) {
            b.variantStock.setText("Kho " + stock);
            b.variantStock.setBackgroundResource(R.drawable.bg_stock_ok);
            b.variantStock.setTextColor(ContextCompat.getColor(b.getRoot().getContext(), R.color.success));
        } else if (stock > 0) {
            b.variantStock.setText("Sắp hết · " + stock);
            b.variantStock.setBackgroundResource(R.drawable.bg_stock_low);
            b.variantStock.setTextColor(ContextCompat.getColor(b.getRoot().getContext(), R.color.warning));
        } else {
            b.variantStock.setText("Hết hàng");
            b.variantStock.setBackgroundResource(R.drawable.bg_stock_empty);
            b.variantStock.setTextColor(ContextCompat.getColor(b.getRoot().getContext(), R.color.text_secondary));
        }

        holder.itemView.setOnClickListener(v -> listener.onVariantClick(variant));
    }

    private int colorForName(String name) {
        String value = name == null ? "" : name.toLowerCase(java.util.Locale.ROOT);
        if (value.contains("đen") || value.contains("black")) return Color.rgb(37, 54, 79);
        if (value.contains("đỏ") || value.contains("red") || value.contains("hồng")) return Color.rgb(177, 55, 69);
        if (value.contains("xanh lá") || value.contains("green")) return Color.rgb(47, 132, 92);
        if (value.contains("be") || value.contains("nâu") || value.contains("brown")) return Color.rgb(193, 165, 125);
        if (value.contains("trắng") || value.contains("white")) return Color.rgb(235, 238, 242);
        return Color.rgb(43, 81, 137);
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final ItemAdminVariantBinding binding;

        ViewHolder(ItemAdminVariantBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
