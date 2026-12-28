package com.example.ecommerce.ui.account;

import com.example.ecommerce.ui.common.StateView;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;

import com.example.ecommerce.R;
import com.example.ecommerce.databinding.FragmentAccountInfoBinding;
import com.example.ecommerce.model.User;
import com.example.ecommerce.util.SessionManager;

/** Xem thông tin tài khoản đang đăng nhập từ phiên đã lưu trên máy. */
public class AccountInfoFragment extends Fragment {

    private FragmentAccountInfoBinding binding;

    @NonNull
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentAccountInfoBinding.inflate(inflater, container, false);
        binding.editButton.setOnClickListener(v ->
                NavHostFragment.findNavController(this).navigate(R.id.editProfileFragment));
        return StateView.protect(this, binding.getRoot());
    }

    @Override
    public void onResume() {
        super.onResume();
        User user = SessionManager.getUser();
        if (!SessionManager.isLoggedIn() || user == null) {
            if (!Boolean.TRUE.equals(SessionManager.expired().getValue())) {
                NavHostFragment.findNavController(this).popBackStack();
            }
            return;
        }

        String name = user.getFullName();
        String display = name == null ? "" : name.trim();
        int start = display.lastIndexOf(' ') + 1;
        binding.initial.setText(display.isEmpty() ? "?" : display.substring(start, start + 1).toUpperCase(java.util.Locale.ROOT));
        binding.profileName.setText(name == null || name.trim().isEmpty()
                ? getString(R.string.account_name_fallback) : name);
        binding.profileRole.setVisibility(user.isAdmin() ? View.VISIBLE : View.GONE);

        binding.emailRow.rowLabel.setText(R.string.account_email);
        binding.emailRow.rowValue.setText(displayValue(user.email));
        binding.phoneRow.rowLabel.setText(R.string.account_phone);
        binding.phoneRow.rowValue.setText(displayValue(user.phoneNumber));
    }

    private String displayValue(@Nullable String value) {
        return value == null || value.trim().isEmpty() ? getString(R.string.account_info_missing) : value;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
