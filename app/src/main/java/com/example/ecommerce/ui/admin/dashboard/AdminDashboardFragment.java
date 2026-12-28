package com.example.ecommerce.ui.admin.dashboard;

import android.os.Bundle;
import android.content.res.ColorStateList;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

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



    private void showKpi(Resource<DashboardKpi> resource) {
        switch (resource.status) {
            case LOADING:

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



    private void showNumbers(DashboardKpi kpi) {
        binding.processingOrders.setText(String.valueOf(kpi.processingOrders));
        binding.revenue.setText(Formatters.vnd(kpi.todayRevenue));
        showStatusDistribution(kpi);
        showTopProducts(kpi.topProducts);
        showTopCustomers(kpi.topCustomers);

        String time = new SimpleDateFormat("HH:mm", Locale.getDefault()).format(new Date(kpi.timestamp));
        binding.toolbar.setSubtitle("Cập nhật " + time);
        binding.updatedAt.setVisibility(View.GONE);
    }

    private void showStatusDistribution(DashboardKpi kpi) {
        int[] counts = {kpi.pendingOrders, kpi.shippingOrders, kpi.completedOrders, kpi.otherOrders};
        int[] colors = {
                requireContext().getColor(R.color.dashboard_pending),
                requireContext().getColor(R.color.primary),
                requireContext().getColor(R.color.success),
                requireContext().getColor(R.color.dashboard_other)
        };
        String[] labels = {"Chờ xác nhận", "Đang giao", "Hoàn thành", "Hủy / trả hàng"};
        int total = 0;
        for (int count : counts) total += Math.max(0, count);

        binding.statusBar.removeAllViews();
        if (total > 0) {
            for (int i = 0; i < counts.length; i++) {
                if (counts[i] <= 0) continue;
                View segment = new View(requireContext());
                segment.setBackgroundColor(colors[i]);
                binding.statusBar.addView(segment, new LinearLayout.LayoutParams(
                        0, LinearLayout.LayoutParams.MATCH_PARENT, counts[i]));
            }
        }
        binding.statusLegendRowOne.removeAllViews();
        binding.statusLegendRowTwo.removeAllViews();
        addStatusLegend(binding.statusLegendRowOne, labels[0], counts[0], colors[0]);
        addStatusLegend(binding.statusLegendRowOne, labels[1], counts[1], colors[1]);
        addStatusLegend(binding.statusLegendRowTwo, labels[2], counts[2], colors[2]);
        addStatusLegend(binding.statusLegendRowTwo, labels[3], counts[3], colors[3]);
    }

    private void addStatusLegend(LinearLayout row, String label, int count, int color) {
        LinearLayout item = new LinearLayout(requireContext());
        item.setGravity(android.view.Gravity.CENTER_VERTICAL);
        item.setOrientation(LinearLayout.HORIZONTAL);
        View dot = new View(requireContext());
        GradientDrawable dotBackground = new GradientDrawable();
        dotBackground.setShape(GradientDrawable.OVAL);
        dotBackground.setColor(color);
        dot.setBackground(dotBackground);
        LinearLayout.LayoutParams dotParams = new LinearLayout.LayoutParams(dp(6), dp(6));
        dotParams.rightMargin = dp(4);
        item.addView(dot, dotParams);

        TextView text = new TextView(requireContext());
        text.setText(label + "  " + count);
        text.setTextColor(requireContext().getColor(R.color.text_secondary));
        text.setTextSize(11);
        text.setSingleLine(true);
        item.addView(text, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        row.addView(item, new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1));
    }

    private void showTopProducts(List<DashboardKpi.TopProduct> products) {
        LinearLayout container = binding.topProducts;
        container.removeAllViews();
        if (products == null || products.isEmpty()) {
            addEmptyRow(container, "Chưa có sản phẩm nào được bán");
            return;
        }
        int max = products.get(0).quantity;
        for (int i = 0; i < products.size() && i < TOP_LIMIT; i++) {
            DashboardKpi.TopProduct product = products.get(i);
            addRankRow(container, i + 1, product.productName,
                    String.valueOf(product.quantity), product.quantity, max, false);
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
        for (int i = 0; i < customers.size() && i < 3; i++) {
            DashboardKpi.TopCustomer customer = customers.get(i);
            String customerName = customer.name == null || customer.name.trim().isEmpty()
                    ? customer.email : customer.name.trim();
            addRankRow(container, i + 1, customerName,
                    compactMoney(customer.total), customer.total, max, true);
        }
    }



    private void addRankRow(LinearLayout container, int rank, String name, String valueText,
                            double value, double max, boolean customer) {
        ItemDashboardRankBinding row = ItemDashboardRankBinding.inflate(getLayoutInflater(), container, false);
        row.rankNumber.setText(String.valueOf(rank));
        int medalColor = rank == 1 ? R.color.banner_yellow : (rank == 2 ? R.color.stroke : R.color.medal_bronze);
        row.rankNumber.setBackgroundTintList(ColorStateList.valueOf(requireContext().getColor(medalColor)));
        row.rankName.setText(name);
        row.rankValue.setText(valueText);
        row.rankValue.setTextColor(requireContext().getColor(customer ? R.color.success : R.color.text_primary));
        row.rankBar.setMax(100);
        row.rankBar.setProgress(max <= 0 ? 0 : (int) Math.round(value * 100 / max));
        row.rankBar.setProgressTintList(ColorStateList.valueOf(requireContext().getColor(
                customer ? R.color.success : R.color.primary)));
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

    private String compactMoney(double value) {
        return String.format(Locale.getDefault(), "%.1f tr", value / 1_000_000d);
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density);
    }
}
