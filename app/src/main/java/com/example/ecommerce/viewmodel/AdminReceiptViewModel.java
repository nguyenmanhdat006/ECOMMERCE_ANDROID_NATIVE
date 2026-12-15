package com.example.ecommerce.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.ecommerce.model.Receipt;
import com.example.ecommerce.repository.AdminReceiptRepository;
import com.example.ecommerce.repository.RepositoryCallback;
import com.example.ecommerce.util.Resource;

import java.util.ArrayList;
import java.util.List;

// Dữ liệu cho các màn quản lý phiếu nhập kho (Admin): danh sách, chi tiết, form tạo/sửa.
// Luồng thao tác: màn hình gọi save.../delete... → actionResult: LOADING → SUCCESS hoặc ERROR.
public class AdminReceiptViewModel extends ViewModel {

    private final AdminReceiptRepository repository = new AdminReceiptRepository();

    private final MutableLiveData<Resource<List<Receipt>>> receipts = new MutableLiveData<>();
    private final MutableLiveData<Resource<Receipt>> receipt = new MutableLiveData<>();

    // Kết quả thao tác Lưu, Duyệt, Hủy, Xóa...: SUCCESS kèm câu thông báo, ERROR kèm câu lỗi
    private final MutableLiveData<Resource<String>> actionResult = new MutableLiveData<>();

    // Các dòng đang nhập ở form tạo/sửa phiếu. Để trong ViewModel nên xoay màn hình không mất.
    private final List<Receipt.Item> formLines = new ArrayList<>();
    private boolean isFormFilled = false; // đã điền sẵn dữ liệu phiếu cũ vào form chưa (khi sửa)

    public LiveData<Resource<List<Receipt>>> getReceipts() {
        return receipts;
    }

    public LiveData<Resource<Receipt>> getReceipt() {
        return receipt;
    }

    public LiveData<Resource<String>> getActionResult() {
        return actionResult;
    }

    public List<Receipt.Item> getFormLines() {
        return formLines;
    }

    public boolean isFormFilled() {
        return isFormFilled;
    }

    public void setFormFilled(boolean filled) {
        isFormFilled = filled;
    }

    // Màn hình xử lý xong kết quả thì xóa đi, để xoay màn hình không báo lại lần nữa
    public void clearActionResult() {
        actionResult.setValue(null);
    }

    // ==================== Tải dữ liệu ====================

    public void loadReceipts() {
        receipts.setValue(Resource.<List<Receipt>>loading());
        repository.getReceipts(new RepositoryCallback<List<Receipt>>() {
            @Override
            public void onSuccess(List<Receipt> result) {
                receipts.setValue(Resource.success(result));
            }

            @Override
            public void onError(String message) {
                receipts.setValue(Resource.<List<Receipt>>error(message));
            }
        });
    }

    public void loadReceipt(String receiptId) {
        receipt.setValue(Resource.<Receipt>loading());
        repository.getReceipt(receiptId, new RepositoryCallback<Receipt>() {
            @Override
            public void onSuccess(Receipt result) {
                receipt.setValue(Resource.success(result));
            }

            @Override
            public void onError(String message) {
                receipt.setValue(Resource.<Receipt>error(message));
            }
        });
    }

    // ==================== Thao tác ====================

    // receiptId = null: tạo phiếu mới. Có receiptId: sửa phiếu đang chờ duyệt.
    public void saveReceipt(String receiptId, Receipt.Request request) {
        startAction();
        if (receiptId == null) {
            repository.createReceipt(request, receiptCallback("Đã tạo phiếu nhập"));
        } else {
            repository.updateReceipt(receiptId, request, receiptCallback("Đã lưu phiếu nhập"));
        }
    }

    // Duyệt (APPROVED) hoặc hủy (CANCELLED) một phiếu đang chờ duyệt.
    // Backend nhận cả phiếu cùng trạng thái mới nên ta gửi lại đủ thông tin phiếu hiện tại.
    public void changeStatus(Receipt current, String newStatus) {
        startAction();
        Receipt.Request request = Receipt.buildRequest(current.receiptNumber, current.supplierName,
                current.notes, newStatus, current.items);
        String message = Receipt.APPROVED.equals(newStatus)
                ? "Đã duyệt phiếu, tồn kho đã được cộng" : "Đã hủy phiếu nhập";
        repository.updateReceipt(current.id, request, receiptCallback(message));
    }

    public void deleteReceipt(String receiptId) {
        startAction();
        repository.deleteReceipt(receiptId, new RepositoryCallback<Void>() {
            @Override
            public void onSuccess(Void result) {
                actionResult.setValue(Resource.success("Đã xóa phiếu nhập"));
            }

            @Override
            public void onError(String message) {
                actionResult.setValue(Resource.<String>error(message));
            }
        });
    }

    private void startAction() {
        actionResult.setValue(Resource.<String>loading());
    }

    private RepositoryCallback<Receipt> receiptCallback(final String successMessage) {
        return new RepositoryCallback<Receipt>() {
            @Override
            public void onSuccess(Receipt result) {
                actionResult.setValue(Resource.success(successMessage));
            }

            @Override
            public void onError(String message) {
                actionResult.setValue(Resource.<String>error(message));
            }
        };
    }
}