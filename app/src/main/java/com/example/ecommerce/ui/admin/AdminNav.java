package com.example.ecommerce.ui.admin;

import androidx.fragment.app.Fragment;
import androidx.lifecycle.SavedStateHandle;
import androidx.navigation.NavBackStackEntry;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;

// Báo cho màn hình trước biết dữ liệu đã đổi (vừa lưu, vừa xóa) để nó tải lại.
// Màn trước gọi onDataChanged(...), màn sau gọi markChanged(...) hoặc backWithChange(...).
public final class AdminNav {

    private static final String KEY_DATA_CHANGED = "dataChanged";

    private AdminNav() {
    }

    // Đánh dấu "đã đổi" cho màn hình ngay trước màn này
    public static void markChanged(Fragment fragment) {
        NavBackStackEntry previous = NavHostFragment.findNavController(fragment).getPreviousBackStackEntry();
        if (previous != null) {
            previous.getSavedStateHandle().set(KEY_DATA_CHANGED, true);
        }
    }

    // Đánh dấu "đã đổi" rồi quay lại màn trước
    public static void backWithChange(Fragment fragment) {
        markChanged(fragment);
        NavHostFragment.findNavController(fragment).popBackStack();
    }

    // Khi quay lại màn này mà dữ liệu đã đổi thì chạy onChanged (ví dụ tải lại danh sách).
    // screenId là id của chính màn này trong nav_graph.xml. Phải truyền id vì lúc quay lại,
    // màn này được dựng lại trước khi NavController coi nó là "màn hiện tại".
    public static void onDataChanged(Fragment fragment, int screenId, Runnable onChanged) {
        NavController navController = NavHostFragment.findNavController(fragment);
        NavBackStackEntry entry = navController.getBackStackEntry(screenId);
        SavedStateHandle state = entry.getSavedStateHandle();
        state.<Boolean>getLiveData(KEY_DATA_CHANGED, false).observe(fragment.getViewLifecycleOwner(), changed -> {
            if (changed) {
                state.set(KEY_DATA_CHANGED, false);
                onChanged.run();
            }
        });
    }
}
