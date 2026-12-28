package com.example.ecommerce.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.ecommerce.model.DashboardKpi;
import com.example.ecommerce.repository.AdminDashboardRepository;
import com.example.ecommerce.util.Resource;



public class AdminDashboardViewModel extends ViewModel {

    private final AdminDashboardRepository repository = new AdminDashboardRepository();

    private final MutableLiveData<Resource<DashboardKpi>> kpi = new MutableLiveData<>();

    public LiveData<Resource<DashboardKpi>> getKpi() {
        return kpi;
    }

    public void loadKpi() {
        kpi.setValue(Resource.loading());
        repository.getKpi(new ResourceCallback<>(kpi));
    }
}
