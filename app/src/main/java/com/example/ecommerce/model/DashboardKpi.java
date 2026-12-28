package com.example.ecommerce.model;

import java.util.ArrayList;
import java.util.List;



public class DashboardKpi {
    public int processingOrders;
    public int pendingOrders;
    public int shippingOrders;
    public int completedOrders;
    public int otherOrders;
    public double todayRevenue;
    public List<TopProduct> topProducts = new ArrayList<>();
    public List<TopCustomer> topCustomers = new ArrayList<>();
    public long timestamp;


    public static class TopProduct {
        public String productId;
        public String productName;
        public int quantity;
    }


    public static class TopCustomer {
        public String customerId;
        public String name;
        public String email;
        public double total;
    }
}
