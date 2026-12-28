package com.example.ecommerce.ui.product;

import android.graphics.Color;

// Đổi tên màu tiếng Việt thành mã màu để vẽ chấm màu. Tên lạ thì trả về màu xám.
public final class ColorNames {

    private ColorNames() {
    }

    public static int toColor(String name) {
        String n = name.toLowerCase();
        if (n.contains("navy") || n.contains("xanh đen") || n.contains("xanh than")) return Color.parseColor("#1E3A5F");
        if (n.contains("xanh lá") || n.contains("rêu")) return Color.parseColor("#3F7D4E");
        if (n.contains("xanh nhạt") || n.contains("xanh da trời")) return Color.parseColor("#8DB8E8");
        if (n.contains("xanh")) return Color.parseColor("#2F5BEA");
        if (n.contains("trắng") || n.contains("kem")) return Color.parseColor("#F7F7F2");
        if (n.contains("đen")) return Color.parseColor("#1B1B1F");
        if (n.contains("đỏ") || n.contains("đô")) return Color.parseColor("#B33A3A");
        if (n.contains("hồng")) return Color.parseColor("#E88AA8");
        if (n.contains("vàng")) return Color.parseColor("#E8C547");
        if (n.contains("cam")) return Color.parseColor("#E8833A");
        if (n.contains("nâu")) return Color.parseColor("#7A5233");
        if (n.contains("be") || n.contains("cát")) return Color.parseColor("#D8C6A6");
        if (n.contains("tím")) return Color.parseColor("#7C5CBF");
        if (n.contains("ghi") || n.contains("xám")) return Color.parseColor("#9AA0A6");
        return Color.parseColor("#C4C8D0");
    }
}
