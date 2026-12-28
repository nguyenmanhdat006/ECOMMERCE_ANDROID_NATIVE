package com.example.ecommerce.ui.common;

import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.widget.TextView;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;

import com.example.ecommerce.R;
import com.google.android.material.snackbar.Snackbar;

/** Thông báo tạm gắn với Activity để vẫn hiện khi form vừa đóng. */
public final class AppNotice {
    private AppNotice() {}

    public static void success(Fragment fragment, String message) {
        show(fragment, message, false);
    }

    public static void error(Fragment fragment, String message) {
        show(fragment, message, true);
    }

    private static void show(Fragment fragment, String message, boolean error) {
        FragmentActivity activity = fragment.getActivity();
        if (activity == null || message == null || message.trim().isEmpty()) return;
        View root = activity.findViewById(R.id.root);
        // Chờ điều hướng cập nhật thanh tab trước khi chọn vị trí hiển thị.
        root.post(() -> {
            if (activity.isFinishing() || activity.isDestroyed()) return;
            Snackbar bar = Snackbar.make(root, message.trim(),
                    error ? Snackbar.LENGTH_LONG : 2800);
            View tabs = activity.findViewById(R.id.bottom_nav);
            if (tabs.isShown()) bar.setAnchorView(tabs);

            float dp = activity.getResources().getDisplayMetrics().density;
            GradientDrawable card = new GradientDrawable();
            card.setColor(activity.getColor(R.color.surface));
            card.setCornerRadius(16 * dp);
            card.setStroke(Math.round(dp), activity.getColor(R.color.stroke));
            bar.getView().setBackground(card);
            bar.getView().setElevation(6 * dp);

            TextView text = bar.getView().findViewById(com.google.android.material.R.id.snackbar_text);
            text.setTextColor(activity.getColor(R.color.text_primary));
            text.setTextSize(14);
            text.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            text.setMaxLines(5);
            text.setGravity(android.view.Gravity.CENTER_VERTICAL);
            text.setCompoundDrawablePadding(Math.round(12 * dp));
            text.setCompoundDrawablesRelativeWithIntrinsicBounds(
                    error ? R.drawable.ic_error : R.drawable.ic_check_circle, 0, 0, 0);
            text.setCompoundDrawableTintList(android.content.res.ColorStateList.valueOf(
                    activity.getColor(error ? R.color.danger : R.color.success)));
            bar.show();
        });
    }
}
