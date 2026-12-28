package com.example.ecommerce.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.ecommerce.model.AuthModels;
import com.example.ecommerce.model.User;
import com.example.ecommerce.repository.AuthRepository;
import com.example.ecommerce.repository.RepositoryCallback;
import com.example.ecommerce.util.Resource;
import com.example.ecommerce.util.SessionManager;

public class ProfileViewModel extends ViewModel {
    private final AuthRepository repository = new AuthRepository();
    private final MutableLiveData<Resource<Void>> saveResult = new MutableLiveData<>();

    public LiveData<Resource<Void>> getSaveResult() {
        return saveResult;
    }

    public void save(AuthModels.ProfileRequest request) {
        String token = SessionManager.getToken();
        if (token == null) {
            saveResult.setValue(Resource.error("Vui lòng đăng nhập lại.", 401));
            return;
        }
        if (saveResult.getValue() != null && saveResult.getValue().status == Resource.Status.LOADING) {
            return;
        }
        saveResult.setValue(Resource.loading());
        repository.updateProfile(request, new RepositoryCallback<User>() {
            @Override
            public void onSuccess(User saved) {
                // Không ghi đè phiên khác nếu đã đăng xuất trong lúc đợi phản hồi.
                User current = SessionManager.getUser();
                if (!token.equals(SessionManager.getToken()) || current == null
                        || saved == null || saved.id == null || !saved.id.equals(current.id)) {
                    onError("Không thể cập nhật hồ sơ. Vui lòng mở lại thông tin tài khoản.");
                    return;
                }
                current.firstName = saved.firstName;
                current.lastName = saved.lastName;
                current.phoneNumber = saved.phoneNumber;
                SessionManager.saveLogin(token, current);
                saveResult.setValue(Resource.success(null));
            }

            @Override
            public void onError(String message) {
                saveResult.setValue(Resource.error(message));
            }

            @Override
            public void onHttpError(int code, String message) {
                saveResult.setValue(Resource.error(message, code));
            }
        });
    }
}
