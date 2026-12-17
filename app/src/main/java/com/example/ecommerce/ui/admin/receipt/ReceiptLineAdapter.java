package com.example.ecommerce.ui.admin.receipt;

import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ecommerce.databinding.ItemReceiptLineBinding;
import com.example.ecommerce.model.Receipt;

import java.util.List;

// Các dòng trong form phiếu nhập. Mỗi dòng có 2 ô nhập (số lượng, giá vốn).
// Người dùng gõ tới đâu, số liệu được ghi thẳng vào đối tượng Receipt.Item của dòng đó.
public class ReceiptLineAdapter extends RecyclerView.Adapter<ReceiptLineAdapter.ViewHolder> {

    public interface Listener {
        void onLineChanged();               // số lượng hoặc giá vốn vừa đổi → tính lại tổng tiền
        void onRemoveLine(int position);    // bấm nút xóa dòng
    }

    private final List<Receipt.Item> lines;  // danh sách này nằm trong ViewModel, adapter chỉ hiển thị
    private final Listener listener;

    public ReceiptLineAdapter(List<Receipt.Item> lines, Listener listener) {
        this.lines = lines;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        return new ViewHolder(ItemReceiptLineBinding.inflate(inflater, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        final Receipt.Item item = lines.get(position);
        holder.binding.lineName.setText(item.productName);
        holder.binding.lineVariant.setText(item.variantText());

        // Gỡ ô nhập cũ khỏi dòng trước (dòng được tái sử dụng), điền số mới rồi mới gắn lại bộ lắng nghe
        holder.removeWatchers();
        holder.binding.quantityInput.setText(item.quantity > 0 ? String.valueOf(item.quantity) : "");
        holder.binding.costInput.setText(item.unitCost > 0 ? numberText(item.unitCost) : "");

        holder.quantityWatcher = new SimpleTextWatcher() {
            @Override
            void onChanged(String text) {
                item.quantity = parseInt(text);
                listener.onLineChanged();
            }
        };
        holder.costWatcher = new SimpleTextWatcher() {
            @Override
            void onChanged(String text) {
                item.unitCost = parseDouble(text);
                listener.onLineChanged();
            }
        };
        holder.binding.quantityInput.addTextChangedListener(holder.quantityWatcher);
        holder.binding.costInput.addTextChangedListener(holder.costWatcher);

        holder.binding.removeButton.setOnClickListener(v -> {
            int current = holder.getBindingAdapterPosition();
            if (current != RecyclerView.NO_POSITION) {
                listener.onRemoveLine(current);
            }
        });
    }

    @Override
    public int getItemCount() {
        return lines.size();
    }

    // 90000.0 → "90000" (bỏ phần thập phân thừa)
    private String numberText(double value) {
        if (value == Math.floor(value)) {
            return String.valueOf((long) value);
        }
        return String.valueOf(value);
    }

    private int parseInt(String text) {
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            return 0; // ô trống hoặc không phải số thì coi là 0
        }
    }

    private double parseDouble(String text) {
        try {
            return Double.parseDouble(text.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    // Bộ lắng nghe ô nhập chỉ quan tâm "chữ vừa đổi thành gì"
    abstract static class SimpleTextWatcher implements TextWatcher {
        abstract void onChanged(String text);

        @Override
        public void beforeTextChanged(CharSequence s, int start, int count, int after) {
        }

        @Override
        public void onTextChanged(CharSequence s, int start, int before, int count) {
        }

        @Override
        public void afterTextChanged(Editable s) {
            onChanged(s.toString());
        }
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final ItemReceiptLineBinding binding;
        SimpleTextWatcher quantityWatcher;
        SimpleTextWatcher costWatcher;

        ViewHolder(ItemReceiptLineBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void removeWatchers() {
            if (quantityWatcher != null) {
                binding.quantityInput.removeTextChangedListener(quantityWatcher);
            }
            if (costWatcher != null) {
                binding.costInput.removeTextChangedListener(costWatcher);
            }
        }
    }
}