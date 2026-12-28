package com.example.ecommerce.ui.common;

import android.content.Context;
import android.content.res.ColorStateList;
import android.widget.ImageView;

import androidx.core.content.ContextCompat;

import com.example.ecommerce.R;

// Icon và màu cho ô danh mục, chọn theo tên danh mục (dùng ở Trang chủ và màn Danh mục)
public final class CategoryStyle {

    private CategoryStyle() {
    }

    public static void showIcon(ImageView icon, String categoryName) {
        String lower = categoryName.toLowerCase();
        int iconId = R.drawable.ic_apps;
        int backgroundId = R.color.tile_blue;
        int colorId = R.color.primary;

        if (lower.contains("nam")) {
            iconId = R.drawable.ic_shirt;
        } else if (lower.contains("nữ")) {
            iconId = R.drawable.ic_dress;
            backgroundId = R.color.tile_pink;
            colorId = R.color.danger;
        } else if (lower.contains("phụ kiện")) {
            iconId = R.drawable.ic_watch;
            backgroundId = R.color.tile_yellow;
            colorId = R.color.warning;
        } else if (lower.contains("giày") || lower.contains("dép")) {
            iconId = R.drawable.ic_shoe;
            backgroundId = R.color.tile_green;
            colorId = R.color.success;
        }

        Context context = icon.getContext();
        icon.setImageResource(iconId);
        icon.setBackgroundTintList(ContextCompat.getColorStateList(context, backgroundId));
        icon.setImageTintList(ColorStateList.valueOf(ContextCompat.getColor(context, colorId)));
    }
}
