package com.example.ecommerce.model;

import java.util.ArrayList;
import java.util.List;

// B2 Dashboard (Admin): số liệu tổng quan trả về từ GET /api/dashboard/kpi.
// Tên trường trùng tên khóa trong JSON của backend để Gson tự điền.
public class DashboardKpi {
    public int processingOrders;      // số đơn đang xử lý: chờ xác nhận + đang giao + chờ nhận
    public double todayRevenue;       // backend đặt tên "today" nhưng thực tế là tổng doanh thu các đơn hoàn thành
    public List<TopProduct> topProducts = new ArrayList<>();
    public List<TopCustomer> topCustomers = new ArrayList<>();
    public long timestamp;            // thời điểm backend tính số liệu (mili giây)

    // Một dòng "sản phẩm bán chạy"
    public static class TopProduct {
        public String productId;
        public String productName;
        public int quantity;          // tổng số lượng đã bán
    }

    // Một dòng "khách mua nhiều nhất"
    public static class TopCustomer {
        public String customerId;
        public String email;
        public double total;          // tổng tiền các đơn hoàn thành
    }
}
