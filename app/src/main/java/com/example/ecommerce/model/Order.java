package com.example.ecommerce.model;

import com.google.gson.annotations.SerializedName;

import java.util.ArrayList;
import java.util.List;





public class Order {
    public String id;
    public String orderNumber;
    public String orderDate;
    public double totalAmount;
    public String status;
    public String paymentStatus;
    public String paymentMethod;
    public String shippingAddress;
    public String notes;
    public String customerName;
    public String shipperName;
    public String shipperPhone;
    public List<StatusHistory> statusHistory = new ArrayList<>();
    public List<OrderItem> orderItems = new ArrayList<>();


    public static class StatusHistory {
        public String oldStatus;
        public String newStatus;
        public String createdAt;
    }


    public static class OrderItem {
        public String id;
        public int quantity;
        public double unitPrice;
        public double totalPrice;
        public String productId;
        public String productVariantId;
        public String productName;
        public String thumbnail;


        @SerializedName(value = "isReviewed", alternate = {"reviewed"})
        public boolean reviewed;

        public int reviewRating;
    }


    public static class Request {
        public String shippingAddress;
        public String paymentMethod = "COD";
        public String notes;
        public List<Line> orderItems = new ArrayList<>();
    }


    public static class Line {
        public String productVariantId;
        public int quantity;

        public Line(String productVariantId, int quantity) {
            this.productVariantId = productVariantId;
            this.quantity = quantity;
        }
    }
}
