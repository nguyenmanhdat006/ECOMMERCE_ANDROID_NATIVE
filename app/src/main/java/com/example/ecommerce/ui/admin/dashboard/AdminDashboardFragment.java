package com.example.ecommerce.ui.admin.dashboard;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import com.example.ecommerce.R;
import com.example.ecommerce.databinding.FragmentAdminDashboardBinding;
import com.example.ecommerce.databinding.ItemDashboardRankBinding;
import com.example.ecommerce.model.DashboardKpi;
import com.example.ecommerce.util.Formatters;
import com.example.ecommerce.util.Resource;
import com.example.ecommerce.viewmodel.AdminDashboardViewModel;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

// B2 Dashboard (Admin): số đơn đang xử lý, tổng doanh thu, top 5 sản phẩm bán chạy, top 5 khách mua nhiều.
// Kéo xuống để tải lại. Bấm thẻ "Đơn đang xử lý" để sang màn Quản lý đơn hàng.
// Thứ tự trong file: dựng màn hình → nhận dữ liệu → vẽ từng phần.
public class AdminDashboardFragment extends Fragment {

    private static final int TOP_LIMIT = 5;

    private FragmentAdminDashboardBinding binding;
    private AdminDashboardViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentAdminDashboardBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        viewModel = new ViewModelProvider(this).get(AdminDashboardViewModel.class);

        binding.swipeRefresh.setOnRefreshListener(() -> viewModel.loadKpi());
        binding.cardProcessing.setOnClickListener(v ->
                NavHostFragment.findNavController(this).navigate(R.id.adminOrdersFragment));
        viewModel.getKpi().observe(getViewLifecycleOwner(), resource -> showKpi(resource));

        viewModel.loadKpi();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    // ==================== Nhận dữ liệu ====================

    private void showKpi(Resource<DashboardKpi> resource) {
        switch (resource.status) {
            case LOADING:
                // Đang kéo để tải lại thì đã có vòng xoay ở mép trên, không cần che cả màn
                if (!binding.swipeRefresh.isRefreshing()) {
                    binding.content.setVisibility(View.GONE);
                    binding.stateView.showLoading();
                }
                break;
            case SUCCESS:
                binding.swipeRefresh.setRefreshing(false);
                binding.stateView.hide();
                binding.content.setVisibility(View.VISIBLE);
                showNumbers(resource.data);
                break;
            case ERROR:
                binding.swipeRefresh.setRefreshing(false);
                binding.content.setVisibility(View.GONE);
                binding.stateView.showProtectedError(this, resource, v -> viewModel.loadKpi());
                break;
        }
    }

    // ==================== Vẽ từng phần ====================

    private void showNumbers(DashboardKpi kpi) {
        binding.processingOrders.setText(String.valueOf(kpi.processingOrders));
        binding.revenue.setText(Formatters.vnd(kpi.todayRevenue));
        showTopProducts(kpi.topProducts);
        showTopCustomers(kpi.topCustomers);

        String time = new SimpleDateFormat("HH:mm:ss dd/MM/yyyy", Locale.getDefault()).format(new Date(kpi.timestamp));
        binding.updatedAt.setText("Cập nhật lúc " + time);
    }

    private void showTopProducts(List<DashboardKpi.TopProduct> products) {
        LinearLayout container = binding.topProducts;
        container.removeAllViews(); // xóa các dòng của lần tải trước
        if (products == null || products.isEmpty()) {
            addEmptyRow(container, "Chưa có sản phẩm nào được bán");
            return;
        }
        int max = products.get(0).quantity; // danh sách đã sắp giảm dần nên dòng đầu là lớn nhất
        for (int i = 0; i < products.size() && i < TOP_LIMIT; i++) {
            DashboardKpi.TopProduct product = products.get(i);
            addRankRow(container, i + 1, product.productName,
                    product.quantity + " đã bán", product.quantity, max);
        }
    }

    private void showTopCustomers(List<DashboardKpi.TopCustomer> customers) {
        LinearLayout container = binding.topCustomers;
        container.removeAllViews();
        if (customers == null || customers.isEmpty()) {
            addEmptyRow(container, "Chưa có đơn hàng hoàn thành");
            return;
        }
        double max = customers.get(0).total;
        for (int i = 0; i < customers.size() && i < TOP_LIMIT; i++) {
            DashboardKpi.TopCustomer customer = customers.get(i);
            addRankRow(container, i + 1, customer.email,
                    Formatters.vnd(customer.total), customer.total, max);
        }
    }

    // Dùng khuôn item_dashboard_rank.xml tạo một dòng rồi thêm vào container.
    // Thanh dài theo tỉ lệ value / max (dòng đứng đầu dài hết cỡ).
    private void addRankRow(LinearLayout container, int rank, String name, String valueText,
                            double value, double max) {
        ItemDashboardRankBinding row = ItemDashboardRankBinding.inflate(getLayoutInflater(), container, false);
        row.rankNumber.setText(String.valueOf(rank));
        row.rankName.setText(name);
        row.rankValue.setText(valueText);
        row.rankBar.setMax(100);
        row.rankBar.setProgress(max <= 0 ? 0 : (int) Math.round(value * 100 / max));
        container.addView(row.getRoot());
    }

    private void addEmptyRow(LinearLayout container, String text) {
        ItemDashboardRankBinding row = ItemDashboardRankBinding.inflate(getLayoutInflater(), container, false);
        row.rankNumber.setVisibility(View.GONE);
        row.rankBar.setVisibility(View.GONE);
        row.rankName.setText(text);
        row.rankName.setTextColor(requireContext().getColor(R.color.text_secondary));
        container.addView(row.getRoot());
    }
}
