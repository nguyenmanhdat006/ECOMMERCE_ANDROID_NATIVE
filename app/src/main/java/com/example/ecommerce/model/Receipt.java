package com.example.ecommerce.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Phiếu nhập kho (xem docs/API_CONTRACT.md mục 11).
 * status: PENDING (chờ duyệt), APPROVED (đã duyệt, đã cộng kho), CANCELLED (đã hủy).
 * Lưu ý: phiếu nhập viết "CANCELLED" (hai chữ L), khác với đơn hàng viết "CANCELED".
 */
public class Receipt {

    public static final String PENDING = "PENDING";
    public static final String APPROVED = "APPROVED";
    public static final String CANCELLED = "CANCELLED";

    public String id;
    public String receiptNumber;
    public String supplierName;
    public String receiptDate;
    public double totalAmount;
    public String status;
    public String notes;
    public List<Item> items = new ArrayList<>();

    /** Một dòng của phiếu: nhập bao nhiêu cái của biến thể nào, giá vốn bao nhiêu. */
    public static class Item {
        public String id;
        public String productId;
        public String productVariantId;
        public String productName;
        public String color;
        public String size;
        public int quantity;
        public double unitCost;
        public double totalCost;

        // "Trắng, M"
        public String variantText() {
            return color + ", " + size;
        }
    }

    /** Dữ liệu gửi lên khi tạo phiếu (POST) hoặc sửa phiếu (PUT). */
    public static class Request {
        public String receiptNumber;
        public String supplierName;
        public String status;
        public String notes;
        public List<RequestItem> items = new ArrayList<>();
    }

    /** Một dòng gửi lên: chỉ cần id biến thể, số lượng và giá vốn. */
    public static class RequestItem {
        public String productVariantId;
        public int quantity;
        public double unitCost;

        public RequestItem(String productVariantId, int quantity, double unitCost) {
            this.productVariantId = productVariantId;
            this.quantity = quantity;
            this.unitCost = unitCost;
        }
    }

    // Đổi danh sách dòng đang nhập (hoặc đang xem) thành dữ liệu gửi lên backend
    public static Request buildRequest(String receiptNumber, String supplierName, String notes,
                                       String status, List<Item> lines) {
        Request request = new Request();
        request.receiptNumber = receiptNumber;
        request.supplierName = supplierName;
        request.notes = notes;
        request.status = status;
        for (Item line : lines) {
            request.items.add(new RequestItem(line.productVariantId, line.quantity, line.unitCost));
        }
        return request;
    }

    // Tên hiển thị của trạng thái phiếu
    public static String statusLabel(String code) {
        if (PENDING.equals(code)) {
            return "Chờ duyệt";
        }
        if (APPROVED.equals(code)) {
            return "Đã duyệt";
        }
        if (CANCELLED.equals(code)) {
            return "Đã hủy";
        }
        return code == null ? "" : code;
    }
}