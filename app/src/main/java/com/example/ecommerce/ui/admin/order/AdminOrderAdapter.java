package com.example.ecommerce.ui.admin.order;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ecommerce.databinding.ItemAdminOrderBinding;
import com.example.ecommerce.model.Order;
import com.example.ecommerce.util.Formatters;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;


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
        holder.binding.orderDate.setText(timeAgo(order.orderDate));
        int itemCount = order.orderItems == null ? 0 : order.orderItems.size();
        holder.binding.customerName.setText(customerOf(order) + " · " + itemCount + " sản phẩm");
        holder.binding.orderMeta.setText(addressOf(order) + paymentMethodOf(order));
        holder.binding.orderTotal.setText(Formatters.vnd(order.totalAmount));
        holder.itemView.setOnClickListener(v -> listener.onOrderClick(order));
    }


    private String customerOf(Order order) {
        if (order.customerName == null || order.customerName.trim().isEmpty()) {
            return "Không rõ";
        }
        return order.customerName;
    }

    private String addressOf(Order order) {
        if (order.shippingAddress == null || order.shippingAddress.trim().isEmpty()) return "";
        String[] parts = order.shippingAddress.split("\\s[-–]\\s");
        String address = parts.length >= 3 ? parts[parts.length - 1].trim() : order.shippingAddress.trim();
        return address;
    }

    private String paymentMethodOf(Order order) {
        if (order.paymentMethod == null || order.paymentMethod.trim().isEmpty()) return "";
        String prefix = addressOf(order).isEmpty() ? "" : " · ";
        return prefix + order.paymentMethod;
    }

    private String timeAgo(String isoDate) {
        if (isoDate == null || isoDate.length() < 10) return "";
        Date date = parseDate(isoDate);
        if (date == null) return Formatters.date(isoDate);
        long minutes = (System.currentTimeMillis() - date.getTime()) / 60000L;
        if (minutes < 0) return Formatters.date(isoDate);
        if (minutes < 60) return Math.max(1, minutes) + " phút trước";
        long hours = minutes / 60;
        if (hours < 24) return hours + " giờ trước";
        return Formatters.date(isoDate);
    }

    private Date parseDate(String isoDate) {
        String[] patterns = {"yyyy-MM-dd'T'HH:mm:ss.SSSXXX", "yyyy-MM-dd'T'HH:mm:ssXXX"};
        for (String pattern : patterns) {
            try {
                return new SimpleDateFormat(pattern, Locale.US).parse(isoDate);
            } catch (ParseException ignored) {
            }
        }
        return null;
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
