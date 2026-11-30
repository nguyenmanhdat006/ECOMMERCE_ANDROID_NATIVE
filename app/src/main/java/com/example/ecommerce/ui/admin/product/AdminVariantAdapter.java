package com.example.ecommerce.ui.admin.product;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ecommerce.R;
import com.example.ecommerce.databinding.ItemAdminVariantBinding;
import com.example.ecommerce.model.ProductVariant;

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

        int stock = variant.getStockQuantity();
        if (stock > 0) {
            b.variantStock.setText("Tồn kho: " + stock);
            b.variantStock.setTextColor(ContextCompat.getColor(b.getRoot().getContext(), R.color.text_secondary));
        } else {
            b.variantStock.setText("Hết hàng");
            b.variantStock.setTextColor(ContextCompat.getColor(b.getRoot().getContext(), R.color.danger));
        }

        holder.itemView.setOnClickListener(v -> listener.onVariantClick(variant));
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final ItemAdminVariantBinding binding;

        ViewHolder(ItemAdminVariantBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
