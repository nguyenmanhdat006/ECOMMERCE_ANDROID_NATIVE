package com.example.ecommerce.ui.admin.order;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.ecommerce.R;
import com.example.ecommerce.databinding.FragmentAdminOrderListBinding;
import com.example.ecommerce.model.Order;
import com.example.ecommerce.ui.admin.AdminNav;
import com.example.ecommerce.util.Constants;
import com.example.ecommerce.util.Resource;
import com.example.ecommerce.viewmodel.AdminOrderViewModel;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;




public class AdminOrderListFragment extends Fragment {


    private static final String[] TAB_NAMES = {"Chờ xác nhận", "Chờ shipper", "Đang giao", "Hoàn thành", "Khác"};
    private static final String[] TAB_STATUS = {"PENDING", "WAIT_DELIVER", "SHIPPING", "PAID", "OTHER"};

    private FragmentAdminOrderListBinding binding;
    private AdminOrderViewModel viewModel;
    private AdminOrderAdapter adapter;
    private List<Order> allOrders = new ArrayList<>();
    private int selectedTab = 0;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentAdminOrderListBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        viewModel = new ViewModelProvider(this).get(AdminOrderViewModel.class);

        setupList();
        buildTabs();
        viewModel.getOrders().observe(getViewLifecycleOwner(), resource -> showOrders(resource));
        viewModel.getLoadingMore().observe(getViewLifecycleOwner(),
                loading -> binding.loadMoreProgress.setVisibility(Boolean.TRUE.equals(loading) ? View.VISIBLE : View.GONE));
        AdminNav.onDataChanged(this, R.id.adminOrdersFragment, () -> viewModel.loadOrders());

        viewModel.loadOrders();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    private void setupList() {
        adapter = new AdminOrderAdapter(order -> openDetail(order));
        LinearLayoutManager layoutManager = new LinearLayoutManager(requireContext());
        binding.orderList.setLayoutManager(layoutManager);
        binding.orderList.setAdapter(adapter);

        binding.orderList.addOnScrollListener(new androidx.recyclerview.widget.RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull androidx.recyclerview.widget.RecyclerView recyclerView, int dx, int dy) {
                boolean scrollingDown = dy > 0;
                boolean nearEnd = layoutManager.findLastVisibleItemPosition() >= adapter.getItemCount() - 3;
                if (scrollingDown && nearEnd) {
                    viewModel.loadMoreOrders();
                }
            }
        });
    }


    private void buildTabs() {
        binding.tabsContainer.removeAllViews();
        for (int i = 0; i < TAB_NAMES.length; i++) {
            final int index = i;
            TextView tab = new TextView(requireContext());
            tab.setText(TAB_NAMES[i] + " · " + countForStatus(TAB_STATUS[i]));
            tab.setTextSize(11);
            tab.setSingleLine(true);
            tab.setGravity(android.view.Gravity.CENTER);
            tab.setPadding(dp(12), dp(7), dp(12), dp(7));
            tab.setBackgroundResource(i == selectedTab
                    ? R.drawable.bg_admin_filter_selected : R.drawable.bg_admin_filter);
            tab.setTextColor(requireContext().getColor(i == selectedTab ? R.color.white : R.color.text_primary));
            tab.setOnClickListener(v -> {
                selectedTab = index;
                buildTabs();
                showFilteredOrders();
            });
            android.widget.LinearLayout.LayoutParams params = new android.widget.LinearLayout.LayoutParams(
                    android.widget.LinearLayout.LayoutParams.WRAP_CONTENT,
                    android.widget.LinearLayout.LayoutParams.WRAP_CONTENT);
            params.rightMargin = dp(6);
            binding.tabsContainer.addView(tab, params);
        }
    }

    private void showOrders(Resource<List<Order>> resource) {
        switch (resource.status) {
            case LOADING:
                if (adapter.getItemCount() == 0) {
                    binding.stateView.showLoading();
                }
                break;
            case SUCCESS:
                allOrders = resource.data == null ? new ArrayList<Order>() : resource.data;
                sortNewestFirst(allOrders);
                buildTabs();
                showFilteredOrders();
                break;
            case ERROR:
                binding.orderList.setVisibility(View.GONE);
                binding.stateView.showProtectedError(this, resource, v -> viewModel.loadOrders());
                break;
        }
    }


    private void sortNewestFirst(List<Order> orders) {
        Collections.sort(orders, (a, b) -> {
            String dateA = a.orderDate == null ? "" : a.orderDate;
            String dateB = b.orderDate == null ? "" : b.orderDate;
            return dateB.compareTo(dateA);
        });
    }


    private void showFilteredOrders() {
        String status = TAB_STATUS[selectedTab];
        List<Order> shown = new ArrayList<>();
        for (Order order : allOrders) {
            if ("OTHER".equals(status)
                    ? "CANCELED".equals(order.status) || "REFUND".equals(order.status)
                    : status.equals(order.status)) {
                shown.add(order);
            }
        }
        if (shown.isEmpty()) {
            binding.orderList.setVisibility(View.GONE);
            binding.stateView.showEmpty("Không có đơn hàng nào", R.drawable.ic_orders);
            return;
        }
        binding.stateView.hide();
        binding.orderList.setVisibility(View.VISIBLE);
        adapter.submit(shown);
    }

    private int countForStatus(String status) {
        int count = 0;
        for (Order order : allOrders) {
            if ("OTHER".equals(status)) {
                if ("CANCELED".equals(order.status) || "REFUND".equals(order.status)) count++;
            } else if (status.equals(order.status)) {
                count++;
            }
        }
        return count;
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density);
    }

    private void openDetail(Order order) {
        Bundle args = new Bundle();
        args.putString(Constants.ARG_ORDER_ID, order.id);
        NavHostFragment.findNavController(this).navigate(R.id.adminOrderDetailFragment, args);
    }
}
