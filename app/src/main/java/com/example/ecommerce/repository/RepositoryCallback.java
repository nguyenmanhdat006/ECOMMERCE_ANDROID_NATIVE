package com.example.ecommerce.repository;


public interface RepositoryCallback<T> {
    void onSuccess(T data);

    void onError(String message);

    default void onHttpError(int statusCode, String message) {
        onError(message);
    }
}
