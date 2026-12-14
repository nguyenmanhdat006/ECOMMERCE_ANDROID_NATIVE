package com.example.ecommerce.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.ecommerce.model.AdminModels;
import com.example.ecommerce.model.Category;
import com.example.ecommerce.repository.AdminCategoryRepository;
import com.example.ecommerce.repository.RepositoryCallback;
import com.example.ecommerce.util.Resource;

import java.util.List;

/** Giữ kết quả tải dữ liệu, lưu và xóa để Fragment cập nhật giao diện. */
public class AdminCategoryViewModel extends ViewModel {

    private final AdminCategoryRepository repository = new AdminCategoryRepository();
    private final MutableLiveData<Resource<List<Category>>> categories = new MutableLiveData<>();
    private final MutableLiveData<Resource<Category>> category = new MutableLiveData<>();
    private final MutableLiveData<Resource<Category.CategoryType>> categoryType = new MutableLiveData<>();
    private final MutableLiveData<Resource<String>> actionResult = new MutableLiveData<>();

    public LiveData<Resource<List<Category>>> getCategories() {
        return categories;
    }

    public LiveData<Resource<Category>> getCategory() {
        return category;
    }

    public LiveData<Resource<Category.CategoryType>> getCategoryType() {
        return categoryType;
    }

    public LiveData<Resource<String>> getActionResult() {
        return actionResult;
    }

    public void loadCategories() {
        repository.getCategories(loadingCallback(categories));
    }

    public void loadCategory(String id) {
        repository.getCategory(id, loadingCallback(category));
    }

    public void loadCategoryType(String id) {
        repository.getCategoryType(id, loadingCallback(categoryType));
    }

    public void saveCategory(String id, String name, String code, String description) {
        AdminModels.CategoryRequest request = new AdminModels.CategoryRequest();
        request.name = name;
        request.code = code;
        request.description = description;
        repository.saveCategory(id, request, actionCallback("Đã lưu danh mục."));
    }

    public void saveCategoryType(String id, String categoryId, String name, String code,
                                 String description) {
        AdminModels.CategoryTypeRequest request = new AdminModels.CategoryTypeRequest();
        request.categoryId = categoryId;
        request.name = name;
        request.code = code;
        request.description = description;
        repository.saveCategoryType(id, request, actionCallback("Đã lưu loại danh mục."));
    }

    public void deleteCategory(String id) {
        repository.deleteCategory(id, actionCallback("Đã xóa danh mục."));
    }

    public void deleteCategoryType(String id) {
        repository.deleteCategoryType(id, actionCallback("Đã xóa loại danh mục."));
    }

    public void clearActionResult() {
        actionResult.setValue(null);
    }

    private <T> RepositoryCallback<T> loadingCallback(MutableLiveData<Resource<T>> result) {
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
        };
    }

    private <T> RepositoryCallback<T> actionCallback(String successMessage) {
        actionResult.setValue(Resource.loading());
        return new RepositoryCallback<T>() {
            @Override
            public void onSuccess(T data) {
                actionResult.setValue(Resource.success(successMessage));
            }

            @Override
            public void onError(String message) {
                actionResult.setValue(Resource.error(message));
            }
        };
    }
}
