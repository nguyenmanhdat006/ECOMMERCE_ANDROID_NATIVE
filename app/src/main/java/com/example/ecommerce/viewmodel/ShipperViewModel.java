package com.example.ecommerce.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.ecommerce.model.ShipperOrder;
import com.example.ecommerce.repository.RepositoryCallback;
import com.example.ecommerce.repository.ShipperRepository;
import com.example.ecommerce.util.Resource;

import java.util.ArrayList;
import java.util.List;





public class ShipperViewModel extends ViewModel {

    private static final int PAGE_SIZE = 50;

    private final ShipperRepository repository = new ShipperRepository();

    private final MutableLiveData<Resource<List<ShipperOrder>>> available = new MutableLiveData<>();
    private final MutableLiveData<List<ShipperOrder>> delivering = new MutableLiveData<>();
    private final MutableLiveData<List<ShipperOrder>> done = new MutableLiveData<>();
    private final MutableLiveData<Resource<String>> claimResult = new MutableLiveData<>();
    private final MutableLiveData<Resource<String>> deliverResult = new MutableLiveData<>();


    private final List<String> takenIds = new ArrayList<>();

    private String claimingId = null;

    public LiveData<Resource<List<ShipperOrder>>> getAvailable() {
        return available;
    }

    public LiveData<List<ShipperOrder>> getDelivering() {
        return delivering;
    }

    public LiveData<List<ShipperOrder>> getDone() {
        return done;
    }

    public LiveData<Resource<String>> getClaimResult() {
        return claimResult;
    }

    public LiveData<Resource<String>> getDeliverResult() {
        return deliverResult;
    }

    public void clearDeliverResult() {
        deliverResult.setValue(null);
    }

    public boolean isTaken(ShipperOrder order) {
        return takenIds.contains(order.id);
    }

    public boolean isClaiming(ShipperOrder order) {
        return order.id.equals(claimingId);
    }

    public void clearClaimResult() {
        claimResult.setValue(null);
    }



    public void loadAll() {
        takenIds.clear();
        loadAvailable();
        loadDelivering();
        loadDone();
    }

    private void loadAvailable() {
        available.setValue(Resource.loading());
        repository.getAvailable(0, PAGE_SIZE, new RepositoryCallback<List<ShipperOrder>>() {
            @Override
            public void onSuccess(List<ShipperOrder> data) {
                available.setValue(Resource.success(data));
            }

            @Override
            public void onError(String message) {
                available.setValue(Resource.error(message));
            }
        });
    }

    private void loadDelivering() {
        repository.getMine(ShipperRepository.GROUP_DELIVERING, new RepositoryCallback<List<ShipperOrder>>() {
            @Override
            public void onSuccess(List<ShipperOrder> data) {
                delivering.setValue(data);
            }

            @Override
            public void onError(String message) {

            }
        });
    }

    private void loadDone() {
        repository.getMine(ShipperRepository.GROUP_DONE, new RepositoryCallback<List<ShipperOrder>>() {
            @Override
            public void onSuccess(List<ShipperOrder> data) {
                done.setValue(data);
            }

            @Override
            public void onError(String message) {

            }
        });
    }



    public void claim(ShipperOrder order) {
        if (claimingId != null) {
            return;
        }
        claimingId = order.id;
        claimResult.setValue(Resource.loading());

        repository.claim(order.id, new RepositoryCallback<ShipperOrder>() {
            @Override
            public void onSuccess(ShipperOrder data) {
                claimingId = null;
                claimResult.setValue(Resource.success(order.orderNumber));
                loadAll();
            }

            @Override
            public void onError(String message) {
                claimingId = null;
                claimResult.setValue(Resource.error(message));
            }

            @Override
            public void onHttpError(int statusCode, String message) {
                if (statusCode == 409) {

                    takenIds.add(order.id);
                    onError("Đơn " + order.orderNumber + " đã có shipper khác nhận trước.");
                } else {
                    onError(message);
                }
            }
        });
    }




    public void deliver(ShipperOrder order, boolean success, String note) {
        Resource<String> current = deliverResult.getValue();
        if (current != null && current.status == Resource.Status.LOADING) {
            return;
        }
        deliverResult.setValue(Resource.loading());

        repository.deliver(order.id, success, note, new RepositoryCallback<ShipperOrder>() {
            @Override
            public void onSuccess(ShipperOrder data) {
                if (success) {
                    deliverResult.setValue(Resource.success("Đã giao xong đơn " + order.orderNumber));
                } else {
                    deliverResult.setValue(Resource.success("Đã báo khách không nhận đơn " + order.orderNumber));
                }
                loadAll();
            }

            @Override
            public void onError(String message) {
                deliverResult.setValue(Resource.error(message));
            }
        });
    }
}
