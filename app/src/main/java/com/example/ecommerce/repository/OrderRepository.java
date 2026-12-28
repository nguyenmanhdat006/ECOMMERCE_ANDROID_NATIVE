package com.example.ecommerce.repository;

import com.example.ecommerce.model.Order;
import com.example.ecommerce.service.ApiService;
import com.example.ecommerce.service.RetrofitClient;
import com.example.ecommerce.util.Constants;

import java.util.ArrayList;
import java.util.List;




public class OrderRepository extends BaseRepository {

    private final ApiService api = Constants.USE_MOCK_DATA ? null : RetrofitClient.getApiService();

    public void createOrder(Order.Request request, RepositoryCallback<Order> callback) {
        if (Constants.USE_MOCK_DATA) {
            Order order = MockStore.createOrder(request);
            if (order == null) {
                MockDataSource.error(callback, "Một số sản phẩm không đủ hàng.");
            } else {
                MockDataSource.success(callback, order);
            }
            return;
        }
        enqueue(api.createOrder(request), callback);
    }

    public void getOrders(RepositoryCallback<List<Order>> callback) {
        if (Constants.USE_MOCK_DATA) {
            MockDataSource.success(callback, MockStore.getOrders());
            return;
        }
        enqueue(api.getMyOrders(), callback);
    }

    public void getOrder(String orderId, RepositoryCallback<Order> callback) {
        if (Constants.USE_MOCK_DATA) {
            Order order = MockStore.getOrder(orderId);
            if (order == null) {
                MockDataSource.error(callback, "Không tìm thấy dữ liệu.");
            } else {
                MockDataSource.success(callback, order);
            }
            return;
        }
        enqueue(api.getOrder(orderId), callback);
    }

    public void cancelOrder(String orderId, RepositoryCallback<Void> callback) {
        if (Constants.USE_MOCK_DATA) {
            String error = MockStore.cancelPendingOrder(orderId);
            if (error == null) {
                MockDataSource.success(callback, (Void) null);
            } else {
                MockDataSource.error(callback, error);
            }
            return;
        }
        enqueue(api.cancelMyOrder(orderId), callback);
    }


    public void getUnreviewedItems(RepositoryCallback<List<Order.OrderItem>> callback) {
        if (Constants.USE_MOCK_DATA) {
            MockDataSource.success(callback, MockStore.getUnreviewedItems());
            return;
        }
        getOrders(new RepositoryCallback<List<Order>>() {
            @Override
            public void onSuccess(List<Order> orders) {
                List<Order.OrderItem> unreviewed = new ArrayList<>();
                if (orders != null) {
                    for (Order order : orders) {
                        if (order == null || !"PAID".equals(order.status) || order.orderItems == null) {
                            continue;
                        }
                        for (Order.OrderItem item : order.orderItems) {
                            if (item != null && item.productId != null && !item.reviewed) {
                                unreviewed.add(item);
                            }
                        }
                    }
                }
                callback.onSuccess(unreviewed);
            }

            @Override
            public void onError(String message) {
                callback.onError(message);
            }

            @Override
            public void onHttpError(int statusCode, String message) {
                callback.onHttpError(statusCode, message);
            }
        });
    }
}
