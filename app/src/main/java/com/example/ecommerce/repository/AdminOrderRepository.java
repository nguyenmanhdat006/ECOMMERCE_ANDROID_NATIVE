package com.example.ecommerce.repository;

import com.example.ecommerce.model.AdminModels;
import com.example.ecommerce.model.Order;
import com.example.ecommerce.service.ApiService;
import com.example.ecommerce.service.RetrofitClient;
import com.example.ecommerce.util.Constants;

import java.util.List;




public class AdminOrderRepository extends BaseRepository {

    private final ApiService api = Constants.USE_MOCK_DATA ? null : RetrofitClient.getApiService();


    public void getAllOrders(int page, int size, RepositoryCallback<List<Order>> callback) {
        if (Constants.USE_MOCK_DATA) {
            MockDataSource.getAdminOrders(page, size, callback);
            return;
        }
        enqueue(api.getAllOrders(page, size), callback);
    }


    public void updateStatus(String orderId, String newStatus, RepositoryCallback<Void> callback) {
        if (Constants.USE_MOCK_DATA) {
            replyMock(MockStore.setOrderStatus(orderId, newStatus), callback);
            return;
        }
        enqueue(api.updateOrderStatus(orderId, new AdminModels.StatusRequest(newStatus)), callback);
    }


    public void updatePaymentStatus(String orderId, String newStatus, RepositoryCallback<Void> callback) {
        if (Constants.USE_MOCK_DATA) {
            replyMock(MockStore.setOrderPaymentStatus(orderId, newStatus), callback);
            return;
        }
        enqueue(api.updateOrderPaymentStatus(orderId, new AdminModels.StatusRequest(newStatus)), callback);
    }


    public void deleteOrder(String orderId, RepositoryCallback<Void> callback) {
        if (Constants.USE_MOCK_DATA) {
            replyMock(MockStore.deleteOrder(orderId), callback);
            return;
        }
        enqueue(api.deleteOrder(orderId), callback);
    }


    private void replyMock(String errorMessage, RepositoryCallback<Void> callback) {
        if (errorMessage == null) {
            MockDataSource.success(callback, (Void) null);
        } else {
            MockDataSource.error(callback, errorMessage);
        }
    }
}