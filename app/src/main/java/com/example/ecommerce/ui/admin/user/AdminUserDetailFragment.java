package com.example.ecommerce.ui.admin.user;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import com.example.ecommerce.R;
import com.example.ecommerce.databinding.FragmentAdminUserDetailBinding;
import com.example.ecommerce.model.User;
import com.example.ecommerce.ui.admin.AdminNav;
import com.example.ecommerce.ui.common.ConfirmDialog;
import com.example.ecommerce.util.Constants;
import com.example.ecommerce.util.Resource;
import com.example.ecommerce.viewmodel.AdminUserViewModel;

import java.util.Locale;

/** B7.1 Chi tiết người dùng và B7.3 Vô hiệu hóa tài khoản. */
public class AdminUserDetailFragment extends Fragment {

    private FragmentAdminUserDetailBinding binding;
    private AdminUserViewModel viewModel;
    private String userId;

    @NonNull
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentAdminUserDetailBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        userId = requireArguments().getString(Constants.ARG_USER_ID);
        viewModel = new ViewModelProvider(this).get(AdminUserViewModel.class);
        binding.editButton.setOnClickListener(v -> openEditForm());
        binding.disableButton.setOnClickListener(v -> confirmDisable());
        viewModel.getUser().observe(getViewLifecycleOwner(), this::renderUser);
        viewModel.getAction().observe(getViewLifecycleOwner(), this::renderAction);
    }

    @Override
    public void onResume() {
        super.onResume();
        viewModel.loadUser(userId);
    }

    private void renderUser(Resource<User> result) {
        binding.detailContent.setVisibility(View.GONE);
        switch (result.status) {
            case LOADING:
                binding.stateView.showLoading();
                break;
            case ERROR:
                if (result.httpStatus == 401) {
                    AdminNav.showExpiredSession(this, binding.stateView, result.message);
                } else {
                    binding.stateView.showError(result.message, v -> viewModel.loadUser(userId));
                }
                break;
            case SUCCESS:
                if (result.data == null) {
                    binding.stateView.showError(getString(R.string.admin_user_not_found),
                            v -> viewModel.loadUser(userId));
                } else {
                    showDetails(result.data);
                }
                break;
        }
    }

    private void showDetails(User user) {
        boolean enabled = Boolean.TRUE.equals(user.enabled);
        String name = valueOrDash(user.getFullName()).toString().trim();
        binding.userName.setText(name);
        // Lấy chữ cái đầu của từ cuối cùng trong tên hiển thị làm ảnh đại diện.
        int lastWordStart = name.lastIndexOf(' ') + 1;
        int initialEnd = name.offsetByCodePoints(lastWordStart, 1);
        binding.userAvatar.setText(name.substring(lastWordStart, initialEnd).toUpperCase(Locale.ROOT));
        binding.userEmail.setText(valueOrDash(user.email));
        binding.userPhone.setText(valueOrDash(user.phoneNumber));
        binding.userRole.setText(user.isAdmin() ? "ADMIN" : "USER");
        binding.userStatus.setText(enabled ? R.string.admin_user_enabled : R.string.admin_user_disabled);
        binding.disableButton.setVisibility(enabled ? View.VISIBLE : View.GONE);
        binding.stateView.hide();
        binding.detailContent.setVisibility(View.VISIBLE);
    }

    private void openEditForm() {
        Bundle args = new Bundle();
        args.putString(Constants.ARG_USER_ID, userId);
        NavHostFragment.findNavController(this).navigate(R.id.adminUserFormFragment, args);
    }

    private void confirmDisable() {
        ConfirmDialog.show(requireContext(), getString(R.string.admin_user_disable_title),
                getString(R.string.admin_user_disable_message), getString(R.string.admin_user_disable),
                true, () -> viewModel.disableUser(userId));
    }

    private void renderAction(@Nullable Resource<Void> result) {
        if (result == null) {
            return;
        }
        if (result.httpStatus == 401) {
            binding.detailContent.setVisibility(View.GONE);
            AdminNav.showExpiredSession(this, binding.stateView, result.message);
            return;
        }
        boolean busy = result.status == Resource.Status.LOADING;
        binding.editButton.setEnabled(!busy);
        binding.disableButton.setEnabled(!busy);
        if (busy) {
            return;
        }
        viewModel.clearAction();
        if (result.status == Resource.Status.SUCCESS) {
            Toast.makeText(requireContext(), R.string.admin_user_disabled_notice, Toast.LENGTH_SHORT).show();
            viewModel.loadUser(userId);
        } else {
            Toast.makeText(requireContext(), result.message, Toast.LENGTH_LONG).show();
        }
    }

    private CharSequence valueOrDash(@Nullable String value) {
        return value == null || value.trim().isEmpty() ? "—" : value;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
