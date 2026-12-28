package com.example.ecommerce.ui.auth;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.util.AttributeSet;
import androidx.appcompat.widget.AppCompatEditText;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;

import com.example.ecommerce.R;
import com.example.ecommerce.databinding.FragmentVerifyBinding;
import com.example.ecommerce.model.AuthModels;
import com.example.ecommerce.util.Constants;
import com.example.ecommerce.util.Resource;
import com.example.ecommerce.viewmodel.AuthViewModel;

public class VerifyFragment extends Fragment {

    private FragmentVerifyBinding binding;
    private AuthViewModel viewModel;
    private String email;

    private boolean verifying = false;
    private boolean resending = false;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {

        binding = FragmentVerifyBinding.inflate(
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
        Bundle args = getArguments();
        email = args == null
                ? null
                : args.getString(Constants.ARG_EMAIL);

        if (email == null || email.trim().isEmpty()) {
            binding.verifyHint.setText("Không tìm thấy email cần xác thực.");
            binding.verifyButton.setEnabled(false);
            binding.resendButton.setEnabled(false);
            return;
        }

        email = email.trim();

        binding.verifyHint.setText(email);
        if (savedInstanceState != null) {
            resendAt = savedInstanceState.getLong("resendAt");
        } else if (!args.getBoolean("pending") && resendAt == 0) {
            resendAt = android.os.SystemClock.elapsedRealtime() + 60000;
        }
        startCountdown();

        binding.verifyButton.setOnClickListener(v -> submit());

        binding.resendButton.setOnClickListener(v -> {
            if (!verifying && !resending) {
                viewModel.resendVerification(email);
            }
        });

        if (Constants.USE_MOCK_DATA) {
            binding.mockHint.setVisibility(View.VISIBLE);
            binding.mockHint.setText(
                    "Đang dùng dữ liệu giả. Mã xác thực: 123456"
            );
        }

        viewModel.getVerifyResult().observe(
                getViewLifecycleOwner(),
                this::renderVerify
        );

        viewModel.getResendResult().observe(
                getViewLifecycleOwner(),
                this::renderResend
        );
    }

    private void submit() {
        if (verifying || resending) {
            return;
        }

        String code = binding.codeInput.getText()
                .toString().trim();

        if (!code.matches("[0-9]{6}")) {
            showError("Nhập đúng mã gồm 6 chữ số.");
            return;
        }

        viewModel.verify(email, code);
    }

    private void renderVerify(Resource<Void> result) {
        if (binding == null || result == null) {
            return;
        }

        switch (result.status) {
            case LOADING:
                verifying = true;
                binding.errorText.setVisibility(View.GONE);
                updateButtons();
                break;

            case ERROR:
                verifying = false;
                updateButtons();
                showError(result.message);
                viewModel.clearVerifyResult();
                break;

            case SUCCESS:
                verifying = false;
                updateButtons();
                viewModel.clearVerifyResult();

                Toast.makeText(
                        requireContext(),
                        "Đã kích hoạt tài khoản. Hãy đăng nhập.",
                        Toast.LENGTH_LONG
                ).show();

                NavController navController =
                        NavHostFragment.findNavController(this);

                if (!navController.popBackStack(
                        R.id.loginFragment, false)) {
                    navController.navigate(R.id.loginFragment);
                }
                break;
        }
    }

    private void renderResend(
            Resource<AuthModels.ApiMessage> result) {

        if (binding == null || result == null) {
            return;
        }

        switch (result.status) {
            case LOADING:
                resending = true;
                binding.errorText.setVisibility(View.GONE);
                updateButtons();
                break;

            case ERROR:
                resending = false;
                updateButtons();
                showError(result.message);
                viewModel.clearResendResult();
                break;

            case SUCCESS:
                resending = false;
                resendAt = android.os.SystemClock.elapsedRealtime() + 60000;
                startCountdown();
                binding.errorText.setVisibility(View.GONE);

                // Mã cũ không còn dùng được sau khi gửi lại mã.
                binding.codeInput.setText("");

                String message = "Đã gửi mã mới. Kiểm tra email và Spam.";

                if (result.data != null
                        && result.data.message != null
                        && !result.data.message.trim().isEmpty()) {
                    message = result.data.message;
                }

                Toast.makeText(
                        requireContext(),
                        message,
                        Toast.LENGTH_LONG
                ).show();

                viewModel.clearResendResult();
                break;
        }
    }

    private long resendAt;
    private android.os.CountDownTimer timer;

    @Override
    public void onSaveInstanceState(@NonNull Bundle state) {
        super.onSaveInstanceState(state);
        state.putLong("resendAt", resendAt);
    }

    private void startCountdown() {
        if (timer != null) timer.cancel();
        updateButtons();
        timer = new android.os.CountDownTimer(resendAt - android.os.SystemClock.elapsedRealtime(), 1000) {
            public void onTick(long millis) { updateButtons(); }
            public void onFinish() { updateButtons(); }
        }.start();
    }

    private void updateButtons() {
        boolean busy = verifying || resending;

        binding.verifyButton.setLoading(verifying);
        binding.verifyButton.setEnabled(!busy);

        long seconds = (resendAt - android.os.SystemClock.elapsedRealtime() + 999) / 1000;
        binding.resendButton.setEnabled(!busy && seconds <= 0);
        String text = resending ? "Đang gửi..." : "Gửi lại mã";
        if (seconds > 0) {
            text = String.format(java.util.Locale.ROOT, "Gửi lại sau %02d:%02d", seconds / 60, seconds % 60);
        }
        binding.resendButton.setText(text);
    }

    private void showError(String message) {
        binding.errorText.setText(
                message == null || message.trim().isEmpty()
                        ? "Đã có lỗi xảy ra. Vui lòng thử lại."
                        : message
        );

        binding.errorText.setVisibility(View.VISIBLE);
    }

    @Override
    public void onDestroyView() {
        if (timer != null) timer.cancel();
        super.onDestroyView();
        binding = null;
        verifying = false;
        resending = false;
    }

    /** Một ô nhập chung để dán cả mã, mỗi chữ số được vẽ trong một khung riêng. */
    public static class CodeInput extends AppCompatEditText {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final float dp = getResources().getDisplayMetrics().density;

        public CodeInput(Context context, AttributeSet attrs) {
            super(context, attrs);
            setPadding(0, 0, 0, 0);
            setLongClickable(true);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            String code = getText().toString();
            float step = getWidth() / 6f;
            float middle = getHeight() / 2f;
            getPaint().setTextAlign(Paint.Align.CENTER);
            getPaint().setColor(0xFF191E3C);
            for (int i = 0; i < 6; i++) {
                float x = step * (i + 0.5f);
                boolean active = hasFocus() && i == code.length();
                paint.setStyle(Paint.Style.FILL);
                paint.setColor(active || i < code.length() ? 0xFFFFFFFF : 0xFFF7F9FC);
                float left = i * step + 4 * dp;
                float right = (i + 1) * step - 4 * dp;
                canvas.drawRoundRect(left, 3*dp, right, getHeight()-3*dp, 12*dp, 12*dp, paint);
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(active ? 2*dp : dp);
                paint.setColor(active ? 0xFF2F5BEA : 0xFFE1E6F0);
                canvas.drawRoundRect(left, 3*dp, right, getHeight()-3*dp, 12*dp, 12*dp, paint);
                if (active) canvas.drawLine(x, middle-12*dp, x, middle+12*dp, paint);
                if (i < code.length()) {
                    canvas.drawText(code, i, i+1, x, middle-(getPaint().ascent()+getPaint().descent())/2, getPaint());
                }
            }
        }
    }
}
