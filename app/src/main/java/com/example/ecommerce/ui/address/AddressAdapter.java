package com.example.ecommerce.ui.address;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ecommerce.R;
import com.example.ecommerce.databinding.ItemAddressBinding;
import com.example.ecommerce.model.Address;
import com.example.ecommerce.util.CheckoutSession;

import java.util.ArrayList;
import java.util.List;


public class AddressAdapter extends RecyclerView.Adapter<AddressAdapter.ViewHolder> {

    public interface OnAddressActionListener {
        void onClick(Address address);

        void onEdit(Address address);

        void onDelete(Address address);

        void onSetDefault(Address address);
    }

    private final List<Address> addresses = new ArrayList<>();
    private final OnAddressActionListener listener;

    public AddressAdapter(OnAddressActionListener listener) {
        this.listener = listener;
    }

    public void submit(List<Address> newAddresses) {
        addresses.clear();
        addresses.addAll(newAddresses);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(ItemAddressBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        final Address address = addresses.get(position);

        boolean isDefault = position == 0;
        Address selected = CheckoutSession.getSelectedAddress();
        boolean isSelected = (selected != null && selected.id.equals(address.id)) || (selected == null && isDefault);

        holder.binding.cardContainer.setBackgroundResource(isSelected ? R.drawable.bg_card_selected : R.drawable.bg_card);
        holder.binding.defaultBadge.setVisibility(isDefault ? View.VISIBLE : View.GONE);
        holder.binding.setDefaultButton.setVisibility(isDefault ? View.GONE : View.VISIBLE);
        holder.binding.deleteButton.setVisibility(isDefault ? View.GONE : View.VISIBLE);

        holder.binding.nameText.setText(address.name != null && !address.name.isEmpty() ? address.name : address.getDisplayName());
        holder.binding.phoneText.setText(address.phoneNumber);
        holder.binding.streetText.setText(address.getFullLine());

        holder.binding.cardContainer.setOnClickListener(v -> listener.onClick(address));
        holder.binding.editButton.setOnClickListener(v -> listener.onEdit(address));
        holder.binding.deleteButton.setOnClickListener(v -> listener.onDelete(address));
        holder.binding.setDefaultButton.setOnClickListener(v -> listener.onSetDefault(address));
    }

    @Override
    public int getItemCount() {
        return addresses.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final ItemAddressBinding binding;

        ViewHolder(ItemAddressBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
