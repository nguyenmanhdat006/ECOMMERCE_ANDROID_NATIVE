package com.example.ecommerce.ui.shipper;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavOptions;
import androidx.navigation.fragment.NavHostFragment;

import com.example.ecommerce.R;
import com.example.ecommerce.databinding.FragmentShipperAccountBinding;
import com.example.ecommerce.model.User;
import com.example.ecommerce.util.SessionManager;

// Tab "Tài khoản" của shipper
public class ShipperAccountFragment extends Fragment {

    private FragmentShipperAccountBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentShipperAccountBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        User user = SessionManager.getUser();
        if (user != null) {
            binding.shipperName.setText(user.getFullName());
            binding.shipperEmail.setText(user.email);
            binding.shipperPhone.setText(user.phoneNumber);
            binding.avatar.setText(ShipperText.initial(user.getFullName()));
        }
        binding.logoutButton.setOnClickListener(v -> logout());
    }

    // Đăng xuất rồi về Trang chủ; bỏ màn shipper khỏi lịch sử để bấm Back không quay lại
    private void logout() {
        SessionManager.logout();
        NavOptions options = new NavOptions.Builder()
                .setPopUpTo(R.id.shipperHomeFragment, true)
                .build();
        NavHostFragment.findNavController(requireParentFragment()).navigate(R.id.homeFragment, null, options);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
