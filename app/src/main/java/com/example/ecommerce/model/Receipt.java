package com.example.ecommerce.model;

import java.util.ArrayList;
import java.util.List;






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


        public String variantText() {
            return color + ", " + size;
        }
    }


    public static class Request {
        public String receiptNumber;
        public String supplierName;
        public String status;
        public String notes;
        public List<RequestItem> items = new ArrayList<>();
    }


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