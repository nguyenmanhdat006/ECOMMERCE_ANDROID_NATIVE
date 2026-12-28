package com.example.ecommerce.ui.shipper;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ecommerce.R;
import com.example.ecommerce.databinding.ItemShipperAvailableBinding;
import com.example.ecommerce.model.ShipperOrder;
import com.example.ecommerce.util.Formatters;

import java.util.ArrayList;
import java.util.List;

// Một thẻ đơn chờ lấy. Thẻ có 3 kiểu: bình thường, đang gửi yêu cầu nhận, đã bị người khác nhận (mờ)
public class ShipperAvailableAdapter extends RecyclerView.Adapter<ShipperAvailableAdapter.ViewHolder> {

    public interface Listener {
        void onClaim(ShipperOrder order);

        boolean isTaken(ShipperOrder order);

        boolean isClaiming(ShipperOrder order);
    }

    private final List<ShipperOrder> orders = new ArrayList<>();
    private final Listener listener;

    public ShipperAvailableAdapter(Listener listener) {
        this.listener = listener;
    }

    public void submit(List<ShipperOrder> newOrders) {
        orders.clear();
        orders.addAll(newOrders);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        return new ViewHolder(ItemShipperAvailableBinding.inflate(inflater, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ShipperOrder order = orders.get(position);
        ItemShipperAvailableBinding b = holder.binding;

        b.orderNumber.setText(order.orderNumber);
        b.address.setText(ShipperText.shortAddress(order));
        b.customerLine.setText(order.customerName + " · " + order.itemCount + " sản phẩm");
        b.collectAmount.setText(Formatters.vnd(order.amountToCollect));
        if (order.amountToCollect > 0) {
            b.collectLabel.setText("Cần thu (COD)");
        } else {
            b.collectLabel.setText("Đã thanh toán");
        }

        if (listener.isTaken(order)) {
            showTaken(b);
        } else {
            showNormal(b, order, listener.isClaiming(order));
        }

        b.claimButton.setOnClickListener(v -> listener.onClaim(order));
    }

    @Override
    public int getItemCount() {
        return orders.size();
    }

    private void showNormal(ItemShipperAvailableBinding b, ShipperOrder order, boolean claiming) {
        Context context = b.getRoot().getContext();
        b.card.setAlpha(1f);

        b.timeBadge.setText(ShipperText.confirmedAgo(order));
        b.timeBadge.setTextColor(ContextCompat.getColor(context, R.color.warning));
        b.timeBadge.setBackgroundTintList(ContextCompat.getColorStateList(context, R.color.warning_bg));
        b.collectAmount.setTextColor(ContextCompat.getColor(context, R.color.success));

        b.claimButton.setEnabled(!claiming);
        b.claimButton.setBackgroundTintList(ContextCompat.getColorStateList(context, R.color.primary));
        b.claimButton.setTextColor(ContextCompat.getColor(context, R.color.white));
        if (claiming) {
            b.claimButton.setText("Đang nhận...");
        } else {
            b.claimButton.setText("Nhận đơn");
        }
    }

    private void showTaken(ItemShipperAvailableBinding b) {
        Context context = b.getRoot().getContext();
        int gray = ContextCompat.getColor(context, R.color.text_hint);
        b.card.setAlpha(0.6f);

        b.timeBadge.setText("Vừa có người nhận");
        b.timeBadge.setTextColor(gray);
        b.timeBadge.setBackgroundTintList(ContextCompat.getColorStateList(context, R.color.gray_fill));
        b.collectAmount.setTextColor(gray);

        b.claimButton.setEnabled(false);
        b.claimButton.setText("Đã có người nhận");
        b.claimButton.setBackgroundTintList(ContextCompat.getColorStateList(context, R.color.stroke));
        b.claimButton.setTextColor(gray);
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final ItemShipperAvailableBinding binding;

        ViewHolder(ItemShipperAvailableBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
