package com.example.ecommerce.ui.shipper;

import com.example.ecommerce.model.ShipperOrder;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;


final class ShipperText {

    private ShipperText() {
    }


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

    // Kiểm tra ngày giờ có thuộc hôm nay hay không.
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


    // Kiểm tra ngày giờ có nằm trong số ngày gần nhất (tính cả hôm nay) hay không.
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

    // Kiểm tra ngày giờ có thuộc tháng hiện tại hay không.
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


    static String district(ShipperOrder order) {
        String address = shortAddress(order);
        int comma = address.indexOf(",");
        if (comma > 0) {
            address = address.substring(0, comma);
        }
        return address.replace("Quận ", "Q. ").replace("Huyện ", "H. ").trim();
    }


    static String phone(String number) {
        if (number == null) {
            return "";
        }
        if (number.length() != 10) {
            return number;
        }
        return number.substring(0, 4) + " " + number.substring(4, 7) + " " + number.substring(7);
    }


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


    static String initial(String name) {
        if (name == null || name.trim().isEmpty()) {
            return "?";
        }
        String[] words = name.trim().split(" ");
        String lastWord = words[words.length - 1];
        return lastWord.substring(0, 1).toUpperCase();
    }
}
