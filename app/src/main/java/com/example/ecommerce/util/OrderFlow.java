package com.example.ecommerce.util;

// Quy tắc đổi trạng thái đơn hàng của backend (xem docs/API_CONTRACT.md mục 8.4).
// Backend chỉ cho chuyển theo luồng sau, nên app chỉ hiện những trạng thái kế tiếp hợp lệ:
//
//   PENDING      → SHIPPING, CANCELED
//   SHIPPING     → WAIT_DELIVER, CANCELED
//   WAIT_DELIVER → PAID, REFUND
//   PAID         → REFUND
//   CANCELED, REFUND: trạng thái cuối, không chuyển tiếp được
public final class OrderFlow {

    // Trạng thái thanh toán (PATCH /api/orders/{id}/payment-status)
    public static final String[] PAYMENT_STATUSES = {"UNPAID", "PAID", "FAILED", "REFUND"};

    private OrderFlow() {
    }

    // Những trạng thái đơn có thể chuyển sang từ trạng thái hiện tại (rỗng nếu là trạng thái cuối)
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

    // true nếu được phép chuyển từ trạng thái "from" sang "to"
    public static boolean canMove(String from, String to) {
        for (String next : nextStatuses(from)) {
            if (next.equals(to)) {
                return true;
            }
        }
        return false;
    }

    // Chỉ xóa được đơn đã hủy hoặc đã hoàn trả
    public static boolean canDelete(String status) {
        return "CANCELED".equals(status) || "REFUND".equals(status);
    }

    // Tên hiển thị của trạng thái đơn (giống chữ ở màn Đơn hàng của khách)
    public static String statusLabel(String code) {
        if (code == null) {
            return "";
        }
        switch (code) {
            case "PENDING":
                return "Chờ xử lý";
            case "SHIPPING":
                return "Đang giao";
            case "WAIT_DELIVER":
                return "Chờ nhận";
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

    // Tên hiển thị của trạng thái thanh toán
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