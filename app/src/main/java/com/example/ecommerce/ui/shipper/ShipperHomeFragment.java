package com.example.ecommerce.ui.shipper;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import androidx.lifecycle.ViewModelProvider;

import com.example.ecommerce.R;
import com.example.ecommerce.databinding.FragmentShipperHomeBinding;
import com.example.ecommerce.model.ShipperOrder;
import com.example.ecommerce.util.Resource;
import com.example.ecommerce.viewmodel.ShipperViewModel;
import com.google.android.material.badge.BadgeDrawable;

import java.util.List;

// A0 Khung shipper: thanh 4 tab riêng ở dưới, mỗi tab là một Fragment con.
// ViewModel tạo ở đây để các tab con dùng chung.
public class ShipperHomeFragment extends Fragment {

    private FragmentShipperHomeBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentShipperHomeBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        ShipperViewModel viewModel = new ViewModelProvider(this).get(ShipperViewModel.class);

        binding.shipperNav.setOnItemSelectedListener(item -> {
            showTab(item.getItemId());
            return true;
        });
        if (savedInstanceState == null) {
            showTab(R.id.shipper_tab_available);
        }

        viewModel.getAvailable().observe(getViewLifecycleOwner(), resource -> showAvailableBadge(resource));
        viewModel.getDelivering().observe(getViewLifecycleOwner(), orders -> showDeliveringBadge(orders));
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    // Ẩn mọi tab rồi hiện tab được chọn (tab chưa có thì tạo mới)
    private void showTab(int tabId) {
        FragmentManager manager = getChildFragmentManager();
        FragmentTransaction transaction = manager.beginTransaction();
        for (Fragment child : manager.getFragments()) {
            transaction.hide(child);
        }

        String tag = "tab_" + tabId;
        Fragment tab = manager.findFragmentByTag(tag);
        if (tab == null) {
            transaction.add(R.id.shipper_container, createTab(tabId), tag);
        } else {
            transaction.show(tab);
        }
        transaction.commit();
    }

    private Fragment createTab(int tabId) {
        if (tabId == R.id.shipper_tab_account) {
            return new ShipperAccountFragment();
        }
        if (tabId == R.id.shipper_tab_delivering) {
            return new ShipperDeliveringFragment();
        }
        if (tabId == R.id.shipper_tab_done) {
            return new ShipperDoneFragment();
        }
        return new ShipperAvailableFragment();
    }

    // Số đỏ trên tab Chờ nhận = số đơn đang chờ lấy
    private void showAvailableBadge(Resource<List<ShipperOrder>> resource) {
        if (resource == null || resource.status != Resource.Status.SUCCESS) {
            return;
        }
        int count = resource.data.size();
        BadgeDrawable badge = binding.shipperNav.getOrCreateBadge(R.id.shipper_tab_available);
        badge.setNumber(count);
        badge.setVisible(count > 0);
    }

    // Số trên tab Đang giao = số đơn đang cầm đi giao
    private void showDeliveringBadge(List<ShipperOrder> orders) {
        if (orders == null) {
            return;
        }
        BadgeDrawable badge = binding.shipperNav.getOrCreateBadge(R.id.shipper_tab_delivering);
        badge.setNumber(orders.size());
        badge.setVisible(!orders.isEmpty());
    }
}
