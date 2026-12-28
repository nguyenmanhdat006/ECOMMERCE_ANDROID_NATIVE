package com.example.ecommerce.repository;

import com.example.ecommerce.model.ShipperOrder;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

/**
 * DỮ LIỆU GIẢ cho shipper (USE_MOCK_DATA = true). Đăng nhập: shipper@example.com / Test@12345.
 * Có 3 đơn chờ lấy; đơn SE-20261225-008 giả như đã bị shipper khác nhận (bấm Nhận sẽ báo 409).
 * Có sẵn 4 đơn đã xong (3 hôm nay, 1 cách đây 3 ngày) để tab Đã xong có dữ liệu.
 */
final class MockShipperStore {

    static final String SHIPPER_EMAIL = "shipper@example.com";
    private static final String TAKEN_ORDER_ID = "mock-ship-3";

    private static final List<ShipperOrder> ORDERS = new ArrayList<>();

    private MockShipperStore() {
    }

    private static void seedIfNeeded() {
        if (!ORDERS.isEmpty()) {
            return;
        }
        ShipperOrder first = newOrder("mock-ship-1", "SE-20261225-011", 5, "Lê Minh", "0912000111",
                "25 Xuân Thủy, Quận Cầu Giấy, Hà Nội");
        addItem(first, "Áo sơ mi caro xanh đen", "Xanh", "M", 1, 459000);
        addItem(first, "Quần jeans slim fit", "Xanh đậm", "31", 2, 788000);
        ORDERS.add(first);

        ShipperOrder second = newOrder("mock-ship-2", "SE-20261225-009", 18, "Vũ Lan", "0933444555",
                "8 Tôn Đức Thắng, Quận Đống Đa, Hà Nội");
        addItem(second, "Đầm xanh dạo phố", "Xanh", "S", 1, 520000);
        ORDERS.add(second);

        ShipperOrder third = newOrder(TAKEN_ORDER_ID, "SE-20261225-008", 32, "Đỗ Quang", "0977888999",
                "102 Bà Triệu, Quận Hai Bà Trưng, Hà Nội");
        addItem(third, "Áo thun basic", "Trắng", "L", 2, 398000);
        addItem(third, "Mũ lưỡi trai", "Đen", "Free size", 1, 410000);
        ORDERS.add(third);

        // Đơn đã xong: 3 hôm nay, 1 cách đây 3 ngày
        ShipperOrder done1 = newOrder("mock-done-1", "SE-20261225-010", 50, "Hoàng Nam", "0901222333",
                "15 Quảng An, Quận Tây Hồ, Hà Nội");
        addItem(done1, "Áo polo pique", "Xanh navy", "L", 2, 698000);
        markDone(done1, true, null, 40);
        ORDERS.add(done1);

        ShipperOrder done2 = newOrder("mock-done-2", "SE-20261225-006", 200, "Bùi Trang", "0904555666",
                "3 Hàng Bài, Quận Hoàn Kiếm, Hà Nội");
        addItem(done2, "Đầm suông tay lỡ", "Be", "M", 1, 890000);
        done2.paymentMethod = "VNPAY"; // đã trả online, shipper không thu tiền
        markDone(done2, true, null, 180);
        ORDERS.add(done2);

        ShipperOrder done3 = newOrder("mock-done-3", "SE-20261225-004", 260, "Ngô Hà", "0906777888",
                "40 Lò Đúc, Quận Hai Bà Trưng, Hà Nội");
        addItem(done3, "Áo thun basic", "Trắng", "L", 2, 808000);
        markDone(done3, false, "Khách không nghe máy", 240);
        ORDERS.add(done3);

        ShipperOrder done4 = newOrder("mock-done-4", "SE-20261222-003", 3 * 24 * 60, "Phạm Hoa", "0908999000",
                "88 Nguyễn Trãi, Quận Thanh Xuân, Hà Nội");
        addItem(done4, "Áo sơ mi oxford tay dài", "Trắng", "M", 1, 459000);
        markDone(done4, true, null, 3 * 24 * 60 - 30);
        ORDERS.add(done4);
    }

    // Biến một đơn mẫu thành đơn đã giao xong (success) hoặc khách không nhận
    private static void markDone(ShipperOrder order, boolean success, String note, int minutesAgo) {
        if (success) {
            order.status = "PAID";
            order.paymentStatus = "PAID";
        } else {
            order.status = "REFUND";
            order.deliveryNote = note;
        }
        order.amountToCollect = 0;
        order.updatedAt = timeAgo(minutesAgo);
    }

    static List<ShipperOrder> available() {
        seedIfNeeded();
        List<ShipperOrder> result = new ArrayList<>();
        for (ShipperOrder order : ORDERS) {
            if ("SHIPPING".equals(order.status)) {
                result.add(order);
            }
        }
        return result;
    }

    static List<ShipperOrder> mine(String group) {
        seedIfNeeded();
        List<ShipperOrder> result = new ArrayList<>();
        for (ShipperOrder order : ORDERS) {
            boolean isDone = "PAID".equals(order.status) || "REFUND".equals(order.status);
            boolean isDelivering = "WAIT_DELIVER".equals(order.status);
            if (ShipperRepository.GROUP_DONE.equals(group) && isDone) {
                result.add(order);
            }
            if (ShipperRepository.GROUP_DELIVERING.equals(group) && isDelivering) {
                result.add(order);
            }
        }
        return result;
    }

    static ShipperOrder find(String id) {
        seedIfNeeded();
        for (ShipperOrder order : ORDERS) {
            if (order.id.equals(id)) {
                return order;
            }
        }
        return null;
    }

    // Trả về null nếu không nhận được (repository sẽ báo 409)
    static ShipperOrder claim(String id) {
        ShipperOrder order = find(id);
        if (order == null || id.equals(TAKEN_ORDER_ID) || !"SHIPPING".equals(order.status)) {
            return null;
        }
        order.status = "WAIT_DELIVER";
        order.updatedAt = timeAgo(0);
        return order;
    }

    // Trả về null nếu đơn không còn đang giao
    static ShipperOrder deliver(String id, ShipperOrder.DeliveryResult result) {
        ShipperOrder order = find(id);
        if (order == null || !"WAIT_DELIVER".equals(order.status)) {
            return null;
        }
        if (result.success) {
            order.status = "PAID";
            order.paymentStatus = "PAID";
            order.amountToCollect = 0;
        } else {
            order.status = "REFUND";
            order.deliveryNote = result.note;
        }
        order.updatedAt = timeAgo(0);
        return order;
    }

    private static ShipperOrder newOrder(String id, String number, int minutesAgo, String customer, String phone,
                                         String address) {
        ShipperOrder order = new ShipperOrder();
        order.id = id;
        order.orderNumber = number;
        order.orderDate = timeAgo(minutesAgo + 60);
        order.updatedAt = timeAgo(minutesAgo);
        order.status = "SHIPPING";
        order.paymentStatus = "UNPAID";
        order.paymentMethod = "COD";
        order.customerName = customer;
        order.customerPhone = phone;
        order.shippingAddress = customer + " - " + phone + " - " + address; // giống cách backend lưu
        return order;
    }

    private static void addItem(ShipperOrder order, String name, String color, String size, int quantity, double price) {
        ShipperOrder.Item item = new ShipperOrder.Item();
        item.productName = name;
        item.color = color;
        item.size = size;
        item.quantity = quantity;
        item.totalPrice = price;
        order.items.add(item);
        order.itemCount = order.itemCount + quantity;
        order.totalAmount = order.totalAmount + price;
        order.amountToCollect = order.totalAmount;
    }

    // Thời điểm cách đây vài phút, cùng dạng ngày backend trả về
    private static String timeAgo(int minutes) {
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSXXX", Locale.US);
        format.setTimeZone(TimeZone.getTimeZone("UTC"));
        Date time = new Date(System.currentTimeMillis() - minutes * 60000L);
        return format.format(time);
    }
}
