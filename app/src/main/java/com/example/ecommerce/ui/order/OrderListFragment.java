package com.example.ecommerce.ui.order;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.ecommerce.R;
import com.example.ecommerce.databinding.FragmentOrderListBinding;
import com.example.ecommerce.model.Order;
import com.example.ecommerce.ui.common.ConfirmDialog;
import com.example.ecommerce.util.Constants;
import com.example.ecommerce.util.Resource;
import com.example.ecommerce.util.SessionManager;
import com.example.ecommerce.viewmodel.OrderViewModel;

import java.util.ArrayList;
import java.util.List;


public class OrderListFragment extends Fragment {


    private static final String[] TAB_NAMES = {"Tất cả", "Chờ xác nhận", "Chờ shipper", "Đang giao", "Hoàn thành", "Đã hủy", "Hoàn trả"};
    private static final String[] TAB_STATUS = {null, "PENDING", "SHIPPING", "WAIT_DELIVER", "PAID", "CANCELED", "REFUND"};

    private FragmentOrderListBinding binding;
    private OrderViewModel viewModel;
    private OrderAdapter adapter;
    private List<Order> allOrders = new ArrayList<>();
    private int selectedTab = 0;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentOrderListBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        viewModel = new ViewModelProvider(this).get(OrderViewModel.class);

        adapter = new OrderAdapter(new OrderAdapter.OnOrderClickListener() {
            @Override
            public void onOrderClick(Order order) {
                openDetail(order);
            }

            @Override
            public void onRebuyClick(Order order, String productId) {
                if (productId != null && !productId.isEmpty()) {
                    Bundle args = new Bundle();
                    args.putString(Constants.ARG_PRODUCT_ID, productId);
                    NavHostFragment.findNavController(OrderListFragment.this)
                            .navigate(R.id.productDetailFragment, args);
                } else {
                    openDetail(order);
                }
            }

            @Override
            public void onReviewClick(Order order) {
                if (order.orderItems != null && !order.orderItems.isEmpty()) {
                    Order.OrderItem item = order.orderItems.get(0);
                    for (Order.OrderItem oi : order.orderItems) {
                        if (!oi.reviewed) {
                            item = oi;
                            break;
                        }
                    }
                    Bundle args = new Bundle();
                    args.putString(Constants.ARG_PRODUCT_ID, item.productId);
                    args.putString(Constants.ARG_ORDER_ITEM_ID, item.id);
                    args.putString(Constants.ARG_PRODUCT_NAME, item.productName);
                    args.putString(Constants.ARG_IMAGE_URL, item.thumbnail);
                    NavHostFragment.findNavController(OrderListFragment.this)
                            .navigate(R.id.writeReviewFragment, args);
                } else {
                    openDetail(order);
                }
            }

            @Override
            public void onCancelClick(Order order) {
                confirmCancel(order);
            }
        });
        binding.orderList.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.orderList.setAdapter(adapter);

        buildTabs();
        binding.loginPrompt.setMessage("Đăng nhập để xem đơn hàng của bạn");
        binding.loginPrompt.setOnLoginClickListener(v ->
                NavHostFragment.findNavController(this).navigate(R.id.loginFragment));

        SessionManager.expired().observe(getViewLifecycleOwner(), expired -> {
            if (expired) {
                showLoginPrompt();
            }
        });
        viewModel.getOrders().observe(getViewLifecycleOwner(), this::render);
        viewModel.getCancelResult().observe(getViewLifecycleOwner(), this::handleCancelResult);
    }

    @Override
    public void onResume() {
        super.onResume();
        if (SessionManager.isLoggedIn()) {
            binding.tabsScroll.setVisibility(View.VISIBLE);
            binding.loginPrompt.setVisibility(View.GONE);
            viewModel.loadOrders();
        } else {
            showLoginPrompt();
        }
    }

    private void showLoginPrompt() {
        allOrders = new ArrayList<>();
        adapter.submit(allOrders);
        binding.tabsScroll.setVisibility(View.GONE);
        binding.orderList.setVisibility(View.GONE);
        binding.stateView.hide();
        binding.loginPrompt.setVisibility(View.VISIBLE);
        if (Boolean.TRUE.equals(SessionManager.expired().getValue())) {
            binding.loginPrompt.showExpiredSession();
        }
    }


    private void buildTabs() {
        binding.tabsContainer.removeAllViews();
        for (int i = 0; i < TAB_NAMES.length; i++) {
            final int index = i;
            TextView tab = (TextView) getLayoutInflater()
                    .inflate(R.layout.item_category_chip, binding.tabsContainer, false);
            tab.setText(TAB_NAMES[i]);
            tab.setSelected(i == selectedTab);
            tab.setOnClickListener(v -> {
                selectedTab = index;
                buildTabs();
                showOrders();
            });
            binding.tabsContainer.addView(tab);
        }
    }

    private void render(Resource<List<Order>> result) {
        if (!SessionManager.isLoggedIn()) {
            return;
        }
        switch (result.status) {
            case LOADING:
                if (adapter.getItemCount() == 0) {
                    binding.stateView.showLoading();
                }
                break;
            case SUCCESS:
                allOrders = (result.data == null) ? new ArrayList<Order>() : result.data;
                showOrders();
                break;
            case ERROR:
                binding.orderList.setVisibility(View.GONE);
                binding.stateView.showProtectedError(this, result, v -> viewModel.loadOrders());
                break;
        }
    }


    private void showOrders() {
        String status = TAB_STATUS[selectedTab];
        List<Order> shown = new ArrayList<>();
        for (Order order : allOrders) {
            if (status == null || status.equals(order.status)) {
                shown.add(order);
            }
        }
        if (shown.isEmpty()) {
            binding.orderList.setVisibility(View.GONE);
            binding.stateView.showEmpty("Chưa có đơn hàng nào.", R.drawable.ic_orders);
            return;
        }
        binding.stateView.hide();
        binding.orderList.setVisibility(View.VISIBLE);
        adapter.setCancelEnabled(true);
        adapter.submit(shown);
    }

    private void confirmCancel(Order order) {
        ConfirmDialog.show(requireContext(), "Hủy đơn hàng?",
                "Bạn chỉ có thể hủy đơn trước khi shop xác nhận. Bạn có chắc muốn hủy "
                        + order.orderNumber + " không?",
                "Hủy đơn", true, () -> {
                    adapter.setCancelEnabled(false);
                    viewModel.cancelOrder(order.id);
                });
    }

    private void handleCancelResult(Resource<String> result) {
        if (result == null) return;
        if (result.status == Resource.Status.SUCCESS) {
            viewModel.clearCancelResult();
            adapter.setCancelEnabled(true);
            Toast.makeText(requireContext(), result.data, Toast.LENGTH_SHORT).show();
            viewModel.loadOrders();
        } else if (result.status == Resource.Status.ERROR) {
            adapter.setCancelEnabled(true);
            viewModel.clearCancelResult();
            Toast.makeText(requireContext(), result.message, Toast.LENGTH_LONG).show();
        }
    }

    private void openDetail(Order order) {
        Bundle args = new Bundle();
        args.putString(Constants.ARG_ORDER_ID, order.id);
        NavHostFragment.findNavController(this).navigate(R.id.orderDetailFragment, args);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
