package com.example.ecommerce.ui;

import android.os.Bundle;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.navigation.NavController;
import androidx.navigation.NavDestination;
import androidx.navigation.NavOptions;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.NavigationUI;

import com.example.ecommerce.R;
import com.example.ecommerce.util.SessionManager;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        EdgeToEdge.enable(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Chừa chỗ cho thanh trạng thái và thanh điều hướng của hệ thống
        View root = findViewById(R.id.root);
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, windowInsets) -> {
            Insets bars = windowInsets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return WindowInsetsCompat.CONSUMED;
        });
        // Tạo host
        NavHostFragment navHost = (NavHostFragment) getSupportFragmentManager().findFragmentById(R.id.nav_host);
        // Lấy controller từ host, host chứa graph
        NavController navController = navHost.getNavController();

        //setup bottom navigation with navController, id của các item trong bottom nav phải trùng với id của các màn hình trong nav_graph.xml
        // setupWithNavController  để khi bấm một tab (bottom) thì nó gọi controller cho thay cho mình
        BottomNavigationView bottomNav = findViewById(R.id.bottom_nav);
        NavigationUI.setupWithNavController(bottomNav, navController);

        //ẩn hoặc hiện thanh tab dưới cùng tùy theo màn hình đang mở
        navController.addOnDestinationChangedListener((controller, destination, arguments) -> {
            int id = destination.getId();
            boolean isTab = id == R.id.homeFragment || id == R.id.cartFragment
                    || id == R.id.ordersFragment || id == R.id.accountFragment;
            bottomNav.setVisibility(isTab ? View.VISIBLE : View.GONE);
            // Kiểm tra cả ngăn xếp đã lưu khi đổi tab hoặc nhấn Quay lại.
            if (Boolean.TRUE.equals(SessionManager.expired().getValue())) {
                root.post(() -> {
                    if (getLifecycle().getCurrentState().isAtLeast(androidx.lifecycle.Lifecycle.State.RESUMED)
                            && Boolean.TRUE.equals(SessionManager.expired().getValue())) {
                        showLoginIfRequired(controller);
                    }
                });
            }
        });

        // Các tab có sẵn LoginPromptView. Màn riêng tư phía trong cần bỏ dữ liệu phiên cũ.
        SessionManager.expired().observe(this, expired -> {
            if (expired) {
                showLoginIfRequired(navController);
            }
        });
    }

    private void showLoginIfRequired(NavController controller) {
        NavDestination screen = controller.getCurrentDestination();
        if (screen == null) {
            return;
        }
        int id = screen.getId();
        if (id == R.id.homeFragment || id == R.id.cartFragment || id == R.id.ordersFragment
                || id == R.id.accountFragment || id == R.id.loginFragment || id == R.id.registerFragment
                || id == R.id.verifyFragment || id == R.id.sessionExpiredFragment
                || id == R.id.categoryFragment || id == R.id.searchFragment
                || id == R.id.productDetailFragment || id == R.id.reviewListFragment) {
            return;
        }
        NavOptions options = new NavOptions.Builder()
                .setPopUpTo(R.id.homeFragment, false)
                .setLaunchSingleTop(true)
                .build();
        controller.navigate(R.id.sessionExpiredFragment, null, options);
    }
}
