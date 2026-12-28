package com.example.ecommerce.ui.auth;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavOptions;
import androidx.navigation.fragment.NavHostFragment;

import com.example.ecommerce.R;
import com.example.ecommerce.ui.common.LoginPromptView;

/** Thay màn hình riêng tư khi phiên hết hạn, chờ người dùng bấm Đăng nhập lại. */
public class SessionExpiredFragment extends Fragment {
    public SessionExpiredFragment() {
        super(R.layout.fragment_session_expired);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        LoginPromptView prompt = view.findViewById(R.id.login_prompt);
        prompt.showExpiredSession();
        prompt.setOnLoginClickListener(v -> {
            NavOptions options = new NavOptions.Builder()
                    .setPopUpTo(R.id.sessionExpiredFragment, true).build();
            NavHostFragment.findNavController(this).navigate(R.id.loginFragment, null, options);
        });
    }
}
