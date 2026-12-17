package com.example.ecommerce.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

/** Báo cho danh sách sản phẩm biết điểm đánh giá có thể đã đổi. */
public class ReviewChangesViewModel extends ViewModel {

    private final MutableLiveData<Integer> revision = new MutableLiveData<>(0);

    public LiveData<Integer> getRevision() {
        return revision;
    }

    public void markChanged() {
        Integer value = revision.getValue();
        revision.setValue(value == null ? 1 : value + 1);
    }
}
