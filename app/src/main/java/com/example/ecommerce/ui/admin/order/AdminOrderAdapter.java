package com.example.ecommerce.ui.admin.order;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ecommerce.databinding.ItemAdminOrderBinding;
import com.example.ecommerce.model.Order;
import com.example.ecommerce.util.Formatters;

import java.util.ArrayList;
import java.util.List;

// Một đơn trong danh sách quản trị: mã đơn, trạng thái, khách hàng, ngày đặt, số sản phẩm, tổng tiền.
public class AdminOrderAdapter extends RecyclerView.Adapter<AdminOrderAdapter.ViewHolder> {

    public interface OnOrderClickListener {
        void onOrderClick(Order order);
    }

    private final List<Order> orders = new ArrayList<>();
    private final OnOrderClickListener listener;

    public AdminOrderAdapter(OnOrderClickListener listener) {
        this.listener = listener;
    }

    public void submit(List<Order> newOrders) {
        orders.clear();
        orders.addAll(newOrders);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        return new ViewHolder(ItemAdminOrderBinding.inflate(inflater, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        final Order order = orders.get(position);
        holder.binding.orderNumber.setText(order.orderNumber);
        holder.binding.orderStatus.setStatus(order.status);
        holder.binding.customerName.setText("Khách hàng: " + customerOf(order));
        holder.binding.orderDate.setText("Đặt ngày " + Formatters.date(order.orderDate));
        holder.binding.itemCount.setText(order.orderItems.size() + " sản phẩm");
        holder.binding.orderTotal.setText(Formatters.vnd(order.totalAmount));
        holder.itemView.setOnClickListener(v -> listener.onOrderClick(order));
    }

    // Đơn nào backend không trả tên khách thì ghi chung là "Không rõ"
    private String customerOf(Order order) {
        if (order.customerName == null || order.customerName.trim().isEmpty()) {
            return "Không rõ";
        }
        return order.customerName;
    }

    @Override
    public int getItemCount() {
        return orders.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final ItemAdminOrderBinding binding;

        ViewHolder(ItemAdminOrderBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}