package com.example.ecommerce.ui.cart;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ecommerce.databinding.ItemCartBinding;
import com.example.ecommerce.databinding.ItemCartLineEndBinding;
import com.example.ecommerce.model.CartItem;
import com.example.ecommerce.util.Formatters;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;





public class CartAdapter extends RecyclerView.Adapter<CartAdapter.ViewHolder> {

    public interface OnCartActionListener {
        void onItemClick(CartItem item);

        void onQuantityChanged(CartItem item, int newQuantity);

        void onRemove(CartItem item);

        void onSelectionChanged();
    }

    private final List<CartItem> items = new ArrayList<>();
    private final OnCartActionListener listener;
    private final Set<String> selectedIds = new HashSet<>();

    public CartAdapter(OnCartActionListener listener) {
        this.listener = listener;
    }

    public void submit(List<CartItem> newItems) {
        Set<String> currentIds = new HashSet<>();
        for (CartItem item : newItems) {
            currentIds.add(item.id);
            if (!selectedIds.contains(item.id)) selectedIds.add(item.id);
        }
        selectedIds.retainAll(currentIds);
        items.clear();
        items.addAll(newItems);
        notifyDataSetChanged();
    }


    public CartItem itemAt(int position) {
        return items.get(position);
    }

    public boolean isSelected(CartItem item) { return selectedIds.contains(item.id); }

    public void setAllSelected(boolean selected) {
        selectedIds.clear();
        if (selected) for (CartItem item : items) selectedIds.add(item.id);
        notifyDataSetChanged();
        listener.onSelectionChanged();
    }

    public boolean areAllSelected() { return !items.isEmpty() && selectedIds.size() == items.size(); }

    public List<CartItem> getSelectedItems() {
        List<CartItem> result = new ArrayList<>();
        for (CartItem item : items) if (isSelected(item)) result.add(item);
        return result;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        ItemCartBinding binding = ItemCartBinding.inflate(inflater, parent, false);

        ItemCartLineEndBinding end = ItemCartLineEndBinding.inflate(inflater, binding.lineItem.getEndContainer(), true);
        return new ViewHolder(binding, end);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        final CartItem item = items.get(position);

        holder.binding.lineItem.bind(item.product.getCoverUrl(), item.product.getName(),
                item.getVariantLabel(), Formatters.vnd(item.product.getPrice()));

        holder.binding.itemSelected.setButtonTintList(null);
        holder.binding.itemSelected.setOnCheckedChangeListener(null);
        holder.binding.itemSelected.setChecked(isSelected(item));
        holder.binding.itemSelected.setOnCheckedChangeListener((button, checked) -> {
            if (checked) selectedIds.add(item.id); else selectedIds.remove(item.id);
            listener.onSelectionChanged();
        });


        holder.end.cartStepper.setOnQuantityChangeListener(null);
        holder.end.cartStepper.setMax(Math.max(1, item.productVariant.getStockQuantity()));
        holder.end.cartStepper.setQuantity(item.quantity);
        holder.end.cartStepper.setOnQuantityChangeListener(
                quantity -> listener.onQuantityChanged(item, quantity));

        holder.end.cartDelete.setOnClickListener(v -> listener.onRemove(item));
        holder.binding.getRoot().setOnClickListener(v -> listener.onItemClick(item));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final ItemCartBinding binding;
        final ItemCartLineEndBinding end;

        ViewHolder(ItemCartBinding binding, ItemCartLineEndBinding end) {
            super(binding.getRoot());
            this.binding = binding;
            this.end = end;
        }
    }
}
