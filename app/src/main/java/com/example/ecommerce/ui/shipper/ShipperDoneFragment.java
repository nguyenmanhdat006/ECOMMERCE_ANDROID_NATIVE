package com.example.ecommerce.ui.shipper;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.ecommerce.R;
import com.example.ecommerce.databinding.FragmentShipperDoneBinding;
import com.example.ecommerce.model.ShipperOrder;
import com.example.ecommerce.util.Formatters;
import com.example.ecommerce.viewmodel.ShipperViewModel;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

// A3 Tab "Đã xong": đơn đã giao thành công (PAID) hoặc khách không nhận (REFUND).
// Lọc theo Hôm nay / 7 ngày / Tháng này ngay trên máy, không gọi lại API.
public class ShipperDoneFragment extends Fragment {

    private static final int PERIOD_TODAY = 0;
    private static final int PERIOD_WEEK = 1;
    private static final int PERIOD_MONTH = 2;
    private static final int FIRST_ROWS = 4; // hiện 4 đơn đầu, còn lại bấm "Xem thêm"

    private FragmentShipperDoneBinding binding;
    private ShipperViewModel viewModel;
    private ShipperDoneAdapter adapter;

    private int period = PERIOD_TODAY;
    private boolean showAll = false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentShipperDoneBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        viewModel = new ViewModelProvider(requireParentFragment()).get(ShipperViewModel.class);

        adapter = new ShipperDoneAdapter();
        binding.orderList.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.orderList.setAdapter(adapter);

        binding.swipeRefresh.setOnRefreshListener(() -> viewModel.loadAll());
        binding.periodGroup.setOnCheckedStateChangeListener((group, checkedIds) -> onPeriodChanged(checkedIds));
        binding.showMore.setOnClickListener(v -> {
            showAll = true;
            render();
        });

        viewModel.getDone().observe(getViewLifecycleOwner(), orders -> {
            binding.swipeRefresh.setRefreshing(false);
            render();
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    private void onPeriodChanged(List<Integer> checkedIds) {
        if (checkedIds.isEmpty()) {
            return;
        }
        int id = checkedIds.get(0);
        if (id == R.id.period_week) {
            period = PERIOD_WEEK;
        } else if (id == R.id.period_month) {
            period = PERIOD_MONTH;
        } else {
            period = PERIOD_TODAY;
        }
        showAll = false;
        render();
    }

    // Lọc theo khoảng thời gian → tính thẻ xanh → hiện danh sách
    private void render() {
        List<ShipperOrder> orders = ordersInPeriod();
        showSummary(orders);

        if (orders.isEmpty()) {
            binding.listCard.setVisibility(View.GONE);
            binding.stateView.setVisibility(View.VISIBLE);
            binding.stateView.showEmpty("Chưa có đơn nào trong khoảng này.", R.drawable.ic_check_circle);
            return;
        }
        binding.stateView.setVisibility(View.GONE);
        binding.listCard.setVisibility(View.VISIBLE);

        if (showAll || orders.size() <= FIRST_ROWS) {
            adapter.submit(orders);
            binding.showMore.setVisibility(View.GONE);
        } else {
            adapter.submit(orders.subList(0, FIRST_ROWS));
            binding.showMore.setText("Xem thêm " + (orders.size() - FIRST_ROWS) + " đơn");
            binding.showMore.setVisibility(View.VISIBLE);
        }
    }

    // Đơn trong khoảng đang chọn, mới nhất lên trước
    private List<ShipperOrder> ordersInPeriod() {
        List<ShipperOrder> result = new ArrayList<>();
        List<ShipperOrder> done = viewModel.getDone().getValue();
        if (done == null) {
            return result;
        }
        for (ShipperOrder order : done) {
            if (isInPeriod(order)) {
                result.add(order);
            }
        }
        result.sort((a, b) -> Long.compare(timeOf(b), timeOf(a)));
        return result;
    }

    private boolean isInPeriod(ShipperOrder order) {
        if (period == PERIOD_WEEK) {
            return ShipperText.isWithinDays(order.updatedAt, 7);
        }
        if (period == PERIOD_MONTH) {
            return ShipperText.isThisMonth(order.updatedAt);
        }
        return ShipperText.isToday(order.updatedAt);
    }

    private long timeOf(ShipperOrder order) {
        Date time = ShipperText.parseDate(order.updatedAt);
        if (time == null) {
            return 0;
        }
        return time.getTime();
    }

    // Thẻ xanh: COD đã thu = tổng tiền các đơn COD giao thành công
    private void showSummary(List<ShipperOrder> orders) {
        int successCount = 0;
        int failCount = 0;
        double codTotal = 0;
        for (ShipperOrder order : orders) {
            if ("PAID".equals(order.status)) {
                successCount++;
                if ("COD".equals(order.paymentMethod)) {
                    codTotal = codTotal + order.totalAmount;
                }
            } else {
                failCount++;
            }
        }

        if (period == PERIOD_WEEK) {
            binding.codLabel.setText("Tiền COD đã thu 7 ngày qua");
        } else if (period == PERIOD_MONTH) {
            binding.codLabel.setText("Tiền COD đã thu tháng này");
        } else {
            binding.codLabel.setText("Tiền COD đã thu hôm nay");
        }
        binding.codTotal.setText(Formatters.vnd(codTotal));
        binding.successCount.setText(successCount + " đơn");
        binding.failCount.setText(failCount + " đơn");
    }
}
