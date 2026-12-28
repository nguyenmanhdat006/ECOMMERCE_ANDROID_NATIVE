package com.example.ecommerce.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.ecommerce.model.Receipt;
import com.example.ecommerce.repository.AdminReceiptRepository;
import com.example.ecommerce.repository.RepositoryCallback;
import com.example.ecommerce.util.Resource;
import com.example.ecommerce.util.Constants;

import java.util.ArrayList;
import java.util.List;



public class AdminReceiptViewModel extends ViewModel {

    private final AdminReceiptRepository repository = new AdminReceiptRepository();

    private final MutableLiveData<Resource<List<Receipt>>> receipts = new MutableLiveData<>();
    private final MutableLiveData<Resource<Receipt>> receipt = new MutableLiveData<>();


    private final MutableLiveData<Resource<String>> actionResult = new MutableLiveData<>();
    private final MutableLiveData<Boolean> loadingMore = new MutableLiveData<>(false);


    private final List<Receipt.Item> formLines = new ArrayList<>();
    private boolean isFormFilled = false;
    private final List<Receipt> loadedReceipts = new ArrayList<>();
    private int currentPage = 0;
    private boolean hasNextPage = false;
    private boolean isLoading = false;

    public LiveData<Resource<List<Receipt>>> getReceipts() {
        return receipts;
    }

    public LiveData<Resource<Receipt>> getReceipt() {
        return receipt;
    }

    public LiveData<Resource<String>> getActionResult() {
        return actionResult;
    }

    public LiveData<Boolean> getLoadingMore() {
        return loadingMore;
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


    public void clearActionResult() {
        actionResult.setValue(null);
    }



    public void loadReceipts() {
        loadedReceipts.clear();
        currentPage = 0;
        hasNextPage = false;
        receipts.setValue(Resource.<List<Receipt>>loading());
        fetchReceiptsPage(0);
    }

    public void loadMoreReceipts() {
        if (isLoading || !hasNextPage) {
            return;
        }
        loadingMore.setValue(true);
        fetchReceiptsPage(currentPage + 1);
    }

    private void fetchReceiptsPage(final int pageToLoad) {
        isLoading = true;
        repository.getReceipts(pageToLoad, Constants.PAGE_SIZE, new RepositoryCallback<List<Receipt>>() {
            @Override
            public void onSuccess(List<Receipt> result) {
                currentPage = pageToLoad;
                isLoading = false;
                loadingMore.setValue(false);
                if (result != null) {
                    loadedReceipts.addAll(result);
                    hasNextPage = result.size() >= Constants.PAGE_SIZE;
                } else {
                    hasNextPage = false;
                }
                receipts.setValue(Resource.success(new ArrayList<>(loadedReceipts)));
            }

            @Override
            public void onError(String message) {
                isLoading = false;
                loadingMore.setValue(false);
                if (loadedReceipts.isEmpty()) {
                    receipts.setValue(Resource.<List<Receipt>>error(message));
                }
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




    public void saveReceipt(String receiptId, Receipt.Request request) {
        startAction();
        if (receiptId == null) {
            repository.createReceipt(request, receiptCallback("Đã tạo phiếu nhập"));
        } else {
            repository.updateReceipt(receiptId, request, receiptCallback("Đã lưu phiếu nhập"));
        }
    }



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
