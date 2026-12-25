package com.example.ecommerce.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.ecommerce.model.DashboardKpi;
import com.example.ecommerce.repository.AdminDashboardRepository;
import com.example.ecommerce.repository.RepositoryCallback;
import com.example.ecommerce.util.Resource;

// Dữ liệu cho màn Dashboard (Admin).
// Luồng: màn hình gọi loadKpi() → hộp kpi: LOADING → SUCCESS (kèm số liệu) hoặc ERROR (kèm câu lỗi).
public class AdminDashboardViewModel extends ViewModel {

    private final AdminDashboardRepository repository = new AdminDashboardRepository();

    private final MutableLiveData<Resource<DashboardKpi>> kpi = new MutableLiveData<>();

    public LiveData<Resource<DashboardKpi>> getKpi() {
        return kpi;
    }

    public void loadKpi() {
        kpi.setValue(Resource.loading());
        repository.getKpi(new RepositoryCallback<DashboardKpi>() {
            @Override
            public void onSuccess(DashboardKpi data) {
                kpi.setValue(Resource.success(data));
            }

            @Override
            public void onError(String message) {
                kpi.setValue(Resource.error(message));
            }
        });
    }
}
