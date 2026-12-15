package com.example.ecommerce.repository;

import com.example.ecommerce.model.AdminModels;
import com.example.ecommerce.model.Order;
import com.example.ecommerce.service.ApiService;
import com.example.ecommerce.service.RetrofitClient;
import com.example.ecommerce.util.Constants;

import java.util.List;

// B3 Quản lý đơn hàng (Admin): xem mọi đơn, đổi trạng thái, đổi trạng thái thanh toán, xóa đơn.
// Dùng dữ liệu giả thì gọi MockStore, không thì gọi API thật.
// (Xem một đơn thì dùng lại OrderRepository.getOrder.)
public class AdminOrderRepository extends BaseRepository {

    private final ApiService api = Constants.USE_MOCK_DATA ? null : RetrofitClient.getApiService();

    // GET /api/orders: mọi đơn của mọi khách
    public void getAllOrders(RepositoryCallback<List<Order>> callback) {
        if (Constants.USE_MOCK_DATA) {
            MockDataSource.success(callback, MockStore.getOrders());
            return;
        }
        enqueue(api.getAllOrders(), callback);
    }

    // PATCH /api/orders/{id}/status
    public void updateStatus(String orderId, String newStatus, RepositoryCallback<Void> callback) {
        if (Constants.USE_MOCK_DATA) {
            replyMock(MockStore.setOrderStatus(orderId, newStatus), callback);
            return;
        }
        enqueue(api.updateOrderStatus(orderId, new AdminModels.StatusRequest(newStatus)), callback);
    }

    // PATCH /api/orders/{id}/payment-status
    public void updatePaymentStatus(String orderId, String newStatus, RepositoryCallback<Void> callback) {
        if (Constants.USE_MOCK_DATA) {
            replyMock(MockStore.setOrderPaymentStatus(orderId, newStatus), callback);
            return;
        }
        enqueue(api.updateOrderPaymentStatus(orderId, new AdminModels.StatusRequest(newStatus)), callback);
    }

    // DELETE /api/orders/{id}: chỉ xóa được đơn đã hủy hoặc hoàn trả
    public void deleteOrder(String orderId, RepositoryCallback<Void> callback) {
        if (Constants.USE_MOCK_DATA) {
            replyMock(MockStore.deleteOrder(orderId), callback);
            return;
        }
        enqueue(api.deleteOrder(orderId), callback);
    }

    // Dữ liệu giả: MockStore trả về null nếu thành công, hoặc một câu lỗi
    private void replyMock(String errorMessage, RepositoryCallback<Void> callback) {
        if (errorMessage == null) {
            MockDataSource.success(callback, (Void) null);
        } else {
            MockDataSource.error(callback, errorMessage);
        }
    }
}