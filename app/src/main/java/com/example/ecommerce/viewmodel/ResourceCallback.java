package com.example.ecommerce.viewmodel;

import androidx.lifecycle.MutableLiveData;

import com.example.ecommerce.repository.RepositoryCallback;
import com.example.ecommerce.util.Resource;

/** Giữ mã HTTP khi chuyển kết quả từ Repository sang LiveData của màn hình. */
class ResourceCallback<T> implements RepositoryCallback<T> {
    private final MutableLiveData<Resource<T>> result;

    ResourceCallback(MutableLiveData<Resource<T>> result) {
        this.result = result;
    }

    @Override
    public void onSuccess(T data) {
        result.setValue(Resource.success(data));
    }

    @Override
    public void onError(String message) {
        onHttpError(0, message);
    }

    @Override
    public void onHttpError(int statusCode, String message) {
        result.setValue(Resource.error(message, statusCode));
    }
}
