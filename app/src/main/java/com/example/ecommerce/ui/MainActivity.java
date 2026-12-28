package com.example.ecommerce.ui;

import android.os.Bundle;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.navigation.NavController;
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
        });

        // Đã đăng nhập sẵn bằng tài khoản shipper thì vào thẳng màn giao hàng
        if (savedInstanceState == null && SessionManager.isShipper()) {
            navController.navigate(R.id.shipperHomeFragment, null,
                    new NavOptions.Builder().setPopUpTo(R.id.homeFragment, true).build());
        }
    }
}
