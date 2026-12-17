package com.example.ecommerce.repository;

import com.example.ecommerce.model.AdminModels;
import com.example.ecommerce.model.Category;
import com.example.ecommerce.service.ApiService;
import com.example.ecommerce.service.RetrofitClient;

import java.util.List;

/** Gọi API danh mục và loại danh mục trong khu vực quản trị. */
public class AdminCategoryRepository extends BaseRepository {

    private final ApiService api = RetrofitClient.getApiService();

    public void getCategories(RepositoryCallback<List<Category>> callback) {
        enqueue(api.getCategories(), callback);
    }

    public void getCategory(String id, RepositoryCallback<Category> callback) {
        enqueue(api.getCategory(id), callback);
    }

    public void getCategoryType(String id, RepositoryCallback<Category.CategoryType> callback) {
        enqueue(api.getCategoryType(id), callback);
    }

    public void saveCategory(String id, AdminModels.CategoryRequest request,
                             RepositoryCallback<Category> callback) {
        if (id == null) {
            enqueue(api.createCategory(request), callback);
            return;
        }

        // PUT danh mục nhận cả danh sách loại con. Đọc lại trước khi gửi để giữ các loại hiện có.
        getCategory(id, new RepositoryCallback<Category>() {
            @Override
            public void onSuccess(Category category) {
                if (category == null) {
                    callback.onError("Không tìm thấy danh mục cần sửa.");
                    return;
                }
                request.categoryTypes = category.getCategoryTypes();
                enqueue(api.updateCategory(id, request), callback);
            }

            @Override
            public void onError(String message) {
                callback.onError(message);
            }
        });
    }

    public void saveCategoryType(String id, AdminModels.CategoryTypeRequest request,
                                 RepositoryCallback<Category.CategoryType> callback) {
        if (id == null) {
            enqueue(api.createCategoryType(request), callback);
        } else {
            enqueue(api.updateCategoryType(id, request), callback);
        }
    }

    public void deleteCategory(String id, RepositoryCallback<Void> callback) {
        enqueue(api.deleteCategory(id), callback);
    }

    public void deleteCategoryType(String id, RepositoryCallback<Void> callback) {
        enqueue(api.deleteCategoryType(id), callback);
    }
}
