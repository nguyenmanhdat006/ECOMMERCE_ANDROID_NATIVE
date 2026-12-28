package com.example.ecommerce.ui.common;

import android.view.ViewGroup;
import android.content.Context;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.DrawableRes;
import androidx.annotation.Nullable;

import androidx.fragment.app.Fragment;
import androidx.navigation.NavOptions;
import androidx.navigation.fragment.NavHostFragment;

import com.example.ecommerce.R;
import com.example.ecommerce.util.Resource;
import com.example.ecommerce.util.SessionManager;

public class StateView extends FrameLayout {

    private final View progress;
    private final View messageGroup;
    private final ImageView icon;
    private final TextView message;
    private final TextView retryButton;

    public StateView(Context context) {
        this(context, null);
    }

    public StateView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        LayoutInflater.from(context).inflate(R.layout.view_state, this, true);
        progress = findViewById(R.id.state_progress);
        messageGroup = findViewById(R.id.state_message_group);
        icon = findViewById(R.id.state_icon);
        message = findViewById(R.id.state_message);
        retryButton = findViewById(R.id.state_retry);
        hide();
    }

    public void showLoading() {
        setVisibility(VISIBLE);
        progress.setVisibility(VISIBLE);
        messageGroup.setVisibility(GONE);
    }

    public void showEmpty(String text) {
        show(text, R.drawable.ic_search, null);
    }

    public void showEmpty(String text, int iconRes) {
        show(text, iconRes, null);
    }

    /** Chỉ dùng ở màn yêu cầu đăng nhập. Lỗi mạng và lỗi máy chủ có thể tải lại. */
    /** Giữ nguyên Fragment khi hết phiên, ẩn nội dung riêng tư của form đang mở. */
    public static View protect(Fragment fragment, View content) {
        FrameLayout container = new FrameLayout(content.getContext());
        container.addView(content);
        SessionManager.expired().observe(fragment.getViewLifecycleOwner(), expired -> {
            if (!Boolean.TRUE.equals(expired)) return;
            content.setVisibility(GONE);
            if (container.getChildCount() > 1) return;
            StateView state = new StateView(content.getContext(), null);
            state.showLoginAgain(fragment);
            container.addView(state, ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT);
        });
        return container;
    }

    public void showProtectedError(Fragment fragment, Resource<?> error, OnClickListener retry) {
        if (error.httpStatus == 401 || !SessionManager.isLoggedIn()) {
            showLoginAgain(fragment);
        } else {
            showError(error.message, error.httpStatus == 403 ? null : retry);
        }
    }

    public void showLoginAgain(Fragment fragment) {
        showAction(getContext().getString(R.string.session_expired), R.drawable.ic_error,
                getContext().getString(R.string.login_again), v -> {
                    NavOptions options = new NavOptions.Builder()
                            .setPopUpTo(R.id.homeFragment, false)
                            .setLaunchSingleTop(true)
                            .build();
                    NavHostFragment.findNavController(fragment).navigate(R.id.loginFragment, null, options);
                });
    }

    public void showError(String text, @Nullable OnClickListener onRetry) {
        retryButton.setText(R.string.retry);
        show(text, R.drawable.ic_error, onRetry);
    }

    public void showAction(String text, @DrawableRes int iconRes, String actionText, OnClickListener onAction) {
        retryButton.setText(actionText);
        show(text, iconRes, onAction);
    }

    public void hide() {
        setVisibility(GONE);
    }

    private void show(String text, int iconRes, @Nullable OnClickListener onRetry) {
        setVisibility(VISIBLE);
        progress.setVisibility(GONE);
        messageGroup.setVisibility(VISIBLE);
        icon.setImageResource(iconRes);
        message.setText(text);
        retryButton.setVisibility(onRetry != null ? VISIBLE : GONE);
        retryButton.setOnClickListener(onRetry);
    }
}
