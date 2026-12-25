package com.example.ecommerce;

import android.app.Application;

import com.example.ecommerce.util.SessionManager;

public class EcommerceApp extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        SessionManager.init(this);
    }
}
