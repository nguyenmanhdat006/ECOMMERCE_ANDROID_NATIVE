package com.example.ecommerce.ui.admin.receipt;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ecommerce.R;
import com.example.ecommerce.databinding.ItemReceiptBinding;
import com.example.ecommerce.model.Receipt;
import com.example.ecommerce.util.Formatters;

import java.util.ArrayList;
import java.util.List;


public class ReceiptAdapter extends RecyclerView.Adapter<ReceiptAdapter.ViewHolder> {

    public interface OnReceiptClickListener {
        void onReceiptClick(Receipt receipt);
    }

    private final List<Receipt> receipts = new ArrayList<>();
    private final OnReceiptClickListener listener;

    public ReceiptAdapter(OnReceiptClickListener listener) {
        this.listener = listener;
    }

    public void submit(List<Receipt> newReceipts) {
        receipts.clear();
        receipts.addAll(newReceipts);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        return new ViewHolder(ItemReceiptBinding.inflate(inflater, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        final Receipt receipt = receipts.get(position);
        holder.binding.receiptNumber.setText(receipt.receiptNumber);
        showStatus(holder, receipt.status);
        holder.binding.supplierName.setText(receipt.supplierName);
        holder.binding.receiptDate.setText("Ngày nhập " + Formatters.date(receipt.receiptDate));
        int totalQuantity = 0;
        int lineCount = receipt.items == null ? 0 : receipt.items.size();
        if (receipt.items != null) {
            for (Receipt.Item item : receipt.items) {
                if (item != null) {
                    totalQuantity += item.quantity;
                }
            }
        }
        holder.binding.itemCount.setText(lineCount + " dòng  ·  " + totalQuantity + " sản phẩm");
        holder.binding.receiptTotal.setText(Formatters.vnd(receipt.totalAmount));
        holder.itemView.setOnClickListener(v -> listener.onReceiptClick(receipt));
    }


    static void showStatus(ViewHolder holder, String status) {
        setStatusBadge(holder.binding.receiptStatus, status);
    }

    static void setStatusBadge(com.example.ecommerce.ui.common.OrderStatusView badge, String status) {
        int textColor = R.color.text_secondary;
        int backColor = R.color.gray_fill;
        if (Receipt.PENDING.equals(status)) {
            textColor = R.color.warning;
            backColor = R.color.warning_bg;
        } else if (Receipt.APPROVED.equals(status)) {
            textColor = R.color.success;
            backColor = R.color.success_bg;
        } else if (Receipt.CANCELLED.equals(status)) {
            textColor = R.color.danger;
            backColor = R.color.danger_bg;
        }
        badge.setCustom(Receipt.statusLabel(status), textColor, backColor);
    }

    @Override
    public int getItemCount() {
        return receipts.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final ItemReceiptBinding binding;

        ViewHolder(ItemReceiptBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
