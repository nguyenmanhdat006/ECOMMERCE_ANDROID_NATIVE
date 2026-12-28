package com.example.ecommerce.ui.category;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ecommerce.R;
import com.example.ecommerce.databinding.ItemCategoryRailBinding;
import com.example.ecommerce.model.Category;
import com.example.ecommerce.ui.common.CategoryStyle;

import java.util.ArrayList;
import java.util.List;

/** Cột danh mục bên trái màn Danh mục. Bấm một ô thì báo cho Fragment vị trí được chọn. */
public class CategoryRailAdapter extends RecyclerView.Adapter<CategoryRailAdapter.ViewHolder> {

    public interface OnSelectListener {
        void onSelect(int position);
    }

    private final List<Category> categories = new ArrayList<>();
    private final OnSelectListener listener;
    private int selectedPosition = 0;

    public CategoryRailAdapter(OnSelectListener listener) {
        this.listener = listener;
    }

    public void submit(List<Category> newCategories, int selected) {
        categories.clear();
        categories.addAll(newCategories);
        selectedPosition = selected;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        return new ViewHolder(ItemCategoryRailBinding.inflate(inflater, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Category category = categories.get(position);
        ItemCategoryRailBinding b = holder.binding;
        Context context = b.getRoot().getContext();

        boolean selected = position == selectedPosition;
        int colorId = R.color.text_secondary;
        if (selected) {
            colorId = R.color.primary;
        }
        int color = ContextCompat.getColor(context, colorId);

        b.railName.setText(category.getName());
        b.railName.setTextColor(color);
        b.railIcon.setImageResource(CategoryStyle.iconFor(category.getName()));
        b.railIcon.setImageTintList(ColorStateList.valueOf(color));
        b.getRoot().setSelected(selected);

        b.getRoot().setOnClickListener(v -> {
            selectedPosition = holder.getBindingAdapterPosition();
            notifyDataSetChanged();
            listener.onSelect(selectedPosition);
        });
    }

    @Override
    public int getItemCount() {
        return categories.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final ItemCategoryRailBinding binding;

        ViewHolder(ItemCategoryRailBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
