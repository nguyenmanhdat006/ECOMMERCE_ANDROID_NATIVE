package com.example.ecommerce.ui.shipper;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.ecommerce.R;
import com.example.ecommerce.databinding.FragmentShipperAvailableBinding;
import com.example.ecommerce.model.ShipperOrder;
import com.example.ecommerce.model.User;
import com.example.ecommerce.util.Formatters;
import com.example.ecommerce.util.Resource;
import com.example.ecommerce.util.SessionManager;
import com.example.ecommerce.viewmodel.ShipperViewModel;

import java.util.List;

// A1 Tab "Chờ nhận": kho đơn đã đóng gói, chưa có shipper nào nhận.
// Thứ tự trong file: dựng màn hình → chuẩn bị giao diện → nhận dữ liệu → người dùng bấm.
public class ShipperAvailableFragment extends Fragment implements ShipperAvailableAdapter.Listener {

    private FragmentShipperAvailableBinding binding;
    private ShipperViewModel viewModel;
    private ShipperAvailableAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentShipperAvailableBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        // Lấy ViewModel của màn khung (cha) để dùng chung với các tab khác
        viewModel = new ViewModelProvider(requireParentFragment()).get(ShipperViewModel.class);

        showShipperName();
        setupList();
        setupButtons();
        observeData();

        if (viewModel.getAvailable().getValue() == null) {
            viewModel.loadAll();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    // ---------------------------------------------------------------- chuẩn bị giao diện

    private void showShipperName() {
        User user = SessionManager.getUser();
        if (user == null) {
            return;
        }
        binding.shipperName.setText(user.getFullName());
        binding.avatar.setText(ShipperText.initial(user.getFullName()));
    }

    private void setupList() {
        adapter = new ShipperAvailableAdapter(this);
        binding.orderList.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.orderList.setAdapter(adapter);
    }

    private void setupButtons() {
        binding.swipeRefresh.setOnRefreshListener(() -> viewModel.loadAll());
        binding.conflictReload.setOnClickListener(v -> {
            binding.conflictBar.setVisibility(View.GONE);
            viewModel.loadAll();
        });
    }

    private void observeData() {
        viewModel.getAvailable().observe(getViewLifecycleOwner(), resource -> showAvailable(resource));
        viewModel.getDelivering().observe(getViewLifecycleOwner(), orders -> showStats());
        viewModel.getDone().observe(getViewLifecycleOwner(), orders -> showStats());
        viewModel.getClaimResult().observe(getViewLifecycleOwner(), result -> showClaimResult(result));
    }

    // ---------------------------------------------------------------- nhận dữ liệu

    private void showAvailable(Resource<List<ShipperOrder>> resource) {
        if (resource == null) {
            return;
        }
        switch (resource.status) {
            case LOADING:
                if (!binding.swipeRefresh.isRefreshing() && adapter.getItemCount() == 0) {
                    binding.stateView.showLoading();
                }
                break;
            case SUCCESS:
                binding.swipeRefresh.setRefreshing(false);
                showOrders(resource.data);
                break;
            case ERROR:
                binding.swipeRefresh.setRefreshing(false);
                binding.orderList.setVisibility(View.GONE);
                binding.stateView.showError(resource.message, v -> viewModel.loadAll());
                break;
        }
    }

    private void showOrders(List<ShipperOrder> orders) {
        binding.listTitle.setText("Đơn chờ nhận (" + orders.size() + ")");
        if (orders.isEmpty()) {
            binding.orderList.setVisibility(View.GONE);
            binding.stateView.showEmpty("Chưa có đơn nào chờ lấy. Kéo xuống để làm mới.", R.drawable.ic_package);
            return;
        }
        binding.stateView.hide();
        binding.orderList.setVisibility(View.VISIBLE);
        adapter.submit(orders);
    }

    // 3 ô số liệu ở phần đầu
    private void showStats() {
        List<ShipperOrder> delivering = viewModel.getDelivering().getValue();
        List<ShipperOrder> done = viewModel.getDone().getValue();

        int deliveringCount = 0;
        if (delivering != null) {
            deliveringCount = delivering.size();
        }

        int doneToday = 0;
        double codToday = 0;
        if (done != null) {
            for (ShipperOrder order : done) {
                boolean deliveredToday = "PAID".equals(order.status) && ShipperText.isToday(order.updatedAt);
                if (!deliveredToday) {
                    continue;
                }
                doneToday++;
                if ("COD".equals(order.paymentMethod)) {
                    codToday = codToday + order.totalAmount;
                }
            }
        }

        binding.doneTodayCount.setText(String.valueOf(doneToday));
        binding.deliveringCount.setText(String.valueOf(deliveringCount));
        binding.codToday.setText(Formatters.vnd(codToday));
    }

    private void showClaimResult(Resource<String> result) {
        if (result == null) {
            return;
        }
        adapter.notifyDataSetChanged(); // vẽ lại chữ trên nút Nhận đơn
        if (result.status == Resource.Status.SUCCESS) {
            binding.conflictBar.setVisibility(View.GONE);
            Toast.makeText(requireContext(), "Đã nhận đơn " + result.data + ". Xem ở tab Đang giao.",
                    Toast.LENGTH_SHORT).show();
            viewModel.clearClaimResult();
        } else if (result.status == Resource.Status.ERROR) {
            binding.conflictText.setText(result.message);
            binding.conflictBar.setVisibility(View.VISIBLE);
            viewModel.clearClaimResult();
        }
    }

    // ---------------------------------------------------------------- người dùng bấm (Adapter gọi về)

    @Override
    public void onClaim(ShipperOrder order) {
        viewModel.claim(order);
    }

    @Override
    public boolean isTaken(ShipperOrder order) {
        return viewModel.isTaken(order);
    }

    @Override
    public boolean isClaiming(ShipperOrder order) {
        return viewModel.isClaiming(order);
    }
}
