package com.example.ecommerce.repository;

import com.example.ecommerce.model.DashboardKpi;
import com.example.ecommerce.service.ApiService;
import com.example.ecommerce.service.RetrofitClient;
import com.example.ecommerce.util.Constants;

// B2 Dashboard (Admin): lấy số liệu tổng quan.
// Dùng dữ liệu giả thì tự tính từ MockStore, không thì gọi API thật.
public class AdminDashboardRepository extends BaseRepository {

    private final ApiService api = Constants.USE_MOCK_DATA ? null : RetrofitClient.getApiService();

    // GET /api/dashboard/kpi
    public void getKpi(RepositoryCallback<DashboardKpi> callback) {
        if (Constants.USE_MOCK_DATA) {
            MockDataSource.success(callback, MockStore.getDashboardKpi());
            return;
        }
        enqueue(api.getDashboardKpi(), callback);
    }
}
