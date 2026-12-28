package com.example.ecommerce.ui.shipper;

import com.example.ecommerce.model.ShipperOrder;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

// Đổi dữ liệu đơn thành chữ để hiển thị, dùng chung cho các tab shipper
final class ShipperText {

    private ShipperText() {
    }

    // Backend lưu địa chỉ dạng "Tên - SĐT - số nhà, quận, tỉnh": chỉ lấy phần địa chỉ
    static String fullAddress(ShipperOrder order) {
        if (order.shippingAddress == null) {
            return "";
        }
        String text = order.shippingAddress;
        int position = text.lastIndexOf(" - ");
        if (position < 0) {
            return text.trim();
        }
        return text.substring(position + 3).trim();
    }

    // Hai cụm cuối của địa chỉ, vd "Quận Cầu Giấy, Hà Nội"
    static String shortAddress(ShipperOrder order) {
        String address = fullAddress(order);
        String[] parts = address.split(",");
        if (parts.length <= 2) {
            return address;
        }
        String district = parts[parts.length - 2].trim();
        String city = parts[parts.length - 1].trim();
        return district + ", " + city;
    }

    // "Xác nhận 5 phút trước", tính từ lúc đơn chuyển sang chờ lấy
    static String confirmedAgo(ShipperOrder order) {
        Date time = parseDate(order.updatedAt);
        if (time == null) {
            return "";
        }
        long minutes = (System.currentTimeMillis() - time.getTime()) / 60000;
        if (minutes < 1) {
            return "Vừa xác nhận";
        }
        if (minutes < 60) {
            return "Xác nhận " + minutes + " phút trước";
        }
        long hours = minutes / 60;
        if (hours < 24) {
            return "Xác nhận " + hours + " giờ trước";
        }
        long days = hours / 24;
        return "Xác nhận " + days + " ngày trước";
    }

    static boolean isToday(String dateText) {
        Date time = parseDate(dateText);
        if (time == null) {
            return false;
        }
        Calendar today = Calendar.getInstance();
        Calendar other = Calendar.getInstance();
        other.setTime(time);
        return today.get(Calendar.YEAR) == other.get(Calendar.YEAR)
                && today.get(Calendar.DAY_OF_YEAR) == other.get(Calendar.DAY_OF_YEAR);
    }

    // Trong n ngày gần đây (tính cả hôm nay), vd 7 ngày
    static boolean isWithinDays(String dateText, int days) {
        Date time = parseDate(dateText);
        if (time == null) {
            return false;
        }
        Calendar start = Calendar.getInstance();
        start.add(Calendar.DAY_OF_YEAR, -(days - 1));
        start.set(Calendar.HOUR_OF_DAY, 0);
        start.set(Calendar.MINUTE, 0);
        start.set(Calendar.SECOND, 0);
        start.set(Calendar.MILLISECOND, 0);
        return !time.before(start.getTime());
    }

    static boolean isThisMonth(String dateText) {
        Date time = parseDate(dateText);
        if (time == null) {
            return false;
        }
        Calendar today = Calendar.getInstance();
        Calendar other = Calendar.getInstance();
        other.setTime(time);
        return today.get(Calendar.YEAR) == other.get(Calendar.YEAR)
                && today.get(Calendar.MONTH) == other.get(Calendar.MONTH);
    }

    // Hôm nay chỉ hiện giờ "13:40"; ngày khác thêm ngày tháng "25/12 13:40"
    static String timeOfDay(String dateText) {
        Date time = parseDate(dateText);
        if (time == null) {
            return "";
        }
        if (isToday(dateText)) {
            return new SimpleDateFormat("HH:mm", Locale.US).format(time);
        }
        return new SimpleDateFormat("dd/MM HH:mm", Locale.US).format(time);
    }

    // Quận viết tắt, vd "Quận Tây Hồ, Hà Nội" → "Q. Tây Hồ"
    static String district(ShipperOrder order) {
        String address = shortAddress(order);
        int comma = address.indexOf(",");
        if (comma > 0) {
            address = address.substring(0, comma);
        }
        return address.replace("Quận ", "Q. ").replace("Huyện ", "H. ").trim();
    }

    // "0911222333" → "0911 222 333" cho dễ đọc
    static String phone(String number) {
        if (number == null) {
            return "";
        }
        if (number.length() != 10) {
            return number;
        }
        return number.substring(0, 4) + " " + number.substring(4, 7) + " " + number.substring(7);
    }

    // Ngày backend trả về có dạng 2026-12-28T09:48:22.184+00:00
    static Date parseDate(String dateText) {
        if (dateText == null) {
            return null;
        }
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSXXX", Locale.US);
        try {
            return format.parse(dateText);
        } catch (ParseException e) {
            return null;
        }
    }

    // Chữ cái đầu của tên cuối, vd "Trần Văn Hải" → "H"
    static String initial(String name) {
        if (name == null || name.trim().isEmpty()) {
            return "?";
        }
        String[] words = name.trim().split(" ");
        String lastWord = words[words.length - 1];
        return lastWord.substring(0, 1).toUpperCase();
    }
}
