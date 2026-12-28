package com.example.ecommerce.util;

import java.text.NumberFormat;
import java.util.Locale;




public final class Formatters {

    private Formatters() {
    }

    private static final NumberFormat VND =
            NumberFormat.getNumberInstance(Locale.forLanguageTag("vi-VN"));


    public static String vnd(double amount) {
        return VND.format(amount) + " ₫";
    }


    public static String rating(Double rating) {
        double ratingVal = (rating == null) ? 0.0 : rating;
        return String.format(Locale.US, "%.1f", ratingVal);
    }


    public static String date(String isoText) {
        if (isoText == null || isoText.length() < 10) {
            return "";
        }
        String yyyy = isoText.substring(0, 4);
        String MM = isoText.substring(5, 7);
        String dd = isoText.substring(8, 10);
        return dd + "/" + MM + "/" + yyyy;
    }


    public static String dateTime(String isoText) {
        if (isoText == null || isoText.length() < 16) {
            return "";
        }
        String time = isoText.substring(11, 16);
        return time + " · " + date(isoText);
    }
}
