package com.example.ecommerce.ui.auth;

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
import com.example.ecommerce.databinding.FragmentRegisterBinding;
import com.example.ecommerce.model.AuthModels;
import com.example.ecommerce.util.Constants;
import com.example.ecommerce.util.Resource;
import com.example.ecommerce.viewmodel.AuthViewModel;

public class RegisterFragment extends Fragment {

    private FragmentRegisterBinding binding;
    private AuthViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {

        binding = FragmentRegisterBinding.inflate(
                inflater, container, false
        );

        return binding.getRoot();
    }

    @Override
    public void onViewCreated(
            @NonNull View view,
            @Nullable Bundle savedInstanceState) {

        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(this)
                .get(AuthViewModel.class);

        binding.backButton.setOnClickListener(v -> NavHostFragment.findNavController(this).popBackStack());
        binding.agree.setChecked(false);
        binding.terms.setOnClickListener(v ->
                new com.google.android.material.dialog.MaterialAlertDialogBuilder(requireContext())
                        .setTitle("Điều khoản và bảo mật")
                        .setMessage("Sử dụng email của bạn để xác minh tài khoản. Họ tên và số điện thoại được dùng để liên hệ khi mua hàng. Hãy giữ kín mật khẩu và mã xác minh.")
                        .setPositiveButton("Đồng ý", (dialog, which) -> binding.agree.setChecked(true))
                        .setNegativeButton("Đóng", null).show());
        binding.passwordInput.addTextChangedListener(new android.text.TextWatcher() {
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            public void afterTextChanged(android.text.Editable s) {}
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                showStrength(s.toString());
            }
        });
        binding.registerButton.setOnClickListener(v -> submit());

        binding.loginLink.setOnClickListener(v ->
                NavHostFragment.findNavController(this)
                        .popBackStack()
        );

        viewModel.getRegisterResult().observe(
                getViewLifecycleOwner(),
                this::render
        );
    }

    private void showStrength(String password) {
        int score = password.isEmpty() ? 0 : 1;
        if (password.length() >= 6) {
            score++;
            if (password.matches(".*[0-9].*") && password.matches(".*[a-zA-Z].*")) score++;
            if (password.length() >= 10 && password.matches(".*[^a-zA-Z0-9].*")) score++;
        }
        String[] labels = {"", "Mật khẩu quá ngắn", "Mật khẩu trung bình", "Mật khẩu khá mạnh", "Mật khẩu mạnh"};
        int color = score >= 3 ? 0xFF249856 : 0xFFC16112;
        binding.strength.setText(labels[score]);
        binding.strength.setTextColor(color);
        View[] bars = {binding.bar0, binding.bar1, binding.bar2, binding.bar3};
        for (int i = 0; i < bars.length; i++) {
            bars[i].setBackgroundColor(i < score ? color : 0xFFDFE4F1);
        }
    }

    private void submit() {
        String email = binding.emailInput.getText()
                .toString().trim();

        String password = binding.passwordInput.getText()
                .toString();

        binding.emailLayout.setError(null);
        binding.passwordLayout.setError(null);

        boolean valid = true;

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.emailLayout.setError("Nhập email hợp lệ");
            valid = false;
        }

        if (password.length() < 6) {
            binding.passwordLayout.setError(
                    "Mật khẩu tối thiểu 6 ký tự"
            );
            valid = false;
        }

        String name = binding.nameInput.getText().toString().trim().replaceAll("\\s+", " ");
        binding.nameLayout.setError(null);
        binding.confirmLayout.setError(null);
        if (name.isEmpty()) {
            binding.nameLayout.setError("Nhập họ và tên");
            valid = false;
        }
        if (!password.equals(binding.confirmInput.getText().toString())) {
            binding.confirmLayout.setError("Mật khẩu nhập lại chưa khớp");
            valid = false;
        }
        if (!binding.agree.isChecked()) {
            binding.errorText.setText("Vui lòng đồng ý với điều khoản và chính sách bảo mật.");
            binding.errorText.setVisibility(View.VISIBLE);
            valid = false;
        }
        if (!valid) {
            return;
        }

        AuthModels.RegisterRequest request =
                new AuthModels.RegisterRequest();

        request.email = email;
        request.password = password;
        int split = name.lastIndexOf(' ');
        request.lastName = split < 0 ? "" : name.substring(0, split);
        request.firstName = name.substring(split + 1);
        request.phoneNumber = binding.phoneInput.getText()
                .toString().trim();

        viewModel.register(request);
    }

    private void render(Resource<AuthModels.ApiMessage> result) {
        if (binding == null || result == null) {
            return;
        }

        switch (result.status) {
            case LOADING:
                binding.registerButton.setLoading(true);
                binding.errorText.setVisibility(View.GONE);
                break;

            case ERROR:
                binding.registerButton.setLoading(false);
                binding.errorText.setText(result.message);
                binding.errorText.setVisibility(View.VISIBLE);
                viewModel.clearRegisterResult();
                break;

            case SUCCESS:
                binding.registerButton.setLoading(false);
                binding.errorText.setVisibility(View.GONE);

                if (result.data != null
                        && result.data.message != null
                        && !result.data.message.trim().isEmpty()) {

                    Toast.makeText(
                            requireContext(),
                            result.data.message,
                            Toast.LENGTH_LONG
                    ).show();
                }

                String email = binding.emailInput.getText()
                        .toString().trim();

                viewModel.clearRegisterResult();

                Bundle args = new Bundle();
                args.putString(Constants.ARG_EMAIL, email);
                args.putBoolean("pending", result.data != null && result.data.code == 202);

                NavHostFragment.findNavController(this)
                        .navigate(R.id.verifyFragment, args);
                break;
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}