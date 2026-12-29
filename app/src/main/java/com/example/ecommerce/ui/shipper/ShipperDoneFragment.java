package com.example.ecommerce.ui.shipper;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.ecommerce.R;
import com.example.ecommerce.databinding.FragmentShipperDoneBinding;
import com.example.ecommerce.model.ShipperOrder;
import com.example.ecommerce.util.Formatters;
import com.example.ecommerce.viewmodel.ShipperViewModel;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;



public class ShipperDoneFragment extends Fragment {

    private static final int FIRST_ROWS = 4;

    private FragmentShipperDoneBinding binding;
    private ShipperViewModel viewModel;
    private ShipperDoneAdapter adapter;

    private int selectedButton = R.id.period_today; // nút lọc ngày đang chọn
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
        binding.periodToday.setOnClickListener(v -> selectPeriod(R.id.period_today));
        binding.periodWeek.setOnClickListener(v -> selectPeriod(R.id.period_week));
        binding.periodMonth.setOnClickListener(v -> selectPeriod(R.id.period_month));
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

    // Bấm nút lọc: nhớ nút đang chọn rồi vẽ lại
    private void selectPeriod(int buttonId) {
        selectedButton = buttonId;
        showAll = false;
        render();
    }

    // Hàm render() vẽ cả màn hình theo nút lọc đang chọn
    private void render() {
        // 1. Tô màu 3 nút: nút đang chọn nền xanh chữ trắng, còn lại nền trắng chữ đen
        MaterialButton[] buttons = {binding.periodToday, binding.periodWeek, binding.periodMonth};
        for (MaterialButton button : buttons) {
            if (button.getId() == selectedButton) {
                button.setBackgroundTintList(ContextCompat.getColorStateList(requireContext(), R.color.primary));
                button.setTextColor(ContextCompat.getColor(requireContext(), R.color.white));
            } else {
                button.setBackgroundTintList(ContextCompat.getColorStateList(requireContext(), R.color.surface));
                button.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_primary));
            }
        }

        // 2. Lọc các đơn trong khoảng đang chọn, hàm trả về order đã xong (PAID hoặc FAIL) theo thứ tự mới nhất lên trên
        List<ShipperOrder> orders = ordersInPeriod();

        // 3. Phần tổng kết: tiền COD, số đơn thành công / không nhận
        showSummary(orders);

        // 4. Danh sách đơn
        if (orders.isEmpty()) {
            binding.listCard.setVisibility(View.GONE);
            binding.stateView.setVisibility(View.VISIBLE);
            binding.stateView.showEmpty("Chưa có đơn nào trong khoảng này.", R.drawable.ic_check_circle);
            return;
        }
        binding.stateView.setVisibility(View.GONE);
        binding.listCard.setVisibility(View.VISIBLE);

        if (showAll || orders.size() <= FIRST_ROWS) {
            // Hiện hết
            adapter.submit(orders);
            binding.showMore.setVisibility(View.GONE);
        } else {
            // Chỉ hiện 4 đơn đầu + nút "Xem thêm"
            adapter.submit(orders.subList(0, FIRST_ROWS));
            int hidden = orders.size() - FIRST_ROWS;
            binding.showMore.setText("Xem thêm " + hidden + " đơn");
            binding.showMore.setVisibility(View.VISIBLE);
        }
    }

    // Lấy các đơn đã xong nằm trong khoảng đang chọn (backend đã xếp mới nhất lên trên)
    private List<ShipperOrder> ordersInPeriod() {
        List<ShipperOrder> result = new ArrayList<>();
        List<ShipperOrder> done = viewModel.getDone().getValue();
        if (done == null) {
            return result;
        }

        for (ShipperOrder order : done) {
            boolean inPeriod;
            if (selectedButton == R.id.period_week) {
                // Kiểm tra ngày giờ cập nhật đơn có nằm trong 7 ngày gần nhất.
                inPeriod = ShipperText.isWithinDays(order.updatedAt, 7);
            } else if (selectedButton == R.id.period_month) {
                // Kiểm tra ngày giờ cập nhật đơn có thuộc tháng hiện tại.
                inPeriod = ShipperText.isThisMonth(order.updatedAt);
            } else {
                // Kiểm tra ngày giờ cập nhật đơn có thuộc hôm nay.
                inPeriod = ShipperText.isToday(order.updatedAt);
            }

            if (inPeriod) {
                result.add(order);
            }
        }
        return result;
    }

    // Tính phần tổng kết màu xanh
    private void showSummary(List<ShipperOrder> orders) {
        int successCount = 0;
        int failCount = 0;
        double codTotal = 0;

        for (ShipperOrder order : orders) {
            if ("PAID".equals(order.status)) {
                successCount++; // cộng số đơn thành công
                if ("COD".equals(order.paymentMethod)) {
                    codTotal = codTotal + order.totalAmount; //  cộng tiền mặt shipper đã thu
                }
            } else {
                failCount++; // cộng số đơn khách không nhận
            }
        }

        if (selectedButton == R.id.period_week) {
            binding.codLabel.setText("Tiền COD đã thu 7 ngày qua");
        } else if (selectedButton == R.id.period_month) {
            binding.codLabel.setText("Tiền COD đã thu tháng này");
        } else {
            binding.codLabel.setText("Tiền COD đã thu hôm nay");
        }
        binding.codTotal.setText(Formatters.vnd(codTotal));
        binding.successCount.setText(successCount + " đơn");
        binding.failCount.setText(failCount + " đơn");
    }
}
