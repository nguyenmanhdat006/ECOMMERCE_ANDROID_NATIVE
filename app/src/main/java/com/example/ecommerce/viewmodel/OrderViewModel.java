package com.example.ecommerce.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.ecommerce.model.Order;
import com.example.ecommerce.repository.OrderRepository;
import com.example.ecommerce.util.Resource;

import java.util.List;

/**
 * Quản lý dữ liệu lịch sử đơn hàng và sản phẩm chờ đánh giá.
 */
public class OrderViewModel extends ViewModel {

    private final OrderRepository repository = new OrderRepository();

    private final MutableLiveData<Resource<List<Order>>> orders = new MutableLiveData<>();
    private final MutableLiveData<Resource<Order>> order = new MutableLiveData<>();
    private final MutableLiveData<Resource<List<Order.OrderItem>>> unreviewed = new MutableLiveData<>();

    public LiveData<Resource<List<Order>>> getOrders() { return orders; }

    public LiveData<Resource<Order>> getOrder() { return order; }

    public LiveData<Resource<List<Order.OrderItem>>> getUnreviewed() { return unreviewed; }

    public void loadOrders() {
        orders.setValue(Resource.<List<Order>>loading());
        repository.getOrders(new ResourceCallback<>(orders));
    }

    public void loadOrder(String orderId) {
        order.setValue(Resource.<Order>loading());
        repository.getOrder(orderId, new ResourceCallback<>(order));
    }

    public void loadUnreviewed() {
        unreviewed.setValue(Resource.<List<Order.OrderItem>>loading());
        repository.getUnreviewedItems(new ResourceCallback<>(unreviewed));
    }
}
