package com.example.ecommerce.repository;

import com.example.ecommerce.model.ShipperOrder;
import com.example.ecommerce.service.ApiService;
import com.example.ecommerce.service.RetrofitClient;
import com.example.ecommerce.util.Constants;

import java.util.List;

// Shipper: xem kho đơn chờ lấy, nhận đơn, xem đơn của mình, báo kết quả giao.
// Dùng dữ liệu giả thì gọi MockShipperStore, không thì gọi API thật.
public class ShipperRepository extends BaseRepository {

    public static final String GROUP_DELIVERING = "delivering";
    public static final String GROUP_DONE = "done";

    private final ApiService api = Constants.USE_MOCK_DATA ? null : RetrofitClient.getApiService();

    // GET /api/shipper/orders/available
    public void getAvailable(int page, int size, RepositoryCallback<List<ShipperOrder>> callback) {
        if (Constants.USE_MOCK_DATA) {
            MockDataSource.success(callback, MockShipperStore.available());
            return;
        }
        enqueue(api.getShipperAvailable(page, size), callback);
    }

    // GET /api/shipper/orders/mine?group=delivering|done
    public void getMine(String group, RepositoryCallback<List<ShipperOrder>> callback) {
        if (Constants.USE_MOCK_DATA) {
            MockDataSource.success(callback, MockShipperStore.mine(group));
            return;
        }
        enqueue(api.getShipperMine(group), callback);
    }

    // POST /api/shipper/orders/{id}/claim  (409 = shipper khác nhận trước)
    public void claim(String orderId, RepositoryCallback<ShipperOrder> callback) {
        if (Constants.USE_MOCK_DATA) {
            ShipperOrder claimed = MockShipperStore.claim(orderId);
            if (claimed == null) {
                MockDataSource.httpError(callback, 409, "Đơn đã có shipper khác nhận");
            } else {
                MockDataSource.success(callback, claimed);
            }
            return;
        }
        enqueue(api.claimOrder(orderId), callback);
    }

    // POST /api/shipper/orders/{id}/deliver
    public void deliver(String orderId, boolean success, String note, RepositoryCallback<ShipperOrder> callback) {
        ShipperOrder.DeliveryResult body = new ShipperOrder.DeliveryResult(success, note);
        if (Constants.USE_MOCK_DATA) {
            ShipperOrder updated = MockShipperStore.deliver(orderId, body);
            if (updated == null) {
                MockDataSource.httpError(callback, 409, "Đơn không ở trạng thái đang giao");
            } else {
                MockDataSource.success(callback, updated);
            }
            return;
        }
        enqueue(api.deliverOrder(orderId, body), callback);
    }
}
