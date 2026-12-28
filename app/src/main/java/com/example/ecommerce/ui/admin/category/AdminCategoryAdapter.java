package com.example.ecommerce.ui.admin.category;

import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ecommerce.R;
import com.example.ecommerce.databinding.ItemAdminCategoryBinding;

import java.util.ArrayList;
import java.util.List;

/** Hiển thị thông tin danh mục và các thao tác cho từng dòng. */
final class AdminCategoryAdapter extends RecyclerView.Adapter<AdminCategoryAdapter.Holder> {

    interface OnRowClick {
        void onClick(Row row);
    }

    static final class Row {
        List<com.example.ecommerce.model.Category.CategoryType> types = new ArrayList<>();
        final String id;
        final String name;
        final String code;
        final String description;

        Row(String id, String name, String code, String description) {
            this.id = id;
            this.name = name;
            this.code = code;
            this.description = description;
        }
    }

    private String expandedId;
    interface OnTypeClick {
        void onClick(Row category, @Nullable String typeId);
    }

    private final OnTypeClick editType;

    private final List<Row> rows = new ArrayList<>();
    private final OnRowClick edit;
    @Nullable private final OnRowClick openTypes;

    AdminCategoryAdapter(OnRowClick edit, @Nullable OnRowClick openTypes, OnTypeClick editType) {
        this.edit = edit;
        this.openTypes = openTypes;
        this.editType = editType;
    }

    void showRows(List<Row> newRows) {
        rows.clear();
        rows.addAll(newRows);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        return new Holder(ItemAdminCategoryBinding.inflate(inflater, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        Row row = rows.get(position);
        holder.binding.name.setText(row.name);
        holder.binding.code.setText(holder.itemView.getContext().getString(R.string.admin_category_code, row.code));
        holder.binding.code.setVisibility(TextUtils.isEmpty(row.code) ? View.GONE : View.VISIBLE);
        String description = row.description == null ? "" : row.description.trim();
        boolean showDescription = !description.isEmpty() && !description.equalsIgnoreCase(row.name);
        holder.binding.description.setText(description);
        holder.binding.description.setVisibility(showDescription ? View.VISIBLE : View.GONE);
        holder.itemView.setOnClickListener(v -> {
            if (openTypes == null) edit.onClick(row);
            else openTypes.onClick(row);
        });
        holder.binding.editButton.setOnClickListener(v -> edit.onClick(row));
        holder.binding.typesButton.setVisibility(openTypes == null ? View.GONE : View.VISIBLE);
        holder.binding.typeChips.removeAllViews();
        boolean expanded = openTypes != null && row.id != null && row.id.equals(expandedId);
        holder.binding.typePanel.setVisibility(expanded ? View.VISIBLE : View.GONE);
        if (openTypes == null) return;

        holder.binding.code.setVisibility(View.VISIBLE);
        holder.binding.code.setText((TextUtils.isEmpty(row.code) ? "" : "Mã " + row.code + " · ")
                + row.types.size() + " loại");
        holder.binding.description.setVisibility(View.GONE);
        holder.binding.typesButton.setRotation(expanded ? -90 : 90);
        holder.binding.typesButton.setContentDescription(expanded ? "Thu gọn" : "Xem loại sản phẩm");
        holder.binding.typesButton.setOnClickListener(v -> {
            expandedId = expanded ? null : row.id;
            notifyDataSetChanged();
        });
        if (expanded) {
            for (com.example.ecommerce.model.Category.CategoryType type : row.types) {
                if (type != null && !TextUtils.isEmpty(type.id)) {
                    addChip(holder, type.name, () -> editType.onClick(row, type.id));
                }
            }
            addChip(holder, "+ Thêm loại", () -> editType.onClick(row, null));
        }
    }

    private void addChip(Holder holder, String title, Runnable action) {
        com.google.android.material.chip.Chip chip = new com.google.android.material.chip.Chip(holder.itemView.getContext());
        chip.setText(title);
        chip.setTextSize(13);
        chip.setChipBackgroundColorResource(R.color.background);
        chip.setTextColor(holder.itemView.getContext().getColor("+ Thêm loại".equals(title) ? R.color.primary : R.color.text_primary));
        chip.setOnClickListener(v -> action.run());
        holder.binding.typeChips.addView(chip);
    }

    @Override
    public int getItemCount() {
        return rows.size();
    }

    static final class Holder extends RecyclerView.ViewHolder {
        final ItemAdminCategoryBinding binding;

        Holder(ItemAdminCategoryBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
