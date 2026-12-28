package com.example.ecommerce.service;

import com.example.ecommerce.model.AdminModels;
import com.example.ecommerce.model.Address;
import com.example.ecommerce.model.AuthModels;
import com.example.ecommerce.model.CartItem;
import com.example.ecommerce.model.Category;
import com.example.ecommerce.model.DashboardKpi;
import com.example.ecommerce.model.Order;
import com.example.ecommerce.model.ShipperOrder;
import com.example.ecommerce.model.Product;
import com.example.ecommerce.model.ProductPage;
import com.example.ecommerce.model.Receipt;
import com.example.ecommerce.model.Review;
import com.example.ecommerce.model.User;

import java.util.List;

import okhttp3.MultipartBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.Multipart;
import retrofit2.http.PATCH;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Part;
import retrofit2.http.Path;
import retrofit2.http.Query;

/**
 * Danh sách các API của backend (xem docs/API_CONTRACT.md bên Ecommerce_BE).
 * Mỗi hàm tương ứng một API. Tham số @Query bằng null sẽ không được gửi lên.
 * Những API không cần dữ liệu trả về dùng Call<Void>.
 */
public interface ApiService {

    // ---------------------------------------------------------------- Đăng nhập, đăng ký

    @PUT("api/user/profile")
    Call<User> updateProfile(@Body AuthModels.ProfileRequest body);

    @POST("api/auth/login")
    Call<AuthModels.LoginResponse> login(@Body AuthModels.LoginRequest body);

    @POST("api/auth/register")
    Call<AuthModels.ApiMessage> register(@Body AuthModels.RegisterRequest body);

    @POST("api/auth/verify")
    Call<Void> verify(@Body AuthModels.VerifyRequest body);

    @POST("api/auth/resend-verification")
    Call<AuthModels.ApiMessage> resendVerification(@Body java.util.Map<String, String> body);

    // ---------------------------------------------------------------- Sản phẩm, danh mục

    @GET("api/products/search")
    Call<ProductPage> searchProducts(
            @Query("keyword") String keyword,
            @Query("categoryId") String categoryId,
            @Query("brand") String brand,
            @Query("minPrice") Double minPrice,
            @Query("maxPrice") Double maxPrice,
            @Query("minRating") Double minRating,
            @Query("isNewArrival") Boolean isNewArrival,
            @Query("sortBy") String sortBy,
            @Query("sortDirection") String sortDirection,
            @Query("page") int page,
            @Query("size") int size);

    @GET("api/products/{id}")
    Call<Product> getProduct(@Path("id") String id);

    @GET("api/category")
    Call<List<Category>> getCategories();

    // ---------------------------------------------------------------- Giỏ hàng (cần đăng nhập)

    @GET("api/carts/user/{userId}")
    Call<List<CartItem>> getCart(@Path("userId") String userId);

    @POST("api/carts")
    Call<Void> addToCart(@Body CartItem.Request body);

    @PUT("api/carts/{id}")
    Call<Void> updateCartItem(@Path("id") String id, @Body CartItem.Request body);

    @DELETE("api/carts/{id}")
    Call<Void> deleteCartItem(@Path("id") String id);

    // ---------------------------------------------------------------- Địa chỉ (cần đăng nhập)

    @GET("api/addresses/my-addresses")
    Call<List<Address>> getMyAddresses();

    @POST("api/addresses")
    Call<Address> createAddress(@Body Address body);

    @PUT("api/addresses/{id}")
    Call<Address> updateAddress(@Path("id") String id, @Body Address body);

    @DELETE("api/addresses/{id}")
    Call<Void> deleteAddress(@Path("id") String id);

    // ---------------------------------------------------------------- Đơn hàng (cần đăng nhập)

    @POST("api/orders")
    Call<Order> createOrder(@Body Order.Request body);

    @GET("api/orders/me")
    Call<List<Order>> getMyOrders();

    @GET("api/orders/{id}")
    Call<Order> getOrder(@Path("id") String id);

    // ---------------------------------------------------------------- Đánh giá

    @GET("api/reviews/product/{productId}")
    Call<List<Review>> getProductReviews(@Path("productId") String productId);

    @POST("api/reviews")
    Call<Review> createReview(@Body Review.Request body);

    @PUT("api/reviews/{id}")
    Call<Review> updateReview(@Path("id") String id, @Body Review.Request body);

    @DELETE("api/reviews/{id}")
    Call<Void> deleteReview(@Path("id") String id);

    // ---------------------------------------------------------------- Quản trị danh mục (ADMIN)

    @GET("api/category/{id}")
    Call<Category> getCategory(@Path("id") String id);

    @POST("api/category")
    Call<Category> createCategory(@Body AdminModels.CategoryRequest body);

    @PUT("api/category/{id}")
    Call<Category> updateCategory(@Path("id") String id, @Body AdminModels.CategoryRequest body);

    @DELETE("api/category/{id}")
    Call<Void> deleteCategory(@Path("id") String id);

    @GET("api/category-types/{id}")
    Call<Category.CategoryType> getCategoryType(@Path("id") String id);

    @POST("api/category-types")
    Call<Category.CategoryType> createCategoryType(@Body AdminModels.CategoryTypeRequest body);

    @PUT("api/category-types/{id}")
    Call<Category.CategoryType> updateCategoryType(@Path("id") String id,
                                                  @Body AdminModels.CategoryTypeRequest body);

    @DELETE("api/category-types/{id}")
    Call<Void> deleteCategoryType(@Path("id") String id);
    // ---------------------------------------------------------------- Quản trị người dùng (ADMIN)

    @GET("api/admin/users")
    Call<List<User>> getAdminUsers();

    @GET("api/admin/users/{id}")
    Call<User> getAdminUser(@Path("id") String id);

    @POST("api/admin/users")
    Call<User> createAdminUser(@Body AdminModels.UserRequest body);

    @PUT("api/admin/users/{id}")
    Call<User> updateAdminUser(@Path("id") String id, @Body AdminModels.UserRequest body);

    @DELETE("api/admin/users/{id}")
    Call<Void> disableAdminUser(@Path("id") String id);

    // ---------------------------------------------------------------- Quản trị sản phẩm (ADMIN)

    @POST("api/products")
    Call<Product> createProduct(@Body AdminModels.ProductRequest body);

    @PUT("api/products/{id}")
    Call<Product> updateProduct(@Path("id") String id, @Body AdminModels.ProductRequest body);

    @DELETE("api/products/{id}")
    Call<Void> deleteProduct(@Path("id") String id);

    @Multipart
    @POST("api/products/{id}/resources")
    Call<Void> uploadProductImages(@Path("id") String productId, @Part List<MultipartBody.Part> files,
                                   @Query("markFirstAsPrimary") boolean markFirstAsPrimary);

    @PUT("api/products/{id}/resources/{resourceId}/primary")
    Call<Void> setPrimaryProductImage(@Path("id") String productId, @Path("resourceId") String resourceId);

    @DELETE("api/products/{id}/resources/{resourceId}")
    Call<Void> deleteProductImage(@Path("id") String productId, @Path("resourceId") String resourceId);

    @POST("api/product-variants")
    Call<Void> createVariant(@Body AdminModels.VariantRequest body);

    @PUT("api/product-variants/{id}")
    Call<Void> updateVariant(@Path("id") String id, @Body AdminModels.VariantRequest body);

    @DELETE("api/product-variants/{id}")
    Call<Void> deleteVariant(@Path("id") String id);

    // ---------------------------------------------------------------- Quản lý đơn hàng (Admin)
    @GET("api/orders")
    Call<List<Order>> getAllOrders();

    @PATCH("api/orders/{id}/status")
    Call<Void> updateOrderStatus(@Path("id") String id, @Body AdminModels.StatusRequest body);

    @PATCH("api/orders/{id}/payment-status")
    Call<Void> updateOrderPaymentStatus(@Path("id") String id, @Body AdminModels.StatusRequest body);

    @DELETE("api/orders/{id}")
    Call<Void> deleteOrder(@Path("id") String id);

    // ---------------------------------------------------------------- Phiếu nhập kho (Admin)
    @GET("api/inventory-receipts")
    Call<List<Receipt>> getReceipts();

    @GET("api/inventory-receipts/{id}")
    Call<Receipt> getReceipt(@Path("id") String id);

    @POST("api/inventory-receipts")
    Call<Receipt> createReceipt(@Body Receipt.Request body);

    @PUT("api/inventory-receipts/{id}")
    Call<Receipt> updateReceipt(@Path("id") String id, @Body Receipt.Request body);

    @DELETE("api/inventory-receipts/{id}")
    Call<Void> deleteReceipt(@Path("id") String id);

    // B2 Dashboard (Admin)
    @GET("api/dashboard/kpi")
    Call<DashboardKpi> getDashboardKpi();

    // ---------------------------------------------------------------- Shipper (chỉ tài khoản SHIPPER)

    // Kho đơn chờ lấy: đơn SHIPPING chưa có shipper, đơn cũ lên trước
    @GET("api/shipper/orders/available")
    Call<List<ShipperOrder>> getShipperAvailable(@Query("page") int page, @Query("size") int size);

    // Đơn của tôi: group = "delivering" (đang giao) hoặc "done" (đã xong)
    @GET("api/shipper/orders/mine")
    Call<List<ShipperOrder>> getShipperMine(@Query("group") String group);

    @GET("api/shipper/orders/{id}")
    Call<ShipperOrder> getShipperOrder(@Path("id") String id);

    // Nhận đơn: 409 nếu shipper khác đã nhận trước
    @POST("api/shipper/orders/{id}/claim")
    Call<ShipperOrder> claimOrder(@Path("id") String id);

    // Báo kết quả giao: success = true (PAID) / false + note (REFUND)
    @POST("api/shipper/orders/{id}/deliver")
    Call<ShipperOrder> deliverOrder(@Path("id") String id, @Body ShipperOrder.DeliveryResult body);
}
