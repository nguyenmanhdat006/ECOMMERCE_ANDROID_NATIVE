package com.example.ecommerce.ui.order;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ecommerce.databinding.ItemOrderBinding;
import com.example.ecommerce.model.Order;
import com.example.ecommerce.util.Formatters;

import java.util.ArrayList;
import java.util.List;


public class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.ViewHolder> {

    public interface OnOrderClickListener {
        void onOrderClick(Order order);

        void onRebuyClick(Order order, String productId);

        void onReviewClick(Order order);

        void onCancelClick(Order order);
    }

    private final List<Order> orders = new ArrayList<>();
    private final OnOrderClickListener listener;
    private boolean cancelEnabled = true;

    public OrderAdapter(OnOrderClickListener listener) {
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
        return new ViewHolder(ItemOrderBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        final Order order = orders.get(position);
        holder.binding.orderNumber.setText(order.orderNumber);
        holder.binding.orderStatus.setStatus(order.status);

        int count = order.orderItems.size();
        boolean isDelivering = "WAIT_DELIVER".equals(order.status);
        boolean isCompleted = "PAID".equals(order.status);
        holder.binding.orderDate.setText(Formatters.date(order.orderDate) + " · " + count + " sản phẩm");
        holder.binding.orderTotal.setText(Formatters.vnd(order.totalAmount));


        if (count > 0) {
            Order.OrderItem first = order.orderItems.get(0);
            String subtitle = "Số lượng: " + first.quantity;
            holder.binding.firstItem.bind(first.thumbnail, first.productName,
                    subtitle, Formatters.vnd(first.totalPrice));
            holder.binding.firstItem.showOrderPriceAndReviewStars(
                    Formatters.vnd(first.totalPrice), first.reviewed ? first.reviewRating : 0, !isDelivering);
        }
        if (count > 1) {
            holder.binding.moreItems.setVisibility(View.VISIBLE);
            holder.binding.moreItems.setText("và " + (count - 1) + " sản phẩm khác");
        } else {
            holder.binding.moreItems.setVisibility(View.GONE);
        }


        holder.binding.shipperBanner.setVisibility(isDelivering ? View.VISIBLE : View.GONE);
        String shipperName = order.shipperName == null ? "" : order.shipperName.trim();
        holder.binding.shipperBannerText.setText(shipperName.isEmpty()
                ? "🚚 Shipper đang giao tới bạn"
                : "🚚 Shipper " + shipperName + " đang giao tới bạn");


        holder.binding.itemCountLabel.setVisibility(isDelivering ? View.VISIBLE : View.GONE);
        holder.binding.orderTotal.setVisibility(isDelivering ? View.VISIBLE : View.GONE);
        holder.binding.actionTrack.setVisibility(isDelivering ? View.VISIBLE : View.GONE);

        boolean hasUnreviewedItem = false;
        if (order.orderItems != null) {
            for (Order.OrderItem item : order.orderItems) {
                if (item != null && !item.reviewed) {
                    hasUnreviewedItem = true;
                    break;
                }
            }
        }
        holder.binding.actionRebuy.setVisibility(isCompleted ? View.VISIBLE : View.GONE);
        holder.binding.actionReview.setVisibility(isCompleted && hasUnreviewedItem ? View.VISIBLE : View.GONE);


        boolean hasBottomRow = isDelivering || isCompleted;
        holder.binding.bottomRow.setVisibility(hasBottomRow ? View.VISIBLE : View.GONE);
        boolean isPending = "PENDING".equals(order.status);
        holder.binding.cancelRow.setVisibility(isPending ? View.VISIBLE : View.GONE);
        holder.binding.actionCancel.setEnabled(cancelEnabled);

        holder.binding.actionTrack.setOnClickListener(v -> listener.onOrderClick(order));
        holder.binding.actionRebuy.setOnClickListener(v -> {
            String pId = (order.orderItems != null && !order.orderItems.isEmpty()) ? order.orderItems.get(0).productId : null;
            listener.onRebuyClick(order, pId);
        });
        holder.binding.actionReview.setOnClickListener(v -> listener.onReviewClick(order));
        holder.binding.actionCancel.setOnClickListener(v -> listener.onCancelClick(order));
        holder.binding.getRoot().setOnClickListener(v -> listener.onOrderClick(order));
    }

    public void setCancelEnabled(boolean enabled) {
        cancelEnabled = enabled;
        notifyDataSetChanged();
    }

    @Override
    public int getItemCount() {
        return orders.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final ItemOrderBinding binding;

        ViewHolder(ItemOrderBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
