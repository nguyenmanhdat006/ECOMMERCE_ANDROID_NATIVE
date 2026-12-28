package com.example.ecommerce.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.ecommerce.model.Order;
import com.example.ecommerce.repository.OrderRepository;
import com.example.ecommerce.repository.RepositoryCallback;
import com.example.ecommerce.util.Resource;

import java.util.List;




public class OrderViewModel extends ViewModel {

    private final OrderRepository repository = new OrderRepository();

    private final MutableLiveData<Resource<List<Order>>> orders = new MutableLiveData<>();
    private final MutableLiveData<Resource<Order>> order = new MutableLiveData<>();
    private final MutableLiveData<Resource<List<Order.OrderItem>>> unreviewed = new MutableLiveData<>();
    private final MutableLiveData<Resource<String>> cancelResult = new MutableLiveData<>();

    public LiveData<Resource<List<Order>>> getOrders() { return orders; }

    public LiveData<Resource<Order>> getOrder() { return order; }

    public LiveData<Resource<List<Order.OrderItem>>> getUnreviewed() { return unreviewed; }

    public LiveData<Resource<String>> getCancelResult() { return cancelResult; }

    public void clearCancelResult() { cancelResult.setValue(null); }

    public void cancelOrder(String orderId) {
        cancelResult.setValue(Resource.<String>loading());
        repository.cancelOrder(orderId, new RepositoryCallback<Void>() {
            @Override
            public void onSuccess(Void ignored) {
                cancelResult.setValue(Resource.success("Đã hủy đơn hàng."));
            }

            @Override
            public void onError(String message) {
                cancelResult.setValue(Resource.<String>error(message));
            }

            @Override
            public void onHttpError(int statusCode, String message) {
                cancelResult.setValue(Resource.<String>error(message, statusCode));
            }
        });
    }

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
