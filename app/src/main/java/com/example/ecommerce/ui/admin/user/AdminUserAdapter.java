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

        int state = Boolean.TRUE.equals(user.enabled)
                ? R.string.admin_user_enabled : R.string.admin_user_disabled;
        holder.binding.userStatus.setText(context.getString(R.string.admin_user_summary,
                user.isAdmin() ? "ADMIN" : "USER", context.getString(state)));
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
