package com.example.ecommerce.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.ecommerce.model.Category;
import com.example.ecommerce.model.Product;
import com.example.ecommerce.model.ProductFilter;
import com.example.ecommerce.model.ProductPage;
import com.example.ecommerce.repository.ProductRepository;
import com.example.ecommerce.repository.RepositoryCallback;
import com.example.ecommerce.util.Constants;
import com.example.ecommerce.util.Resource;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import retrofit2.Call;

// Luồng: màn hình yêu cầu → refresh → loadPage → onPageLoaded / onPageFailed → dữ liệu đổi → màn hình vẽ lại.
public class ProductListViewModel extends ViewModel {

    private final ProductRepository repository = new ProductRepository();

    private final MutableLiveData<Resource<List<Product>>> products = new MutableLiveData<>();
    private final MutableLiveData<List<Category>> categories = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<Boolean> loadingMore = new MutableLiveData<>(false);

    private final ProductFilter filter = new ProductFilter();
    private final List<Product> loadedProducts = new ArrayList<>();

    //limit  = size
    //offset = page × size
    private int currentPage = 0;
    private boolean hasNextPage = false;
    private int totalItems = 0; // tổng số sản phẩm khớp bộ lọc (server trả về), để hiện "16 kết quả"
    private boolean isLoading = false;
    private boolean isStarted = false;
    private int reviewRevision = -1;
    private Call<ProductPage> currentRequest;

    public LiveData<Resource<List<Product>>> getProducts() {
        return products;
    }

    public LiveData<List<Category>> getCategories() {
        return categories;
    }

    public int getTotalItems() {
        return totalItems;
    }

    public LiveData<Boolean> getLoadingMore() {
        return loadingMore;
    }

    public ProductFilter getFilter() {
        return filter;
    }

    public void start(String keyword, String categoryId) {
        if (isStarted) {
            return;
        }
        isStarted = true;
        filter.keyword = keyword;
        filter.categoryId = categoryId;
        refresh();
    }
    public void refresh() {
        // hủy req cũ nếu có
        cancelCurrentRequest();
        // tải danh mục
        loadCategoriesIfEmpty();

        loadedProducts.clear();
        hasNextPage = false;

        Resource<List<Product>> loadingState = Resource.loading();
        products.setValue(loadingState);
        loadPage(0);
    }

    /** Tải lại số trang đã xem khi dữ liệu đánh giá thay đổi. */
    public void refreshReviewRatings(int revision) {
        if (reviewRevision == -1) {
            reviewRevision = revision;
            return;
        }
        if (reviewRevision == revision) {
            return;
        }

        int lastPage = loadedProducts.isEmpty() ? 0 : currentPage;
        int productCount = (lastPage + 1) * Constants.PAGE_SIZE;
        cancelCurrentRequest();
        isLoading = true;
        currentRequest = repository.search(filter, 0, productCount, new RepositoryCallback<ProductPage>() {
            @Override
            public void onSuccess(ProductPage result) {
                reviewRevision = revision;
                loadedProducts.clear();
                onPageLoaded(lastPage, result, productCount);
            }

            @Override
            public void onError(String message) {
                onPageFailed(message);
            }
        });
    }

    /** Tải toàn bộ danh sách sản phẩm với kích thước lớn phục vụ chọn biến thể nhập kho. */
    public void loadAllForPicker() {
        cancelCurrentRequest();
        loadCategoriesIfEmpty();

        loadedProducts.clear();
        hasNextPage = false;

        Resource<List<Product>> loadingState = Resource.loading();
        products.setValue(loadingState);

        isLoading = true;
        currentRequest = repository.search(filter, 0, 100,
                new RepositoryCallback<ProductPage>() {
                    @Override
                    public void onSuccess(ProductPage data) {
                        currentPage = 0;
                        hasNextPage = data.getProducts().size() == 100;
                        loadedProducts.addAll(data.getProducts());
                        isLoading = false;
                        loadingMore.setValue(false);
                        products.setValue(Resource.success(new ArrayList<>(loadedProducts)));
                    }

                    @Override
                    public void onError(String message) {
                        isLoading = false;
                        loadingMore.setValue(false);
                        if (loadedProducts.isEmpty()) {
                            products.setValue(Resource.<List<Product>>error(message));
                        }
                    }
                });
    }

    public void loadMore() {
        if (isLoading || !hasNextPage) {
            return;
        }
        loadingMore.setValue(true);
        loadPage(currentPage + 1);
    }

    public void setKeyword(String newKeyword) {
        String keyword = null;
        if (newKeyword != null && !newKeyword.trim().isEmpty()) {
            keyword = newKeyword.trim();
        }

        if (Objects.equals(keyword, filter.keyword)) {
            return;
        }
        filter.keyword = keyword;
        refresh();
    }

    public void setCategory(String newCategoryId) {
        if (Objects.equals(newCategoryId, filter.categoryId)) {
            return;
        }
        filter.categoryId = newCategoryId;
        refresh();
    }

    public void setSort(String sortBy, String sortDirection) {
        filter.sortBy = sortBy;
        filter.sortDirection = sortDirection;
        refresh();
    }

    public void applyAdvancedFilter(ProductFilter advanced) {
        filter.brand = advanced.brand;
        filter.minPrice = advanced.minPrice;
        filter.maxPrice = advanced.maxPrice;
        filter.minRating = advanced.minRating;
        filter.onlyNew = advanced.onlyNew;
        refresh();
    }

    // Hàm này chỉ gửi đi page và size (page_size) = 10. Backend sẽ tự đổi sang LIMIT 10 OFFSET page*10.
    private void loadPage(int page) {
        isLoading = true;
    // yc bất đbộ, đăng ký vs cái callback là bao h có kết quả thì gọi onPageLoaded
        RepositoryCallback<ProductPage> callback = new RepositoryCallback<ProductPage>() {
            @Override
            public void onSuccess(ProductPage result) {
                onPageLoaded(page, result, Constants.PAGE_SIZE);
            }

            @Override
            public void onError(String message) {
                onPageFailed(message);
            }
        };

        currentRequest = repository.search(filter, page, Constants.PAGE_SIZE, callback);
    }

    //khi dữ liệu về thì làm gì
    // requestedSize: số món đã xin. Nhận về đủ số đó thì coi như còn trang sau, ít hơn là trang cuối.
    private void onPageLoaded(int page, ProductPage result, int requestedSize) {
        currentPage = page;                          // ghi nhớ đã tải tới trang này
        hasNextPage = result.getProducts().size() == requestedSize; // ghi nhớ còn trang sau không
        totalItems = result.getTotalItems();
        loadedProducts.addAll(result.getProducts()); // nối 10 món mới
        finishLoading();                             // hết đang tải

        products.setValue(Resource.success(new ArrayList<>(loadedProducts))); // báo Fragment vẽ lại
    }

    //khi tải dữ liệu thất bại
    private void onPageFailed(String message) {
        finishLoading();

        if (loadedProducts.isEmpty()) {
            Resource<List<Product>> errorState = Resource.error(message);
            products.setValue(errorState);
        }
    }

    private void finishLoading() {
        isLoading = false;
        loadingMore.setValue(false);
    }

    private void loadCategoriesIfEmpty() {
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
                // Xử lý lỗi khi tải danh mục
            }
        });
    }

    private void cancelCurrentRequest() {
        if (currentRequest != null) {
            currentRequest.cancel();
        }
    }

    @Override
    protected void onCleared() {
        cancelCurrentRequest();
    }
}
