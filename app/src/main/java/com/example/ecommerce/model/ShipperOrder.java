package com.example.ecommerce.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Đơn hàng phía shipper (ShipperOrderResponse của backend).
 * status: SHIPPING = chờ lấy, WAIT_DELIVER = đang giao, PAID = giao thành công, REFUND = khách không nhận.
 */
public class ShipperOrder {
    public String id;
    public String orderNumber;
    public String orderDate;
    public String updatedAt;
    public String status;
    public String paymentStatus;
    public String paymentMethod;
    public double totalAmount;
    public double amountToCollect; // số tiền shipper phải thu của khách
    public String shippingAddress;
    public String notes;
    public String deliveryNote;    // lý do giao thất bại
    public String customerName;
    public String customerPhone;
    public int itemCount;
    public List<Item> items = new ArrayList<>();

    public static class Item {
        public String productName;
        public String color;
        public String size;
        public int quantity;
        public double totalPrice;
        public String thumbnail;
    }

    /** Gửi lên khi báo kết quả giao. */
    public static class DeliveryResult {
        public boolean success;
        public String note;

        public DeliveryResult(boolean success, String note) {
            this.success = success;
            this.note = note;
        }
    }
}
