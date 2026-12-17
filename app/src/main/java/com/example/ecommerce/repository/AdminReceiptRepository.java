package com.example.ecommerce.repository;

import com.example.ecommerce.model.Receipt;
import com.example.ecommerce.service.ApiService;
import com.example.ecommerce.service.RetrofitClient;
import com.example.ecommerce.util.Constants;

import java.util.List;

// B6 Quản lý kho (Admin): danh sách, chi tiết, tạo, sửa, duyệt hoặc hủy, xóa phiếu nhập.
// Dùng dữ liệu giả thì gọi MockStore, không thì gọi API thật.
public class AdminReceiptRepository extends BaseRepository {

    private final ApiService api = Constants.USE_MOCK_DATA ? null : RetrofitClient.getApiService();

    // GET /api/inventory-receipts
    public void getReceipts(RepositoryCallback<List<Receipt>> callback) {
        if (Constants.USE_MOCK_DATA) {
            MockDataSource.success(callback, MockStore.getReceipts());
            return;
        }
        enqueue(api.getReceipts(), callback);
    }

    // GET /api/inventory-receipts/{id}
    public void getReceipt(String receiptId, RepositoryCallback<Receipt> callback) {
        if (Constants.USE_MOCK_DATA) {
            Receipt receipt = MockStore.getReceipt(receiptId);
            if (receipt == null) {
                MockDataSource.error(callback, "Không tìm thấy dữ liệu.");
            } else {
                MockDataSource.success(callback, receipt);
            }
            return;
        }
        enqueue(api.getReceipt(receiptId), callback);
    }

    // POST /api/inventory-receipts
    public void createReceipt(Receipt.Request request, RepositoryCallback<Receipt> callback) {
        if (Constants.USE_MOCK_DATA) {
            replyMock(MockStore.saveReceipt(null, request), callback);
            return;
        }
        enqueue(api.createReceipt(request), callback);
    }

    // PUT /api/inventory-receipts/{id}: sửa phiếu đang chờ duyệt, hoặc duyệt/hủy phiếu qua trường status
    public void updateReceipt(String receiptId, Receipt.Request request, RepositoryCallback<Receipt> callback) {
        if (Constants.USE_MOCK_DATA) {
            replyMock(MockStore.saveReceipt(receiptId, request), callback);
            return;
        }
        enqueue(api.updateReceipt(receiptId, request), callback);
    }

    // DELETE /api/inventory-receipts/{id}: chỉ xóa được phiếu đang chờ hoặc đã hủy
    public void deleteReceipt(String receiptId, RepositoryCallback<Void> callback) {
        if (Constants.USE_MOCK_DATA) {
            String error = MockStore.deleteReceipt(receiptId);
            if (error == null) {
                MockDataSource.success(callback, (Void) null);
            } else {
                MockDataSource.error(callback, error);
            }
            return;
        }
        enqueue(api.deleteReceipt(receiptId), callback);
    }

    // MockStore.saveReceipt trả về ReceiptResult: có receipt nếu thành công, có error nếu thất bại
    private void replyMock(MockStore.ReceiptResult result, RepositoryCallback<Receipt> callback) {
        if (result.error != null) {
            MockDataSource.error(callback, result.error);
        } else {
            MockDataSource.success(callback, result.receipt);
        }
    }
}