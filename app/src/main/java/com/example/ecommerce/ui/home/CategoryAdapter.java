package com.example.ecommerce.ui.home;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ecommerce.R;
import com.example.ecommerce.databinding.ItemCategoryTileBinding;
import com.example.ecommerce.model.Category;
import com.example.ecommerce.ui.common.CategoryStyle;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

// Thứ tự trong file: nhận danh sách → tạo chip → đổ dữ liệu vào chip → người dùng bấm.
// Mỗi "chip" giờ là một ô vuông có icon, tên danh mục nằm dưới.
public class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.ViewHolder> {

    public interface OnCategoryClickListener {
        void onCategoryClick(@Nullable String categoryId);
    }

    private final List<Category> categories = new ArrayList<>();
    private final OnCategoryClickListener listener;
    @Nullable private String selectedId;

    public CategoryAdapter(OnCategoryClickListener listener) {
        this.listener = listener;
    }

    public void submit(List<Category> newCategories, @Nullable String selectedCategoryId) {
        categories.clear();
        categories.addAll(newCategories);
        selectedId = selectedCategoryId;
        notifyDataSetChanged();
    }

    @Override
    public int getItemCount() {
        return categories.size() + 1;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        return new ViewHolder(ItemCategoryTileBinding.inflate(inflater, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        if (position == 0) {
            String allText = holder.binding.getRoot().getContext().getString(R.string.all_products);
            bindChip(holder.binding, null, allText);
        } else {
            Category category = categories.get(position - 1);
            bindChip(holder.binding, category.getId(), category.getName());
        }
    }

    private void bindChip(ItemCategoryTileBinding chip, @Nullable String categoryId, String name) {
        chip.categoryName.setText(shortName(name));
        chip.categoryTile.setSelected(Objects.equals(categoryId, selectedId));
        CategoryStyle.showIcon(chip.categoryIcon, name);
        chip.getRoot().setOnClickListener(v -> onChipClicked(categoryId));
    }

    private void onChipClicked(@Nullable String categoryId) {
        selectedId = categoryId;
        notifyDataSetChanged();
        listener.onCategoryClick(categoryId);
    }

    // "Thời trang nam" → "Nam" cho vừa ô
    private String shortName(String name) {
        String prefix = "Thời trang ";
        if (name.startsWith(prefix) && name.length() > prefix.length()) {
            String rest = name.substring(prefix.length());
            return rest.substring(0, 1).toUpperCase() + rest.substring(1);
        }
        return name;
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final ItemCategoryTileBinding binding;

        ViewHolder(ItemCategoryTileBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
