package com.example.ecommerce.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.ecommerce.model.Category;
import com.example.ecommerce.model.Product;
import com.example.ecommerce.repository.ProductRepository;
import com.example.ecommerce.repository.RepositoryCallback;
import com.example.ecommerce.util.Resource;

import java.util.ArrayList;
import java.util.List;

// Dữ liệu cho các màn quản lý sản phẩm (Admin): tải một sản phẩm và danh sách danh mục.
// Lưu, xóa chưa nối API: sẽ thêm hàm ở đây khi nối.
public class AdminProductViewModel extends ViewModel {

    private final ProductRepository repository = new ProductRepository();

    private final MutableLiveData<Resource<Product>> product = new MutableLiveData<>();
    private final MutableLiveData<List<Category>> categories = new MutableLiveData<>(new ArrayList<>());
    private boolean isProductLoaded = false;

    public LiveData<Resource<Product>> getProduct() {
        return product;
    }

    public LiveData<List<Category>> getCategories() {
        return categories;
    }

    // Chỉ tải một lần: quay lại màn này không tải lại
    public void loadProduct(String productId) {
        if (isProductLoaded) {
            return;
        }
        isProductLoaded = true;

        Resource<Product> loadingState = Resource.loading();
        product.setValue(loadingState);

        repository.getProduct(productId, new RepositoryCallback<Product>() {
            @Override
            public void onSuccess(Product result) {
                product.setValue(Resource.success(result));
            }

            @Override
            public void onError(String message) {
                isProductLoaded = false; // cho phép bấm Thử lại
                Resource<Product> errorState = Resource.error(message);
                product.setValue(errorState);
            }
        });
    }

    public void reloadProduct(String productId) {
        isProductLoaded = false;
        loadProduct(productId);
    }

    public void loadCategories() {
        List<Category> loaded = categories.getValue();
        if (loaded != null && !loaded.isEmpty()) {
            return;
        }
        repository.getCategories(new RepositoryCallback<List<Category>>() {
            @Override
            public void onSuccess(List<Category> result) {
                categories.setValue(result);
            }

            @Override
            public void onError(String message) {
                // Không tải được thì ô Danh mục để trống
            }
        });
    }
}
