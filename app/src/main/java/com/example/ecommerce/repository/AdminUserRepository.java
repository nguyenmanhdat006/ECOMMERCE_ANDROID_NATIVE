package com.example.ecommerce.repository;

import androidx.annotation.Nullable;

import com.example.ecommerce.model.AdminModels;
import com.example.ecommerce.model.User;
import com.example.ecommerce.service.ApiService;
import com.example.ecommerce.service.RetrofitClient;

import java.util.List;

/** Các API quản lý người dùng dành cho admin. */
public class AdminUserRepository extends BaseRepository {

    private final ApiService api = RetrofitClient.getApiService();

    public void getUsers(RepositoryCallback<List<User>> callback) {
        enqueue(api.getAdminUsers(), callback);
    }

    public void getUser(String userId, RepositoryCallback<User> callback) {
        enqueue(api.getAdminUser(userId), callback);
    }

    public void saveUser(@Nullable String userId, AdminModels.UserRequest request,
                         RepositoryCallback<User> callback) {
        if (userId == null) {
            enqueue(api.createAdminUser(request), callback);
        } else {
            enqueue(api.updateAdminUser(userId, request), callback);
        }
    }

    public void disableUser(String userId, RepositoryCallback<Void> callback) {
        // Backend giữ bản ghi và đặt enabled=false.
        enqueue(api.disableAdminUser(userId), callback);
    }
}
