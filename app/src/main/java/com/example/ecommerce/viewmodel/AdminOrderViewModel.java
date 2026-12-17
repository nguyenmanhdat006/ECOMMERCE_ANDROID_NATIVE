package com.example.ecommerce.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.ecommerce.model.Order;
import com.example.ecommerce.repository.AdminOrderRepository;
import com.example.ecommerce.repository.OrderRepository;
import com.example.ecommerce.repository.RepositoryCallback;
import com.example.ecommerce.util.Resource;

import java.util.List;

// Dữ liệu cho các màn quản lý đơn hàng (Admin): danh sách mọi đơn, chi tiết một đơn,
// và các thao tác đổi trạng thái, đổi trạng thái thanh toán, xóa đơn.
// Luồng thao tác: màn hình gọi change.../delete... → actionResult: LOADING → SUCCESS hoặc ERROR.
public class AdminOrderViewModel extends ViewModel {

    private final AdminOrderRepository adminRepository = new AdminOrderRepository();
    private final OrderRepository orderRepository = new OrderRepository();

    private final MutableLiveData<Resource<List<Order>>> orders = new MutableLiveData<>();
    private final MutableLiveData<Resource<Order>> order = new MutableLiveData<>();

    // Kết quả thao tác đổi trạng thái, xóa...: SUCCESS kèm câu thông báo, ERROR kèm câu lỗi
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

    // Màn hình xử lý xong kết quả thì xóa đi, để xoay màn hình không báo lại lần nữa
    public void clearActionResult() {
        actionResult.setValue(null);
    }

    // ==================== Tải dữ liệu ====================

    public void loadOrders() {
        orders.setValue(Resource.<List<Order>>loading());
        adminRepository.getAllOrders(new RepositoryCallback<List<Order>>() {
            @Override
            public void onSuccess(List<Order> result) {
                orders.setValue(Resource.success(result));
            }

            @Override
            public void onError(String message) {
                orders.setValue(Resource.<List<Order>>error(message));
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

    // ==================== Thao tác ====================

    // Đổi trạng thái đơn. Backend chỉ chấp nhận chuyển theo luồng hợp lệ (xem OrderFlow).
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

    // Kết quả chung của mọi thao tác: thành công thì báo câu thông báo, lỗi thì báo câu lỗi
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