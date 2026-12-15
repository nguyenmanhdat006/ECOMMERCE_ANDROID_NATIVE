package com.example.ecommerce.util;

import java.text.Normalizer;
import java.util.Locale;
import java.util.regex.Pattern;

/** So khớp từ khóa tìm kiếm, bỏ qua chữ hoa và dấu tiếng Việt. */
public final class SearchText {

    private static final Pattern ACCENTS = Pattern.compile("\\p{M}+");

    private SearchText() {
    }

    public static String normalize(String text) {
        if (text == null) {
            return "";
        }
        String lowercase = text.trim().toLowerCase(Locale.ROOT);
        String separated = Normalizer.normalize(lowercase, Normalizer.Form.NFD);
        return ACCENTS.matcher(separated).replaceAll("").replace('đ', 'd');
    }

    /** Từ khóa được chuẩn hóa một lần trước khi duyệt danh sách. */
    public static boolean matches(String keyword, String... fields) {
        if (keyword.isEmpty()) {
            return true;
        }
        for (String field : fields) {
            if (normalize(field).contains(keyword)) {
                return true;
            }
        }
        return false;
    }
}
