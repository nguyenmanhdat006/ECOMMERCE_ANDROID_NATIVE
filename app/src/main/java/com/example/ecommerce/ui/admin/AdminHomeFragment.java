package com.example.ecommerce.ui.admin;

import com.example.ecommerce.ui.common.StateView;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavOptions;
import androidx.navigation.fragment.NavHostFragment;

import com.example.ecommerce.R;
import com.example.ecommerce.databinding.FragmentAdminHomeBinding;
import com.example.ecommerce.model.User;
import com.example.ecommerce.util.CheckoutSession;
import com.example.ecommerce.util.Formatters;
import com.example.ecommerce.util.Resource;
import com.example.ecommerce.util.SessionManager;
import com.example.ecommerce.viewmodel.AdminDashboardViewModel;


public class AdminHomeFragment extends Fragment {

    private FragmentAdminHomeBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentAdminHomeBinding.inflate(inflater, container, false);
        return StateView.protect(this, binding.getRoot());
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        showAdminName();
        setupMenu();
        loadStats();
        binding.logoutButton.setOnClickListener(v -> logout());
    }


    private void loadStats() {
        AdminDashboardViewModel dashboardViewModel = new ViewModelProvider(this).get(AdminDashboardViewModel.class);
        dashboardViewModel.getKpi().observe(getViewLifecycleOwner(), result -> {
            if (result == null || result.status != Resource.Status.SUCCESS || result.data == null) {
                return;
            }
            binding.processingCount.setText(String.valueOf(result.data.processingOrders));
            binding.revenueText.setText(Formatters.vnd(result.data.todayRevenue));
        });
        dashboardViewModel.loadKpi();

        binding.statOrders.setOnClickListener(v -> openScreen(R.id.adminOrdersFragment));
        binding.statRevenue.setOnClickListener(v -> openScreen(R.id.adminDashboardFragment));
    }


    private void logout() {
        SessionManager.logout();
        CheckoutSession.clear();
        NavOptions options = new NavOptions.Builder().setPopUpTo(R.id.homeFragment, false).build();
        NavHostFragment.findNavController(this).navigate(R.id.homeFragment, null, options);
    }


    private void setupMenu() {
        binding.menuOrders.setOnClickListener(v -> openScreen(R.id.adminOrdersFragment));
        binding.menuProducts.setOnClickListener(v -> openScreen(R.id.adminProductsFragment));
        binding.menuCategories.setOnClickListener(v -> openScreen(R.id.adminCategoriesFragment));
        binding.menuInventory.setOnClickListener(v -> openScreen(R.id.adminInventoryFragment));
        binding.menuUsers.setOnClickListener(v -> openScreen(R.id.adminUsersFragment));
        binding.menuDashboard.setOnClickListener(v -> openScreen(R.id.adminDashboardFragment));
    }

    private void openScreen(int screenId) {
        NavHostFragment.findNavController(this).navigate(screenId);
    }

    private void showAdminName() {
        User user = SessionManager.getUser();
        if (user != null) {
            binding.adminName.setText(user.getFullName());
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
