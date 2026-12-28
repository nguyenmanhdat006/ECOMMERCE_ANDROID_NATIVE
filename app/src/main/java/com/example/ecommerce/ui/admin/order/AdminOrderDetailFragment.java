package com.example.ecommerce.ui.admin.order;

import android.os.Bundle;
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

// B3.2 Chi tiết đơn và đổi trạng thái (Admin): thông tin khách, sản phẩm, nút "Đổi trạng thái đơn"
//      (hộp chọn chỉ hiện các trạng thái kế tiếp hợp lệ theo luồng của backend).
// B3.3 Đổi trạng thái thanh toán: hộp chọn UNPAID, PAID, FAILED, REFUND (không có màn riêng).
// B3.4 Xóa đơn: nút Xóa có hỏi xác nhận, chỉ hiện khi đơn đã hủy hoặc hoàn trả.
// Thứ tự trong file: dựng màn hình → chuẩn bị giao diện → nhận dữ liệu → người dùng bấm.
public class AdminOrderDetailFragment extends Fragment {

    private FragmentAdminOrderDetailBinding binding;
    private AdminOrderViewModel viewModel;
    private String orderId;
    private Order currentOrder;     // đơn đang hiển thị
    private boolean isDeleting = false; // thao tác đang chạy là xóa đơn (xong thì thoát màn hình)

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

    // ---------------------------------------------------------------- hiển thị đơn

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
        binding.customerName.setText(order.customerName == null ? "Không rõ" : order.customerName);
        binding.shippingAddress.setText(order.shippingAddress);
        binding.totalText.setText(Formatters.vnd(order.totalAmount));

        String methodName = "COD".equals(order.paymentMethod) ? "Thanh toán khi nhận hàng" : order.paymentMethod;
        binding.paymentMethod.setText(methodName);
        showPaymentStatus(order.paymentStatus);

        boolean hasNotes = order.notes != null && !order.notes.isEmpty();
        binding.notesRow.setVisibility(hasNotes ? View.VISIBLE : View.GONE);
        binding.notesText.setText(order.notes);

        showItems(order);

        // Nút "Đổi trạng thái" chỉ hiện khi còn trạng thái kế tiếp; nút "Xóa" chỉ hiện khi đơn đã hủy hoặc hoàn trả
        boolean canChange = OrderFlow.nextStatuses(order.status).length > 0;
        binding.changeStatusButton.setVisibility(canChange ? View.VISIBLE : View.GONE);
        binding.deleteButton.setVisibility(OrderFlow.canDelete(order.status) ? View.VISIBLE : View.GONE);
    }

    // Nhãn màu cho trạng thái thanh toán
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

    // Liệt kê các sản phẩm của đơn: ảnh, tên, số lượng, thành tiền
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

    // ---------------------------------------------------------------- B3.2 đổi trạng thái đơn

    // Hộp chọn: chỉ liệt kê những trạng thái mà backend cho phép chuyển tới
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

    // Hỏi xác nhận trước khi thay đổi trạng thái đơn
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

    // ---------------------------------------------------------------- B3.3 đổi trạng thái thanh toán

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

    // ---------------------------------------------------------------- B3.4 xóa đơn

    private void confirmDelete() {
        ConfirmDialog.show(requireContext(), "Xóa đơn hàng?", "Đơn hàng này sẽ bị xóa vĩnh viễn.",
                "Xóa", true, () -> {
                    isDeleting = true;
                    viewModel.deleteOrder(orderId);
                });
    }

    // ---------------------------------------------------------------- kết quả thao tác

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
                    AdminNav.backWithChange(this); // xóa xong: về danh sách và tải lại
                } else {
                    setButtonsEnabled(true);
                    AdminNav.markChanged(this);    // danh sách đơn cập nhật khi quay lại
                    viewModel.loadOrder(orderId);  // tải lại đơn để thấy trạng thái mới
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