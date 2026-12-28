package com.example.ecommerce.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.ecommerce.model.Order;
import com.example.ecommerce.repository.AdminOrderRepository;
import com.example.ecommerce.repository.OrderRepository;
import com.example.ecommerce.repository.RepositoryCallback;
import com.example.ecommerce.util.Constants;
import com.example.ecommerce.util.Resource;

import java.util.ArrayList;
import java.util.List;




public class AdminOrderViewModel extends ViewModel {

    private final AdminOrderRepository adminRepository = new AdminOrderRepository();
    private final OrderRepository orderRepository = new OrderRepository();

    private final MutableLiveData<Resource<List<Order>>> orders = new MutableLiveData<>();
    private final MutableLiveData<Resource<Order>> order = new MutableLiveData<>();


    private final MutableLiveData<Resource<String>> actionResult = new MutableLiveData<>();

    public LiveData<Resource<List<Order>>> getOrders() {
        return orders;
    }

    public LiveData<Resource<Order>> getOrder() {
        return order;
    }

    public LiveData<Resource<String>> getActionResult() {
        return actionResult;
    }


    public void clearActionResult() {
        actionResult.setValue(null);
    }

    private final List<Order> loadedOrders = new ArrayList<>();
    private int currentPage = 0;
    private boolean hasNextPage = false;
    private boolean isLoading = false;
    private final MutableLiveData<Boolean> loadingMore = new MutableLiveData<>(false);

    public LiveData<Boolean> getLoadingMore() {
        return loadingMore;
    }



    public void loadOrders() {
        loadedOrders.clear();
        hasNextPage = false;
        orders.setValue(Resource.<List<Order>>loading());
        fetchOrdersPage(0);
    }

    public void loadMoreOrders() {
        if (isLoading || !hasNextPage) {
            return;
        }
        loadingMore.setValue(true);
        fetchOrdersPage(currentPage + 1);
    }

    private void fetchOrdersPage(final int pageToLoad) {
        isLoading = true;
        adminRepository.getAllOrders(pageToLoad, Constants.PAGE_SIZE, new RepositoryCallback<List<Order>>() {
            @Override
            public void onSuccess(List<Order> result) {
                currentPage = pageToLoad;
                isLoading = false;
                loadingMore.setValue(false);
                if (result != null) {
                    loadedOrders.addAll(result);
                    hasNextPage = result.size() >= Constants.PAGE_SIZE;
                } else {
                    hasNextPage = false;
                }
                orders.setValue(Resource.success(new ArrayList<>(loadedOrders)));
            }

            @Override
            public void onError(String message) {
                isLoading = false;
                loadingMore.setValue(false);
                if (loadedOrders.isEmpty()) {
                    orders.setValue(Resource.<List<Order>>error(message));
                }
            }
        });
    }

    public void loadOrder(String orderId) {
        order.setValue(Resource.<Order>loading());
        orderRepository.getOrder(orderId, new RepositoryCallback<Order>() {
            @Override
            public void onSuccess(Order result) {
                order.setValue(Resource.success(result));
            }

            @Override
            public void onError(String message) {
                order.setValue(Resource.<Order>error(message));
            }
        });
    }




    public void changeStatus(String orderId, String newStatus) {
        startAction();
        adminRepository.updateStatus(orderId, newStatus, actionCallback("Đã đổi trạng thái đơn hàng"));
    }

    public void changePaymentStatus(String orderId, String newStatus) {
        startAction();
        adminRepository.updatePaymentStatus(orderId, newStatus, actionCallback("Đã đổi trạng thái thanh toán"));
    }

    public void deleteOrder(String orderId) {
        startAction();
        adminRepository.deleteOrder(orderId, actionCallback("Đã xóa đơn hàng"));
    }

    private void startAction() {
        actionResult.setValue(Resource.<String>loading());
    }


    private RepositoryCallback<Void> actionCallback(final String successMessage) {
        return new RepositoryCallback<Void>() {
            @Override
            public void onSuccess(Void result) {
                actionResult.setValue(Resource.success(successMessage));
            }

            @Override
            public void onError(String message) {
                actionResult.setValue(Resource.<String>error(message));
            }
        };
    }
}
