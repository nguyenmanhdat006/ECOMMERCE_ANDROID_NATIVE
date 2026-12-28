package com.example.ecommerce.repository;

import com.example.ecommerce.model.CartItem;
import com.example.ecommerce.model.User;
import com.example.ecommerce.service.ApiService;
import com.example.ecommerce.service.RetrofitClient;
import com.example.ecommerce.util.Constants;
import com.example.ecommerce.util.SessionManager;

import java.util.List;

/**
 * Xử lý dữ liệu giỏ hàng cá nhân.
 */
public class CartRepository extends BaseRepository {

    private final ApiService api = Constants.USE_MOCK_DATA ? null : RetrofitClient.getApiService();

    public void getCart(RepositoryCallback<List<CartItem>> callback) {
        if (Constants.USE_MOCK_DATA) {
            MockDataSource.success(callback, MockStore.getCart());
            return;
        }
        User user = SessionManager.getUser();
        if (user == null) {
            callback.onHttpError(401, "Vui lòng đăng nhập để xem giỏ hàng.");
            return;
        }
        enqueue(api.getCart(user.id), callback);
    }

    /** Thêm sản phẩm vào giỏ hàng. */
    public void addToCart(String variantId, int quantity, RepositoryCallback<Void> callback) {
        if (Constants.USE_MOCK_DATA) {
            replyMock(MockStore.addToCart(variantId, quantity), callback);
            return;
        }
        enqueue(api.addToCart(new CartItem.Request(variantId, quantity)), callback);
    }

    /** Cập nhật số lượng của mục hàng trong giỏ. */
    public void updateQuantity(String cartItemId, String variantId, int quantity, RepositoryCallback<Void> callback) {
        if (Constants.USE_MOCK_DATA) {
            replyMock(MockStore.updateCartItem(cartItemId, quantity), callback);
            return;
        }
        enqueue(api.updateCartItem(cartItemId, new CartItem.Request(variantId, quantity)), callback);
    }

    public void deleteItem(String cartItemId, RepositoryCallback<Void> callback) {
        if (Constants.USE_MOCK_DATA) {
            MockStore.deleteCartItem(cartItemId);
            MockDataSource.success(callback, null);
            return;
        }
        enqueue(api.deleteCartItem(cartItemId), callback);
    }

    /** Trả về phản hồi giả định trong chế độ Mock Data. */
    private void replyMock(String mockErrMsg, RepositoryCallback<Void> callback) {
        if (mockErrMsg == null) {
            MockDataSource.success(callback, null);
        } else {
            MockDataSource.error(callback, mockErrMsg);
        }
    }
}
