package com.example.ecommerce.ui.category;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ecommerce.databinding.ItemCategoryCardBinding;
import com.example.ecommerce.model.Category;
import com.example.ecommerce.ui.common.CategoryStyle;

import java.util.ArrayList;
import java.util.List;

/** Lưới các loại sản phẩm (Áo thun, Quần jeans...) của danh mục đang chọn. Bấm một thẻ thì báo cho Fragment. */
public class CategoryCardAdapter extends RecyclerView.Adapter<CategoryCardAdapter.ViewHolder> {

    public interface OnTypeClickListener {
        void onTypeClick(Category.CategoryType type);
    }

    private final List<Category.CategoryType> types = new ArrayList<>();
    private final OnTypeClickListener listener;

    public CategoryCardAdapter(OnTypeClickListener listener) {
        this.listener = listener;
    }

    public void submit(List<Category.CategoryType> newTypes) {
        types.clear();
        types.addAll(newTypes);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(ItemCategoryCardBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Category.CategoryType type = types.get(position);
        holder.binding.typeName.setText(type.name);
        CategoryStyle.showTypeIcon(holder.binding.typeIcon, type.name, position);
        holder.binding.getRoot().setOnClickListener(v -> listener.onTypeClick(type));
    }

    @Override
    public int getItemCount() {
        return types.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final ItemCategoryCardBinding binding;

        ViewHolder(ItemCategoryCardBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
