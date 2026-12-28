package com.example.ecommerce.util;

import android.widget.Toast;

import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;

import com.example.ecommerce.R;




public final class AuthGuard {

    private AuthGuard() {
    }


    public static boolean requireLogin(Fragment fragment) {
        if (SessionManager.isLoggedIn()) {
            return true;
        }
        Toast.makeText(fragment.requireContext(), "Vui lòng đăng nhập để tiếp tục", Toast.LENGTH_SHORT).show();
        NavHostFragment.findNavController(fragment).navigate(R.id.loginFragment);
        return false;
    }
}
