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

// B3.1 Danh sách mọi đơn hàng (Admin): các tab lọc theo trạng thái, mỗi đơn hiện khách hàng và tổng tiền.
// Bấm một đơn để xem chi tiết và đổi trạng thái.
// Thứ tự trong file: dựng màn hình → chuẩn bị giao diện → nhận dữ liệu → người dùng bấm.
public class AdminOrderListFragment extends Fragment {

    // Tên hiển thị và mã trạng thái tương ứng của từng tab (mã null = tất cả)
    private static final String[] TAB_NAMES = {"Tất cả", "Chờ xử lý", "Đang giao", "Chờ nhận", "Hoàn thành", "Đã hủy", "Hoàn trả"};
    private static final String[] TAB_STATUS = {null, "PENDING", "SHIPPING", "WAIT_DELIVER", "PAID", "CANCELED", "REFUND"};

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
        AdminNav.onDataChanged(this, R.id.adminOrdersFragment, () -> viewModel.loadOrders()); // vừa đổi trạng thái, xóa ở màn sau

        viewModel.loadOrders();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    private void setupList() {
        adapter = new AdminOrderAdapter(order -> openDetail(order));
        binding.orderList.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.orderList.setAdapter(adapter);
    }

    // Tạo các tab trạng thái bằng cách thêm từng chữ vào hàng ngang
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
                showFilteredOrders();
            });
            binding.tabsContainer.addView(tab);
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
                showFilteredOrders();
                break;
            case ERROR:
                binding.orderList.setVisibility(View.GONE);
                binding.stateView.showProtectedError(this, resource, v -> viewModel.loadOrders());
                break;
        }
    }

    // Đơn mới nhất ở đầu danh sách (ngày dạng ISO nên so sánh chữ là đúng thứ tự thời gian)
    private void sortNewestFirst(List<Order> orders) {
        Collections.sort(orders, (a, b) -> {
            String dateA = a.orderDate == null ? "" : a.orderDate;
            String dateB = b.orderDate == null ? "" : b.orderDate;
            return dateB.compareTo(dateA);
        });
    }

    // Lọc danh sách đơn theo tab đang chọn rồi hiển thị
    private void showFilteredOrders() {
        String status = TAB_STATUS[selectedTab];
        List<Order> shown = new ArrayList<>();
        for (Order order : allOrders) {
            if (status == null || status.equals(order.status)) {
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

    private void openDetail(Order order) {
        Bundle args = new Bundle();
        args.putString(Constants.ARG_ORDER_ID, order.id);
        NavHostFragment.findNavController(this).navigate(R.id.adminOrderDetailFragment, args);
    }
}