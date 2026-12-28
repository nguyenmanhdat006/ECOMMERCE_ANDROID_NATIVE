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

    // Icon cho loại sản phẩm (Áo thun, Quần jeans, Váy...). index dùng để đổi màu nền lần lượt
    public static void showTypeIcon(ImageView icon, String typeName, int index) {
        String lower = typeName.toLowerCase();
        int iconId = R.drawable.ic_shirt;
        if (lower.contains("quần")) {
            iconId = R.drawable.ic_pants;
        } else if (lower.contains("váy") || lower.contains("đầm")) {
            iconId = R.drawable.ic_dress;
        } else if (lower.contains("giày") || lower.contains("dép")) {
            iconId = R.drawable.ic_shoe;
        } else if (lower.contains("túi") || lower.contains("balo")) {
            iconId = R.drawable.ic_bag;
        } else if (lower.contains("đồng hồ")) {
            iconId = R.drawable.ic_watch;
        } else if (lower.contains("kính") || lower.contains("mũ") || lower.contains("nón")) {
            iconId = R.drawable.ic_apps;
        }

        int[] backgrounds = {R.color.tile_blue, R.color.tile_green, R.color.tile_yellow, R.color.tile_pink};
        int[] colors = {R.color.primary, R.color.success, R.color.warning, R.color.danger};
        int position = index % backgrounds.length;

        Context context = icon.getContext();
        icon.setImageResource(iconId);
        icon.setBackgroundTintList(ContextCompat.getColorStateList(context, backgrounds[position]));
        icon.setImageTintList(ColorStateList.valueOf(ContextCompat.getColor(context, colors[position])));
    }

    // Chỉ lấy icon của danh mục (không đổi màu)
    public static int iconFor(String categoryName) {
        String lower = categoryName.toLowerCase();
        if (lower.contains("nam")) {
            return R.drawable.ic_shirt;
        }
        if (lower.contains("nữ")) {
            return R.drawable.ic_dress;
        }
        if (lower.contains("phụ kiện")) {
            return R.drawable.ic_watch;
        }
        if (lower.contains("giày") || lower.contains("dép")) {
            return R.drawable.ic_shoe;
        }
        return R.drawable.ic_apps;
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
