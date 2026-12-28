package com.example.ecommerce.util;









public final class OrderFlow {


    public static final String[] PAYMENT_STATUSES = {"UNPAID", "PAID", "FAILED", "REFUND"};

    private OrderFlow() {
    }


    public static String[] nextStatuses(String current) {
        if (current == null) {
            return new String[0];
        }
        switch (current) {
            case "PENDING":
                return new String[]{"SHIPPING", "CANCELED"};
            case "SHIPPING":
                return new String[]{"WAIT_DELIVER", "CANCELED"};
            case "WAIT_DELIVER":
                return new String[]{"PAID", "REFUND"};
            case "PAID":
                return new String[]{"REFUND"};
            default:
                return new String[0];
        }
    }


    public static boolean canMove(String from, String to) {
        for (String next : nextStatuses(from)) {
            if (next.equals(to)) {
                return true;
            }
        }
        return false;
    }


    public static boolean canDelete(String status) {
        return "CANCELED".equals(status) || "REFUND".equals(status);
    }


    public static String statusLabel(String code) {
        if (code == null) {
            return "";
        }
        switch (code) {
            case "PENDING":
                return "Chờ xác nhận";
            case "SHIPPING":
                return "Chờ shipper";
            case "WAIT_DELIVER":
                return "Đang giao";
            case "PAID":
                return "Hoàn thành";
            case "CANCELED":
                return "Đã hủy";
            case "REFUND":
                return "Hoàn trả";
            default:
                return code;
        }
    }


    public static String paymentLabel(String code) {
        if (code == null) {
            return "";
        }
        switch (code) {
            case "UNPAID":
                return "Chưa thanh toán";
            case "PAID":
                return "Đã thanh toán";
            case "FAILED":
                return "Thanh toán thất bại";
            case "REFUND":
                return "Đã hoàn tiền";
            default:
                return code;
        }
    }
}
