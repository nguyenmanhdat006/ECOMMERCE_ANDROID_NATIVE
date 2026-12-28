package com.example.ecommerce.ui.account;

import com.example.ecommerce.ui.common.StateView;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;

import com.example.ecommerce.BuildConfig;
import com.example.ecommerce.R;
import com.example.ecommerce.ui.common.AppNotice;
import com.example.ecommerce.databinding.FragmentSettingsBinding;
import com.example.ecommerce.model.User;
import com.example.ecommerce.ui.common.ConfirmDialog;
import com.example.ecommerce.util.CheckoutSession;
import com.example.ecommerce.util.SessionManager;

/** Màn Cài đặt: xem thông tin tài khoản, phiên bản app và đăng xuất. */
public class SettingsFragment extends Fragment {

    private FragmentSettingsBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentSettingsBinding.inflate(inflater, container, false);
        return StateView.protect(this, binding.getRoot());
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        User user = SessionManager.getUser();
        binding.emailValue.setText(user == null ? "" : user.email);
        binding.version.setText("Phiên bản " + BuildConfig.VERSION_NAME);
        binding.profile.setOnClickListener(v ->
                NavHostFragment.findNavController(this).navigate(R.id.accountInfoFragment));
        binding.privacy.setOnClickListener(v ->
                new com.google.android.material.dialog.MaterialAlertDialogBuilder(requireContext())
                        .setTitle("Bảo mật tài khoản")
                        .setMessage("Giữ kín mật khẩu và mã xác minh email. Nếu dùng thiết bị chung, hãy đăng xuất sau khi mua sắm.")
                        .setPositiveButton("Đã hiểu", null).show());
        binding.clearCache.setOnClickListener(v -> {
            android.content.Context context = requireContext().getApplicationContext();
            binding.clearCache.setEnabled(false);
            com.bumptech.glide.Glide glide = com.bumptech.glide.Glide.get(context);
            glide.clearMemory();
            new Thread(() -> {
                glide.clearDiskCache();
                view.post(() -> {
                    if (binding == null) return;
                    binding.clearCache.setEnabled(true);
                    AppNotice.success(this, "Đã xóa bộ nhớ đệm hình ảnh");
                });
            }).start();
        });
        binding.logoutButton.setOnClickListener(v -> confirmLogout());
    }

    private void confirmLogout() {
        ConfirmDialog.show(requireContext(), "Đăng xuất?",
                "Bạn sẽ cần đăng nhập lại để xem giỏ hàng và đơn hàng.", "Đăng xuất", true, () -> {
                    SessionManager.logout();   // xóa token và thông tin người dùng
                    CheckoutSession.clear();   // xóa dữ liệu mua hàng đang dở
                    NavController navController = NavHostFragment.findNavController(this);
                    navController.popBackStack(R.id.homeFragment, false); // về Trang chủ
                });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
