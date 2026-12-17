package com.example.ecommerce.viewmodel;

import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.ecommerce.model.AdminModels;
import com.example.ecommerce.model.User;
import com.example.ecommerce.repository.AdminUserRepository;
import com.example.ecommerce.repository.RepositoryCallback;
import com.example.ecommerce.util.Resource;

import java.util.List;

/** Gọi repository và giữ trạng thái để các màn người dùng cập nhật giao diện. */
public class AdminUserViewModel extends ViewModel {

    private final AdminUserRepository repository = new AdminUserRepository();
    private final MutableLiveData<Resource<List<User>>> users = new MutableLiveData<>();
    private final MutableLiveData<Resource<User>> user = new MutableLiveData<>();
    private final MutableLiveData<Resource<Void>> action = new MutableLiveData<>();

    public LiveData<Resource<List<User>>> getUsers() {
        return users;
    }

    public LiveData<Resource<User>> getUser() {
        return user;
    }

    public LiveData<Resource<Void>> getAction() {
        return action;
    }

    public void loadUsers() {
        repository.getUsers(loadCallback(users));
    }

    public void loadUser(String userId) {
        repository.getUser(userId, loadCallback(user));
    }

    public void saveUser(@Nullable String userId, AdminModels.UserRequest request) {
        repository.saveUser(userId, request, actionCallback());
    }

    public void disableUser(String userId) {
        repository.disableUser(userId, actionCallback());
    }

    public void clearAction() {
        action.setValue(null);
    }

    private <T> RepositoryCallback<T> loadCallback(MutableLiveData<Resource<T>> result) {
        result.setValue(Resource.loading());
        return new RepositoryCallback<T>() {
            @Override
            public void onSuccess(T data) {
                result.setValue(Resource.success(data));
            }

            @Override
            public void onError(String message) {
                result.setValue(Resource.error(message));
            }

            @Override
            public void onHttpError(int statusCode, String message) {
                result.setValue(Resource.error(message, statusCode));
            }
        };
    }

    private <T> RepositoryCallback<T> actionCallback() {
        action.setValue(Resource.loading());
        return new RepositoryCallback<T>() {
            @Override
            public void onSuccess(T data) {
                action.setValue(Resource.success(null));
            }

            @Override
            public void onError(String message) {
                action.setValue(Resource.error(message));
            }

            @Override
            public void onHttpError(int statusCode, String message) {
                action.setValue(Resource.error(message, statusCode));
            }
        };
    }
}
