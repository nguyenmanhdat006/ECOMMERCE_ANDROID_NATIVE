package com.example.ecommerce.ui.order;

import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import com.example.ecommerce.R;
import com.example.ecommerce.databinding.FragmentOrderDetailBinding;
import com.example.ecommerce.model.Order;
import com.example.ecommerce.ui.common.ConfirmDialog;
import com.example.ecommerce.ui.common.LineItemView;
import com.example.ecommerce.util.Constants;
import com.example.ecommerce.util.Formatters;
import com.example.ecommerce.util.Resource;
import com.example.ecommerce.viewmodel.OrderViewModel;





public class OrderDetailFragment extends Fragment {

    private FragmentOrderDetailBinding binding;
    private OrderViewModel viewModel;
    private String orderId;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentOrderDetailBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        viewModel = new ViewModelProvider(this).get(OrderViewModel.class);
        orderId = requireArguments().getString(Constants.ARG_ORDER_ID);
        viewModel.getOrder().observe(getViewLifecycleOwner(), this::render);
        viewModel.getCancelResult().observe(getViewLifecycleOwner(), this::handleCancelResult);
    }


    @Override
    public void onResume() {
        super.onResume();
        viewModel.loadOrder(orderId);
    }

    private void render(Resource<Order> result) {
        switch (result.status) {
            case LOADING:
                if (binding.scroll.getVisibility() != View.VISIBLE) {
                    binding.stateView.showLoading();
                }
                break;
            case SUCCESS:
                binding.stateView.hide();
                binding.scroll.setVisibility(View.VISIBLE);
                showOrder(result.data);
                break;
            case ERROR:
                binding.scroll.setVisibility(View.GONE);
                binding.stateView.showProtectedError(this, result, v -> viewModel.loadOrder(orderId));
                break;
        }
    }

    private void showOrder(Order order) {
        boolean isDelivering = "WAIT_DELIVER".equals(order.status);
        boolean isCompleted = "PAID".equals(order.status);
        boolean isPending = "PENDING".equals(order.status);
        binding.cancelOrderButton.setVisibility(isPending ? View.VISIBLE : View.GONE);
        binding.cancelOrderButton.setOnClickListener(v -> confirmCancel(order));

        if (isDelivering) {
            binding.statusBannerTitle.setText("🚚 Đang giao tới bạn");
        } else if (isCompleted) {
            binding.statusBannerTitle.setText("🎉 Giao hàng thành công");
        } else if ("SHIPPING".equals(order.status)) {
            binding.statusBannerTitle.setText(R.string.status_shop_confirmed_order);
        } else if ("CANCELED".equals(order.status) || "REFUND".equals(order.status)) {
            binding.statusBannerTitle.setText("❌ Đơn hàng đã dừng");
        } else {
            binding.statusBannerTitle.setText(R.string.status_waiting_shop_order);
        }
        String orderTime = Formatters.dateTime(order.orderDate);
        binding.statusBannerSubtitle.setText(order.orderNumber
                + (orderTime.isEmpty() ? "" : " · đặt lúc " + orderTime));


        binding.shipperCard.setVisibility(isDelivering ? View.VISIBLE : View.GONE);
        String shipperName = order.shipperName == null ? "" : order.shipperName.trim();
        binding.shipperName.setText(shipperName.isEmpty() ? "Shipper đang giao" : shipperName);
        binding.shipperAvatar.setText(shipperName.isEmpty() ? "S"
                : shipperName.substring(0, 1).toUpperCase(java.util.Locale.ROOT));
        String shipperPhone = order.shipperPhone == null ? "" : order.shipperPhone.trim();
        binding.shipperPhone.setText(shipperPhone);
        binding.shipperCallButton.setVisibility(shipperPhone.isEmpty() ? View.GONE : View.VISIBLE);
        binding.shipperCallButton.setOnClickListener(v -> {
            try {
                android.content.Intent callIntent = new android.content.Intent(android.content.Intent.ACTION_DIAL);
                callIntent.setData(android.net.Uri.fromParts("tel", shipperPhone, null));
                startActivity(callIntent);
            } catch (Exception ignored) {
            }
        });


        binding.timelineCard.setVisibility(isDelivering ? View.VISIBLE : View.GONE);
        binding.timelinePlacedTime.setText(Formatters.dateTime(order.orderDate));
        String confirmedAt = historyTime(order, "SHIPPING");
        String deliveringAt = historyTime(order, "WAIT_DELIVER");
        String completedAt = historyTime(order, "PAID");
        binding.timelineConfirmed.setVisibility(confirmedAt == null ? View.GONE : View.VISIBLE);
        binding.timelineConfirmedTime.setVisibility(confirmedAt == null ? View.GONE : View.VISIBLE);
        binding.timelineConfirmedTime.setText(Formatters.dateTime(confirmedAt));
        binding.timelineDelivering.setVisibility(isDelivering ? View.VISIBLE : View.GONE);
        binding.timelineDeliveringTime.setVisibility(deliveringAt == null ? View.GONE : View.VISIBLE);
        binding.timelineDeliveringTime.setText(Formatters.dateTime(deliveringAt));

        binding.timelineCompleted.setVisibility(isDelivering ? View.VISIBLE : View.GONE);
        binding.timelineCompletedTime.setVisibility(completedAt == null ? View.GONE : View.VISIBLE);
        binding.timelineCompletedTime.setText(Formatters.dateTime(completedAt));

        binding.shippingAddress.setText(order.shippingAddress);
        binding.itemsCardTitle.setText("Sản phẩm (" + order.orderItems.size() + ")");
        binding.subtotalText.setText(Formatters.vnd(order.totalAmount));
        binding.totalText.setText(Formatters.vnd(order.totalAmount));

        showItems(order);
    }

    @Nullable
    private String historyTime(Order order, String status) {
        if (order.statusHistory == null) return null;
        for (Order.StatusHistory history : order.statusHistory) {
            if (history != null && status.equals(history.newStatus)) return history.createdAt;
        }
        return null;
    }

    private void confirmCancel(Order order) {
        ConfirmDialog.show(requireContext(), "Hủy đơn hàng?",
                "Bạn chỉ có thể hủy đơn trước khi shop xác nhận. Bạn có chắc muốn hủy "
                        + order.orderNumber + " không?",
                "Hủy đơn", true, () -> {
                    binding.cancelOrderButton.setEnabled(false);
                    viewModel.cancelOrder(order.id);
                });
    }

    private void handleCancelResult(Resource<String> result) {
        if (result == null) return;
        if (result.status == Resource.Status.SUCCESS) {
            viewModel.clearCancelResult();
            binding.cancelOrderButton.setEnabled(true);
            Toast.makeText(requireContext(), result.data, Toast.LENGTH_SHORT).show();
            viewModel.loadOrder(orderId);
        } else if (result.status == Resource.Status.ERROR) {
            viewModel.clearCancelResult();
            binding.cancelOrderButton.setEnabled(true);
            Toast.makeText(requireContext(), result.message, Toast.LENGTH_LONG).show();
        }
    }


    private void showItems(Order order) {
        binding.itemsContainer.removeAllViews();
        boolean canReview = "PAID".equals(order.status);

        for (int i = 0; i < order.orderItems.size(); i++) {
            final Order.OrderItem item = order.orderItems.get(i);

            LineItemView line = new LineItemView(requireContext());
            line.bind(item.thumbnail, item.productName, "Số lượng: " + item.quantity,
                    Formatters.vnd(item.totalPrice));
            if (i > 0) {
                line.setPadding(0, dp(12), 0, 0);
            }
            binding.itemsContainer.addView(line);

            if (canReview) {
                binding.itemsContainer.addView(buildReviewRow(item));
            }
        }
    }


    private View buildReviewRow(final Order.OrderItem item) {
        TextView action = new TextView(requireContext());
        action.setPadding(dp(12), dp(6), dp(12), dp(6));
        action.setTextSize(13);
        if (item.reviewed) {
            action.setText("Đã đánh giá");
            action.setTextColor(requireContext().getColor(R.color.text_secondary));
        } else {
            action.setText("Đánh giá");
            action.setTextColor(requireContext().getColor(R.color.primary));
            action.setOnClickListener(v -> openWriteReview(item));
        }

        LinearLayout row = new LinearLayout(requireContext());
        row.setGravity(Gravity.END);
        row.addView(action);
        return row;
    }

    private void openWriteReview(Order.OrderItem item) {
        Bundle args = new Bundle();
        args.putString(Constants.ARG_PRODUCT_ID, item.productId);
        args.putString(Constants.ARG_ORDER_ITEM_ID, item.id);
        args.putString(Constants.ARG_PRODUCT_NAME, item.productName);
        args.putString(Constants.ARG_IMAGE_URL, item.thumbnail);
        NavHostFragment.findNavController(this).navigate(R.id.writeReviewFragment, args);
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
