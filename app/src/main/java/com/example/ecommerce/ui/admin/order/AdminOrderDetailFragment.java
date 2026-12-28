package com.example.ecommerce.ui.admin.order;

import android.os.Bundle;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.ecommerce.R;
import com.example.ecommerce.databinding.FragmentAdminOrderDetailBinding;
import com.example.ecommerce.model.Order;
import com.example.ecommerce.ui.admin.AdminNav;
import com.example.ecommerce.ui.common.ConfirmDialog;
import com.example.ecommerce.ui.common.LineItemView;
import com.example.ecommerce.util.Constants;
import com.example.ecommerce.util.Formatters;
import com.example.ecommerce.util.OrderFlow;
import com.example.ecommerce.util.Resource;
import com.example.ecommerce.viewmodel.AdminOrderViewModel;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;






public class AdminOrderDetailFragment extends Fragment {

    private FragmentAdminOrderDetailBinding binding;
    private AdminOrderViewModel viewModel;
    private String orderId;
    private Order currentOrder;
    private boolean isDeleting = false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentAdminOrderDetailBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        orderId = requireArguments().getString(Constants.ARG_ORDER_ID);
        viewModel = new ViewModelProvider(this).get(AdminOrderViewModel.class);

        setupButtons();
        viewModel.getOrder().observe(getViewLifecycleOwner(), resource -> showOrderResource(resource));
        viewModel.getActionResult().observe(getViewLifecycleOwner(), result -> showActionResult(result));

        viewModel.loadOrder(orderId);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    private void setupButtons() {
        binding.changeStatusButton.setOnClickListener(v -> chooseNewStatus());
        binding.changePaymentButton.setOnClickListener(v -> chooseNewPaymentStatus());
        binding.deleteButton.setOnClickListener(v -> confirmDelete());
    }



    private void showOrderResource(Resource<Order> resource) {
        switch (resource.status) {
            case LOADING:
                if (binding.scroll.getVisibility() != View.VISIBLE) {
                    binding.stateView.showLoading();
                }
                break;
            case SUCCESS:
                binding.stateView.hide();
                binding.scroll.setVisibility(View.VISIBLE);
                currentOrder = resource.data;
                showOrder(currentOrder);
                break;
            case ERROR:
                binding.scroll.setVisibility(View.GONE);
                binding.stateView.showProtectedError(this, resource, v -> viewModel.loadOrder(orderId));
                break;
        }
    }

    private void showOrder(Order order) {
        binding.orderNumber.setText(order.orderNumber);
        binding.orderDate.setText("Đặt ngày " + Formatters.date(order.orderDate));
        binding.orderStatus.setStatus(order.status);
        String customerName = order.customerName == null || order.customerName.trim().isEmpty()
                ? "Không rõ" : order.customerName.trim();
        binding.customerName.setText(customerName);
        binding.customerInitial.setText(customerName.substring(0, 1).toUpperCase());
        AddressParts addressParts = parseAddress(order.shippingAddress);
        binding.shippingAddress.setText(addressParts.address);
        if (addressParts.phone.isEmpty()) {
            binding.customerPhone.setText("Đặt ngày " + Formatters.date(order.orderDate));
            binding.customerCall.setVisibility(View.GONE);
            binding.customerCall.setOnClickListener(null);
        } else {
            binding.customerPhone.setText("SĐT " + addressParts.phone);
            binding.customerCall.setVisibility(View.VISIBLE);
            String dialNumber = addressParts.phone.replaceAll("[^+0-9]", "");
            binding.customerCall.setOnClickListener(v -> {
                Intent intent = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + dialNumber));
                startActivity(intent);
            });
        }
        binding.totalText.setText(Formatters.vnd(order.totalAmount));

        String methodName = "COD".equals(order.paymentMethod) ? "Thanh toán khi nhận hàng" : order.paymentMethod;
        binding.paymentMethod.setText(methodName);
        showPaymentStatus(order.paymentStatus);

        boolean hasNotes = order.notes != null && !order.notes.isEmpty();
        binding.notesRow.setVisibility(hasNotes ? View.VISIBLE : View.GONE);
        binding.notesText.setText(order.notes);

        showItems(order);


        boolean canChange = OrderFlow.nextStatuses(order.status).length > 0;
        binding.changeStatusButton.setVisibility(canChange ? View.VISIBLE : View.GONE);
        binding.deleteButton.setVisibility(OrderFlow.canDelete(order.status) ? View.VISIBLE : View.GONE);
    }

    private AddressParts parseAddress(@Nullable String rawAddress) {
        String raw = rawAddress == null ? "" : rawAddress.trim();
        String[] parts = raw.split("\\s[-–]\\s");
        if (parts.length >= 3) {
            StringBuilder address = new StringBuilder(parts[2].trim());
            for (int i = 3; i < parts.length; i++) {
                address.append(" - ").append(parts[i].trim());
            }
            return new AddressParts(parts[1].trim(), address.toString());
        }
        if (parts.length == 2) {
            if (parts[0].trim().matches("\\+?[0-9][0-9\\s().-]{7,}")) {
                return new AddressParts(parts[0].trim(), parts[1].trim());
            }
            return new AddressParts("", parts[1].trim());
        }
        return new AddressParts("", raw);
    }

    private static class AddressParts {
        final String phone;
        final String address;

        AddressParts(String phone, String address) {
            this.phone = phone == null ? "" : phone;
            this.address = address == null || address.isEmpty() ? "Chưa có địa chỉ nhận hàng" : address;
        }
    }


    private void showPaymentStatus(String code) {
        int textColor = R.color.text_secondary;
        int backColor = R.color.gray_fill;
        if ("UNPAID".equals(code)) {
            textColor = R.color.warning;
            backColor = R.color.warning_bg;
        } else if ("PAID".equals(code)) {
            textColor = R.color.success;
            backColor = R.color.success_bg;
        } else if ("FAILED".equals(code)) {
            textColor = R.color.danger;
            backColor = R.color.danger_bg;
        }
        binding.paymentStatus.setCustom(OrderFlow.paymentLabel(code), textColor, backColor);
    }


    private void showItems(Order order) {
        binding.itemsContainer.removeAllViews();
        for (int i = 0; i < order.orderItems.size(); i++) {
            Order.OrderItem item = order.orderItems.get(i);
            LineItemView line = new LineItemView(requireContext());
            line.bind(item.thumbnail, item.productName, "Số lượng: " + item.quantity,
                    Formatters.vnd(item.totalPrice));
            if (i > 0) {
                int gap = (int) (12 * getResources().getDisplayMetrics().density);
                line.setPadding(0, gap, 0, 0);
            }
            binding.itemsContainer.addView(line);
        }
    }




    private void chooseNewStatus() {
        final String[] nextStatuses = OrderFlow.nextStatuses(currentOrder.status);
        String[] labels = new String[nextStatuses.length];
        for (int i = 0; i < nextStatuses.length; i++) {
            labels[i] = OrderFlow.statusLabel(nextStatuses[i]);
        }
        AlertDialog dialog = new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Chuyển đơn sang trạng thái")
                .setItems(labels, (d, which) -> applyNewStatus(nextStatuses[which]))
                .create();
        dialog.setOnShowListener(d -> {
            if (dialog.getWindow() != null) {
                dialog.getWindow().setBackgroundDrawableResource(android.R.color.white);
            }
        });
        dialog.show();
    }


    private void applyNewStatus(final String newStatus) {
        String currentLabel = OrderFlow.statusLabel(currentOrder.status);
        String targetLabel = OrderFlow.statusLabel(newStatus);
        String message = "Bạn có chắc chắn muốn chuyển trạng thái đơn hàng từ '" + currentLabel + "' sang '" + targetLabel + "'?";
        if ("CANCELED".equals(newStatus) || "REFUND".equals(newStatus)) {
            message += "\n(Số lượng sản phẩm sẽ được cộng trả lại vào kho).";
        }
        ConfirmDialog.show(requireContext(), "Xác nhận đổi trạng thái", message,
                "Xác nhận", false, () -> viewModel.changeStatus(orderId, newStatus));
    }



    private void chooseNewPaymentStatus() {
        final String[] statuses = OrderFlow.PAYMENT_STATUSES;
        String[] labels = new String[statuses.length];
        for (int i = 0; i < statuses.length; i++) {
            labels[i] = OrderFlow.paymentLabel(statuses[i]);
        }
        AlertDialog dialog = new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Cập nhật trạng thái thanh toán")
                .setItems(labels, (d, which) -> {
                    String chosen = statuses[which];
                    if (!chosen.equals(currentOrder.paymentStatus)) {
                        String currentLabel = OrderFlow.paymentLabel(currentOrder.paymentStatus);
                        String targetLabel = OrderFlow.paymentLabel(chosen);
                        ConfirmDialog.show(requireContext(), "Xác nhận thanh toán",
                                "Đổi trạng thái thanh toán từ '" + currentLabel + "' sang '" + targetLabel + "'?",
                                "Xác nhận", false, () -> viewModel.changePaymentStatus(orderId, chosen));
                    }
                })
                .create();
        dialog.setOnShowListener(d -> {
            if (dialog.getWindow() != null) {
                dialog.getWindow().setBackgroundDrawableResource(android.R.color.white);
            }
        });
        dialog.show();
    }



    private void confirmDelete() {
        ConfirmDialog.show(requireContext(), "Xóa đơn hàng?", "Đơn hàng này sẽ bị xóa vĩnh viễn.",
                "Xóa", true, () -> {
                    isDeleting = true;
                    viewModel.deleteOrder(orderId);
                });
    }



    private void showActionResult(@Nullable Resource<String> result) {
        if (result == null) {
            return;
        }
        switch (result.status) {
            case LOADING:
                setButtonsEnabled(false);
                break;
            case SUCCESS:
                viewModel.clearActionResult();
                Toast.makeText(requireContext(), result.data, Toast.LENGTH_SHORT).show();
                if (isDeleting) {
                    AdminNav.backWithChange(this);
                } else {
                    setButtonsEnabled(true);
                    AdminNav.markChanged(this);
                    viewModel.loadOrder(orderId);
                }
                break;
            case ERROR:
                isDeleting = false;
                viewModel.clearActionResult();
                setButtonsEnabled(true);
                Toast.makeText(requireContext(), result.message, Toast.LENGTH_LONG).show();
                break;
        }
    }

    private void setButtonsEnabled(boolean enabled) {
        binding.changeStatusButton.setEnabled(enabled);
        binding.changePaymentButton.setEnabled(enabled);
        binding.deleteButton.setEnabled(enabled);
    }
}
