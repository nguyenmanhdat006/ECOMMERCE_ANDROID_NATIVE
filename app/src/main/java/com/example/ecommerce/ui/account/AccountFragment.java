package com.example.ecommerce.ui.account;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;

import com.example.ecommerce.R;
import com.example.ecommerce.databinding.FragmentAccountBinding;
import com.example.ecommerce.model.User;
import com.example.ecommerce.util.SessionManager;

import java.util.Locale;

/** Tab Tài khoản: thông tin người dùng và lối vào Đơn hàng, Chờ đánh giá, Địa chỉ, Cài đặt. */
public class AccountFragment extends Fragment {

    private FragmentAccountBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentAccountBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        final NavController navController = NavHostFragment.findNavController(this);

        binding.editProfile.setOnClickListener(v -> navController.navigate(R.id.editProfileFragment));
        binding.profileCard.setOnClickListener(v -> navController.navigate(R.id.accountInfoFragment));
        binding.menuOrders.setOnClickListener(v -> selectBottomTab(R.id.ordersFragment));
        binding.menuUnreviewed.setOnClickListener(v -> navController.navigate(R.id.unreviewedFragment));
        binding.menuAddresses.setOnClickListener(v -> navController.navigate(R.id.addressListFragment));
        binding.menuSettings.setOnClickListener(v -> navController.navigate(R.id.settingsFragment));
        binding.menuAdmin.setOnClickListener(v -> navController.navigate(R.id.adminHomeFragment));

        SessionManager.expired().observe(getViewLifecycleOwner(), expired -> {
            if (expired) {
                binding.content.setVisibility(View.GONE);
                binding.loginPrompt.showExpiredSession();
            }
        });
        binding.loginPrompt.setMessage("Đăng nhập để xem đơn hàng và địa chỉ của bạn");
        binding.loginPrompt.setOnLoginClickListener(v -> navController.navigate(R.id.loginFragment));
    }

    /** Mỗi lần mở tab (và sau khi đăng nhập hoặc đăng xuất) hiển thị lại đúng trạng thái. */
    @Override
    public void onResume() {
        super.onResume();
        User user = SessionManager.getUser();
        if (!SessionManager.isLoggedIn() || user == null) {
            binding.content.setVisibility(View.GONE);
            binding.loginPrompt.setVisibility(View.VISIBLE);
            return;
        }
        binding.loginPrompt.setVisibility(View.GONE);
        binding.content.setVisibility(View.VISIBLE);
        binding.menuAdmin.setVisibility(user.isAdmin() ? View.VISIBLE : View.GONE);

        String name = user.getFullName();
        if (name == null || name.trim().isEmpty()) {
            name = getString(R.string.account_name_fallback);
        }
        binding.identity.profileName.setText(name);
        binding.identity.profileRole.setVisibility(user.isAdmin() ? View.VISIBLE : View.GONE);
        binding.emailRow.rowLabel.setText(R.string.account_email);
        binding.emailRow.rowValue.setText(user.email);
        binding.phoneRow.rowLabel.setText(R.string.account_phone);
        binding.phoneRow.rowValue.setText(user.phoneNumber == null ? "" : user.phoneNumber);
        int start = name.lastIndexOf(' ') + 1;
        binding.identity.initial.setText(start >= name.length() ? "?" :
                name.substring(start, start + 1).toUpperCase(Locale.getDefault()));
    }

    private void selectBottomTab(int tabId) {
        if (getActivity() != null) {
            com.google.android.material.bottomnavigation.BottomNavigationView nav =
                    getActivity().findViewById(R.id.bottom_nav);
            if (nav != null) {
                nav.setSelectedItemId(tabId);
            }
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
