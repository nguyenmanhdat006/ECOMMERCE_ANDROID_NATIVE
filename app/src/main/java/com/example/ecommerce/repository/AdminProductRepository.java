package com.example.ecommerce.repository;

import com.example.ecommerce.model.AdminModels;
import com.example.ecommerce.model.Product;
import com.example.ecommerce.service.ApiService;
import com.example.ecommerce.service.RetrofitClient;
import com.example.ecommerce.util.Constants;

import java.util.List;

import okhttp3.MultipartBody;

// B4 Quản lý sản phẩm (Admin): thêm, sửa, xóa sản phẩm, ảnh và biến thể.
// Dùng dữ liệu giả thì gọi MockDataSource, không thì gọi API thật.
public class AdminProductRepository extends BaseRepository {

    private final ApiService api = Constants.USE_MOCK_DATA ? null : RetrofitClient.getApiService();

    // ---------------------------------------------------------------- Sản phẩm

    public void createProduct(AdminModels.ProductRequest request, RepositoryCallback<Product> callback) {
        if (Constants.USE_MOCK_DATA) {
            MockDataSource.adminCreateProduct(request, callback);
            return;
        }
        enqueue(api.createProduct(request), callback);
    }

    public void updateProduct(String productId, AdminModels.ProductRequest request,
                              RepositoryCallback<Product> callback) {
        if (Constants.USE_MOCK_DATA) {
            MockDataSource.adminUpdateProduct(productId, request, callback);
            return;
        }
        enqueue(api.updateProduct(productId, request), callback);
    }

    public void deleteProduct(String productId, RepositoryCallback<Void> callback) {
        if (Constants.USE_MOCK_DATA) {
            MockDataSource.adminDeleteProduct(productId, callback);
            return;
        }
        enqueue(api.deleteProduct(productId), callback);
    }

    // ---------------------------------------------------------------- Ảnh

    public void uploadImages(String productId, List<MultipartBody.Part> files, boolean markFirstAsPrimary,
                             RepositoryCallback<Void> callback) {
        if (Constants.USE_MOCK_DATA) {
            MockDataSource.adminAddImages(productId, files.size(), markFirstAsPrimary, callback);
            return;
        }
        enqueue(api.uploadProductImages(productId, files, markFirstAsPrimary), callback);
    }

    public void setPrimaryImage(String productId, String imageId, RepositoryCallback<Void> callback) {
        if (Constants.USE_MOCK_DATA) {
            MockDataSource.adminSetPrimaryImage(productId, imageId, callback);
            return;
        }
        enqueue(api.setPrimaryProductImage(productId, imageId), callback);
    }

    public void deleteImage(String productId, String imageId, RepositoryCallback<Void> callback) {
        if (Constants.USE_MOCK_DATA) {
            MockDataSource.adminDeleteImage(productId, imageId, callback);
            return;
        }
        enqueue(api.deleteProductImage(productId, imageId), callback);
    }

    // ---------------------------------------------------------------- Biến thể

    public void createVariant(AdminModels.VariantRequest request, RepositoryCallback<Void> callback) {
        if (Constants.USE_MOCK_DATA) {
            MockDataSource.adminSaveVariant(null, request, callback);
            return;
        }
        enqueue(api.createVariant(request), callback);
    }

    public void updateVariant(String variantId, AdminModels.VariantRequest request,
                              RepositoryCallback<Void> callback) {
        if (Constants.USE_MOCK_DATA) {
            MockDataSource.adminSaveVariant(variantId, request, callback);
            return;
        }
        enqueue(api.updateVariant(variantId, request), callback);
    }

    public void deleteVariant(String variantId, RepositoryCallback<Void> callback) {
        if (Constants.USE_MOCK_DATA) {
            MockDataSource.adminDeleteVariant(variantId, callback);
            return;
        }
        enqueue(api.deleteVariant(variantId), callback);
    }
}
