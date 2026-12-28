package com.example.ecommerce.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import androidx.annotation.Nullable;

import com.example.ecommerce.model.AdminModels;
import com.example.ecommerce.model.Category;
import com.example.ecommerce.model.Product;
import com.example.ecommerce.repository.AdminProductRepository;
import com.example.ecommerce.repository.ProductRepository;
import com.example.ecommerce.repository.RepositoryCallback;
import com.example.ecommerce.util.Resource;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import okhttp3.MultipartBody;

// Dữ liệu cho các màn quản lý sản phẩm (Admin): tải sản phẩm, danh mục,
// và các thao tác Thêm, Sửa, Xóa sản phẩm, ảnh, biến thể.
// Luồng thao tác: màn hình gọi save.../delete... → actionResult: LOADING → SUCCESS hoặc ERROR.
public class AdminProductViewModel extends ViewModel {

    private final ProductRepository repository = new ProductRepository();
    private final AdminProductRepository adminRepository = new AdminProductRepository();

    // Kết quả thao tác Lưu, Xóa...: SUCCESS kèm câu thông báo, ERROR kèm câu lỗi
    private final MutableLiveData<Resource<String>> actionResult = new MutableLiveData<>();

    private final MutableLiveData<Resource<Product>> product = new MutableLiveData<>();
    private final MutableLiveData<List<Category>> categories = new MutableLiveData<>(new ArrayList<>());
    private boolean isProductLoaded = false;

    public LiveData<Resource<Product>> getProduct() {
        return product;
    }

    public LiveData<List<Category>> getCategories() {
        return categories;
    }

    public LiveData<Resource<String>> getActionResult() {
        return actionResult;
    }

    // Màn hình xử lý xong kết quả thì xóa đi, để xoay màn hình không báo lại lần nữa
    public void clearActionResult() {
        actionResult.setValue(null);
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
                onHttpError(0, message);
            }

            @Override
            public void onHttpError(int statusCode, String message) {
                isProductLoaded = false; // cho phép bấm Thử lại
                product.setValue(Resource.error(message, statusCode));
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

    // ==================== Sản phẩm ====================

    // productId = null: thêm mới (tự tạo slug từ tên). Có productId: sửa.
    public void saveProduct(@Nullable String productId, AdminModels.ProductRequest request) {
        startAction();
        if (productId == null) {
            request.slug = makeSlug(request.name);
            adminRepository.createProduct(request, productCallback("Đã thêm sản phẩm"));
        } else {
            adminRepository.updateProduct(productId, request, productCallback("Đã lưu sản phẩm"));
        }
    }

    public void deleteProduct(String productId) {
        startAction();
        adminRepository.deleteProduct(productId, actionCallback("Đã xóa sản phẩm", null));
    }

    // ==================== Ảnh ====================

    public void uploadImages(String productId, List<MultipartBody.Part> files) {
        // Sản phẩm chưa có ảnh nào thì ảnh đầu tiên tải lên sẽ là ảnh chính
        boolean noImageYet = true;
        Resource<Product> current = product.getValue();
        if (current != null && current.data != null) {
            noImageYet = current.data.getProductResources().isEmpty();
        }
        startAction();
        adminRepository.uploadImages(productId, files, noImageYet, actionCallback("Đã tải ảnh lên", productId));
    }

    public void setPrimaryImage(String productId, String imageId) {
        startAction();
        adminRepository.setPrimaryImage(productId, imageId, actionCallback("Đã đặt ảnh chính", productId));
    }

    public void deleteImage(String productId, String imageId) {
        startAction();
        adminRepository.deleteImage(productId, imageId, actionCallback("Đã xóa ảnh", productId));
    }

    // ==================== Biến thể ====================

    // variantId = null: thêm mới. Có variantId: sửa.
    public void saveVariant(String productId, @Nullable String variantId, String color, String size, int stock) {
        AdminModels.VariantRequest request = new AdminModels.VariantRequest();
        request.productId = productId;
        request.color = color;
        request.size = size;
        request.stockQuantity = stock;

        startAction();
        if (variantId == null) {
            adminRepository.createVariant(request, actionCallback("Đã thêm biến thể", null));
        } else {
            adminRepository.updateVariant(variantId, request, actionCallback("Đã lưu biến thể", null));
        }
    }

    public void deleteVariant(String variantId) {
        startAction();
        adminRepository.deleteVariant(variantId, actionCallback("Đã xóa biến thể", null));
    }

    // ==================== Dùng chung ====================

    private void startAction() {
        Resource<String> loadingState = Resource.loading();
        actionResult.setValue(loadingState);
    }

    // Báo kết quả thao tác; có productIdToReload thì tải lại sản phẩm để thấy thay đổi
    private RepositoryCallback<Void> actionCallback(String successMessage, @Nullable String productIdToReload) {
        return new RepositoryCallback<Void>() {
            @Override
            public void onSuccess(Void result) {
                actionResult.setValue(Resource.success(successMessage));
                if (productIdToReload != null) {
                    reloadProduct(productIdToReload);
                }
            }

            @Override
            public void onError(String message) {
                Resource<String> errorState = Resource.error(message);
                actionResult.setValue(errorState);
            }
        };
    }

    private RepositoryCallback<Product> productCallback(String successMessage) {
        return new RepositoryCallback<Product>() {
            @Override
            public void onSuccess(Product result) {
                product.setValue(Resource.success(result));
                actionResult.setValue(Resource.success(successMessage));
            }

            @Override
            public void onError(String message) {
                Resource<String> errorState = Resource.error(message);
                actionResult.setValue(errorState);
            }
        };
    }

    // "Áo thun Basic" → "ao-thun-basic" (backend cần slug khi thêm sản phẩm)
    static String makeSlug(String name) {
        String s = Normalizer.normalize(name, Normalizer.Form.NFD).replaceAll("\\p{M}+", "");
        s = s.replace('đ', 'd').replace('Đ', 'D').toLowerCase(Locale.ROOT);
        s = s.replaceAll("[^a-z0-9]+", "-");
        return s.replaceAll("^-+|-+$", "");
    }
}
