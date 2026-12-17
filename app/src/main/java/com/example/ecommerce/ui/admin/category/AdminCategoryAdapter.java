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

    private final List<Row> rows = new ArrayList<>();
    private final OnRowClick edit;
    @Nullable private final OnRowClick openTypes;

    AdminCategoryAdapter(OnRowClick edit, @Nullable OnRowClick openTypes) {
        this.edit = edit;
        this.openTypes = openTypes;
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
        holder.itemView.setOnClickListener(v -> edit.onClick(row));
        holder.binding.editButton.setOnClickListener(v -> edit.onClick(row));
        if (openTypes == null) {
            holder.binding.typesButton.setVisibility(View.GONE);
        } else {
            holder.binding.typesButton.setOnClickListener(v -> openTypes.onClick(row));
        }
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
