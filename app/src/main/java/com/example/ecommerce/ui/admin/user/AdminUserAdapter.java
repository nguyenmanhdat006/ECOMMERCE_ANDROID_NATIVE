package com.example.ecommerce.ui.admin.user;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ecommerce.R;
import com.example.ecommerce.databinding.ItemAdminUserBinding;
import com.example.ecommerce.model.User;

import java.util.ArrayList;
import java.util.List;

final class AdminUserAdapter extends RecyclerView.Adapter<AdminUserAdapter.Holder> {

    interface OnUserClick {
        void onClick(User user);
    }

    private final List<User> users = new ArrayList<>();
    private final OnUserClick onUserClick;

    AdminUserAdapter(OnUserClick onUserClick) {
        this.onUserClick = onUserClick;
    }

    void showUsers(List<User> newUsers) {
        users.clear();
        users.addAll(newUsers);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        return new Holder(ItemAdminUserBinding.inflate(inflater, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        User user = users.get(position);
        Context context = holder.itemView.getContext();
        String name = user.getFullName();
        holder.binding.userName.setText(name);
        holder.binding.userEmail.setText(user.email);
        holder.binding.userEmail.setVisibility(name != null && name.equals(user.email)
                ? View.GONE : View.VISIBLE);

        boolean locked = Boolean.FALSE.equals(user.enabled);
        boolean shipper = "SHIPPER".equalsIgnoreCase(user.role);
        String role = locked ? "Đã khóa" : user.isAdmin() ? "Admin" : shipper ? "Shipper" : "Khách";
        int background = locked ? R.color.danger_bg : user.isAdmin() ? R.color.text_primary
                : shipper ? R.color.success_bg : R.color.primary_light;
        int foreground = locked ? R.color.danger : user.isAdmin() ? R.color.white
                : shipper ? R.color.success : R.color.primary_dark;
        holder.binding.userStatus.setText(role);
        holder.binding.userStatus.setBackgroundTintList(android.content.res.ColorStateList.valueOf(context.getColor(background)));
        holder.binding.userStatus.setTextColor(context.getColor(foreground));
        holder.binding.avatar.setText(android.text.TextUtils.isEmpty(name) ? "?" : name.substring(0, 1).toUpperCase(java.util.Locale.ROOT));
        holder.binding.avatar.setBackgroundTintList(android.content.res.ColorStateList.valueOf(
                context.getColor(locked ? R.color.gray_fill : user.isAdmin() ? R.color.text_primary :
                        shipper ? R.color.banner_yellow : position % 2 == 0 ? R.color.primary : R.color.primary_light)));
        holder.binding.avatar.setTextColor(context.getColor(!locked && (user.isAdmin() || (!shipper && position % 2 == 0))
                ? R.color.white : R.color.text_primary));
        holder.binding.userName.setAlpha(locked ? 0.55f : 1f);
        holder.itemView.setOnClickListener(v -> onUserClick.onClick(user));
    }

    @Override
    public int getItemCount() {
        return users.size();
    }

    static final class Holder extends RecyclerView.ViewHolder {
        final ItemAdminUserBinding binding;

        Holder(ItemAdminUserBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
