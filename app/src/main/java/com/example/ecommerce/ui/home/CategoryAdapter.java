package com.example.ecommerce.ui.home;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ecommerce.R;
import com.example.ecommerce.model.Category;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Hàng chip danh mục cuộn ngang. Chip đầu tiên luôn là "Tất cả" (categoryId = null),
 * các chip sau là danh mục. Vì vậy chip ở vị trí N ứng với categories.get(N - 1).
 *
 * Adapter của RecyclerView luôn có 3 hàm bắt buộc:
 *   getItemCount      : có bao nhiêu ô
 *   onCreateViewHolder: tạo một ô trống
 *   onBindViewHolder  : đổ dữ liệu vào ô
 */
public class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.ViewHolder> {

    /** Báo cho màn hình biết người dùng chọn chip nào. */
    public interface OnCategoryClickListener {
        /** categoryId = null nghĩa là chọn "Tất cả". */
        void onCategoryClick(@Nullable String categoryId);
    }

    private final List<Category> categories = new ArrayList<>();
    private final OnCategoryClickListener listener;
    @Nullable private String selectedId;

    public CategoryAdapter(OnCategoryClickListener listener) {
        this.listener = listener;
    }

    /** Nhận danh sách mới rồi vẽ lại. */
    public void submit(List<Category> newCategories, @Nullable String selectedCategoryId) {
        categories.clear();
        categories.addAll(newCategories);
        selectedId = selectedCategoryId;
        notifyDataSetChanged();
    }

    @Override
    public int getItemCount() {
        return categories.size() + 1; // +1 cho chip "Tất cả"
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_category_chip, parent, false);
        return new ViewHolder((TextView) view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        if (position == 0) {
            String allText = holder.chip.getContext().getString(R.string.all_products);
            bindChip(holder.chip, null, allText);
        } else {
            Category category = categories.get(position - 1);
            bindChip(holder.chip, category.getId(), category.getName());
        }
    }

    private void bindChip(TextView chip, @Nullable String categoryId, String name) {
        chip.setText(name);
        chip.setSelected(Objects.equals(categoryId, selectedId)); // tô màu chip đang chọn
        chip.setOnClickListener(v -> onChipClicked(categoryId));
    }

    private void onChipClicked(@Nullable String categoryId) {
        selectedId = categoryId;
        notifyDataSetChanged();
        listener.onCategoryClick(categoryId);
    }

    /** Giữ tham chiếu tới view của một ô để dùng lại. */
    static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView chip;

        ViewHolder(TextView chip) {
            super(chip);
            this.chip = chip;
        }
    }
}
