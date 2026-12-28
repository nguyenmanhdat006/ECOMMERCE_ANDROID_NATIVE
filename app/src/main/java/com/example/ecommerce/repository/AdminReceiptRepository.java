package com.example.ecommerce.repository;

import com.example.ecommerce.model.Receipt;
import com.example.ecommerce.service.ApiService;
import com.example.ecommerce.service.RetrofitClient;
import com.example.ecommerce.util.Constants;

import java.util.List;



public class AdminReceiptRepository extends BaseRepository {

    private final ApiService api = Constants.USE_MOCK_DATA ? null : RetrofitClient.getApiService();


    public void getReceipts(int page, int size, RepositoryCallback<List<Receipt>> callback) {
        if (Constants.USE_MOCK_DATA) {
            MockDataSource.getAdminReceipts(page, size, callback);
            return;
        }
        enqueue(api.getReceipts(page, size), callback);
    }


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


    public void createReceipt(Receipt.Request request, RepositoryCallback<Receipt> callback) {
        if (Constants.USE_MOCK_DATA) {
            replyMock(MockStore.saveReceipt(null, request), callback);
            return;
        }
        enqueue(api.createReceipt(request), callback);
    }


    public void updateReceipt(String receiptId, Receipt.Request request, RepositoryCallback<Receipt> callback) {
        if (Constants.USE_MOCK_DATA) {
            replyMock(MockStore.saveReceipt(receiptId, request), callback);
            return;
        }
        enqueue(api.updateReceipt(receiptId, request), callback);
    }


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


    private void replyMock(MockStore.ReceiptResult result, RepositoryCallback<Receipt> callback) {
        if (result.error != null) {
            MockDataSource.error(callback, result.error);
        } else {
            MockDataSource.success(callback, result.receipt);
        }
    }
}
