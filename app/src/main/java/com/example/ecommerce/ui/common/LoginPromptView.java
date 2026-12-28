package com.example.ecommerce.ui.common;

import android.content.Context;
import android.util.AttributeSet;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import androidx.fragment.app.Fragment;

import com.example.ecommerce.util.SessionManager;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;

import com.example.ecommerce.R;

/**
 * Giao diện gợi ý người dùng đăng nhập tài khoản để truy cập tính năng.
 */
public class LoginPromptView extends LinearLayout {

    private final TextView message;
    private final TextView loginButton;

    public LoginPromptView(Context context) {
        this(context, null);
    }

    public LoginPromptView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        setOrientation(VERTICAL);
        setGravity(Gravity.CENTER);
        LayoutInflater.from(context).inflate(R.layout.view_login_prompt, this, true);
        message = findViewById(R.id.prompt_message);
        loginButton = findViewById(R.id.prompt_button);
    }

    public void showExpiredSession() {
        message.setText(R.string.session_expired);
        loginButton.setText(R.string.login_again);
        setVisibility(VISIBLE);
    }

    public void setMessage(String text) {
        message.setText(text);
    }

    public void setOnLoginClickListener(@Nullable OnClickListener listener) {
        loginButton.setOnClickListener(listener);
    }
}
