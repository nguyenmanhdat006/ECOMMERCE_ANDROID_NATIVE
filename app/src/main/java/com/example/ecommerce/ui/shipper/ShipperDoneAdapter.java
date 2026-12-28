package com.example.ecommerce.ui.shipper;

import android.content.Context;
import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ecommerce.R;
import com.example.ecommerce.databinding.ItemShipperDoneBinding;
import com.example.ecommerce.model.ShipperOrder;
import com.example.ecommerce.util.Formatters;

import java.util.ArrayList;
import java.util.List;

// Danh sách ở tab "Đã xong": PAID = giao thành công (✓ xanh), REFUND = khách không nhận (✕ đỏ)
public class ShipperDoneAdapter extends RecyclerView.Adapter<ShipperDoneAdapter.ViewHolder> {

    private final List<ShipperOrder> orders = new ArrayList<>();

    public void submit(List<ShipperOrder> newOrders) {
        orders.clear();
        orders.addAll(newOrders);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        return new ViewHolder(ItemShipperDoneBinding.inflate(inflater, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ShipperOrder order = orders.get(position);
        ItemShipperDoneBinding b = holder.binding;
        Context context = b.getRoot().getContext();

        b.orderNumber.setText(order.orderNumber);
        b.amount.setText(Formatters.vnd(order.totalAmount));
        String time = ShipperText.timeOfDay(order.updatedAt);

        if ("PAID".equals(order.status)) {
            // Giao thành công: "Hoàng Nam · Q. Tây Hồ · 13:40", số tiền xanh
            b.resultBox.setBackgroundTintList(ContextCompat.getColorStateList(context, R.color.success_bg));
            b.resultIcon.setImageResource(R.drawable.ic_check);
            b.resultIcon.setColorFilter(ContextCompat.getColor(context, R.color.success));
            b.subLine.setText(order.customerName + " · " + ShipperText.district(order) + " · " + time);
            b.subLine.setTextColor(ContextCompat.getColor(context, R.color.text_secondary));
            b.amount.setTextColor(ContextCompat.getColor(context, R.color.success));
            b.amount.setPaintFlags(b.amount.getPaintFlags() & ~Paint.STRIKE_THRU_TEXT_FLAG);
        } else {
            // Khách không nhận: hiện lý do màu đỏ, số tiền xám gạch ngang (không thu được)
            b.resultBox.setBackgroundTintList(ContextCompat.getColorStateList(context, R.color.danger_bg));
            b.resultIcon.setImageResource(R.drawable.ic_close);
            b.resultIcon.setColorFilter(ContextCompat.getColor(context, R.color.danger));
            String reason = order.deliveryNote;
            if (reason == null || reason.trim().isEmpty()) {
                reason = "Khách không nhận";
            }
            b.subLine.setText(reason + " · " + time);
            b.subLine.setTextColor(ContextCompat.getColor(context, R.color.danger));
            b.amount.setTextColor(ContextCompat.getColor(context, R.color.text_hint));
            b.amount.setPaintFlags(b.amount.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
        }

        // Dòng cuối không cần vạch ngăn
        if (position == orders.size() - 1) {
            b.divider.setVisibility(View.GONE);
        } else {
            b.divider.setVisibility(View.VISIBLE);
        }
    }

    @Override
    public int getItemCount() {
        return orders.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final ItemShipperDoneBinding binding;

        ViewHolder(ItemShipperDoneBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
