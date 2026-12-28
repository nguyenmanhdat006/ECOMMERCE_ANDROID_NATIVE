package com.example.ecommerce.repository;

import android.os.Handler;
import android.os.Looper;

import com.example.ecommerce.model.AdminModels;
import com.example.ecommerce.model.Category;
import com.example.ecommerce.model.Product;
import com.example.ecommerce.model.ProductFilter;
import com.example.ecommerce.model.ProductPage;
import com.example.ecommerce.model.ProductVariant;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * DỮ LIỆU GIẢ về sản phẩm và danh mục, dùng khi backend chưa chạy (USE_MOCK_DATA = true).
 * Dữ liệu giả về giỏ hàng, đơn hàng, địa chỉ, đánh giá, tài khoản nằm ở MockStore.
 *
 * Đổi kịch bản để xem các trạng thái giao diện: gán MockDataSource.scenario (xem enum Scenario).
 */
public final class MockDataSource {

    public enum Scenario {
        /** Có dữ liệu, phản hồi sau 0,5 giây. */
        NORMAL,
        /** Danh sách sản phẩm rỗng (xem trạng thái "không tìm thấy"). */
        EMPTY,
        /** Mọi yêu cầu đều báo lỗi (xem trạng thái lỗi + nút Thử lại). */
        ERROR,
        /** Có dữ liệu nhưng phản hồi sau 3 giây (xem trạng thái đang tải). */
        SLOW
    }

    /** Đổi giá trị này để xem các trạng thái khác nhau. */
    public static Scenario scenario = Scenario.NORMAL;

    private static final Gson GSON = new Gson();
    private static final Handler HANDLER = new Handler(Looper.getMainLooper());
    private static final String IMAGE_URL = "https://placehold.co/600x800/png?text="; // ảnh admin tải lên (giả)
    private static final String PHOTO_URL = "https://cdn.dummyjson.com/product-images/";

    private static final List<Category> CATEGORIES = new ArrayList<>();
    private static final List<Product> PRODUCTS = new ArrayList<>();

    private MockDataSource() {
    }

    // ---------------------------------------------------------------- Giả lập phản hồi mạng

    /** Trả dữ liệu thành công sau một khoảng trễ (giống mạng thật). */
    static <T> void success(RepositoryCallback<T> callback, T data) {
        deliver(callback, data, null);
    }

    /** Trả một thông báo lỗi sau một khoảng trễ. */
    static <T> void error(RepositoryCallback<T> callback, String message) {
        deliver(callback, null, message);
    }

    /** Trả lỗi kèm mã HTTP (vd 409) sau một khoảng trễ. */
    static <T> void httpError(final RepositoryCallback<T> callback, final int statusCode, final String message) {
        HANDLER.postDelayed(new Runnable() {
            @Override
            public void run() {
                callback.onHttpError(statusCode, message);
            }
        }, 500);
    }

    private static <T> void deliver(final RepositoryCallback<T> callback, final T data, final String errorMessage) {
        long delay = (scenario == Scenario.SLOW) ? 3000 : 500;
        HANDLER.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (scenario == Scenario.ERROR) {
                    callback.onError("Không kết nối được máy chủ. (dữ liệu giả - kịch bản ERROR)");
                } else if (errorMessage != null) {
                    callback.onError(errorMessage);
                } else {
                    callback.onSuccess(data);
                }
            }
        }, delay);
    }

    // ---------------------------------------------------------------- API giả: sản phẩm, danh mục

    static void getCategories(RepositoryCallback<List<Category>> callback) {
        success(callback, new ArrayList<>(categories()));
    }

    static void getProduct(String id, RepositoryCallback<Product> callback) {
        Product found = findProduct(id);
        if (found == null) {
            error(callback, "Không tìm thấy dữ liệu.");
        } else {
            success(callback, found);
        }
    }

    // ---------------------------------------------------------------- API giả: quản trị sản phẩm (Admin)
    // Sản phẩm giả chỉ đọc được, nên mỗi lần sửa: đổi sang JSON, sửa JSON, rồi tạo lại đối tượng mới.

    private interface JsonEditor {
        void edit(JsonObject json);
    }

    static void adminCreateProduct(AdminModels.ProductRequest request, RepositoryCallback<Product> callback) {
        JsonObject json = new JsonObject();
        json.addProperty("id", "mock-p-new-" + System.currentTimeMillis());
        json.add("variants", new JsonArray());
        json.add("productResources", new JsonArray());
        applyProductRequest(json, request);
        Product created = GSON.fromJson(json, Product.class);
        products().add(0, created);
        success(callback, created);
    }

    static void adminUpdateProduct(String productId, AdminModels.ProductRequest request,
                                   RepositoryCallback<Product> callback) {
        Product updated = editProduct(productId, json -> applyProductRequest(json, request));
        if (updated == null) {
            error(callback, "Không tìm thấy dữ liệu.");
        } else {
            success(callback, updated);
        }
    }

    static void adminDeleteProduct(String productId, RepositoryCallback<Void> callback) {
        int index = indexOfProduct(productId);
        if (index < 0) {
            error(callback, "Không tìm thấy dữ liệu.");
            return;
        }
        products().remove(index);
        success(callback, null);
    }

    static void adminAddImages(String productId, int count, boolean markFirstAsPrimary,
                               RepositoryCallback<Void> callback) {
        Product updated = editProduct(productId, json -> {
            JsonArray images = json.getAsJsonArray("productResources");
            String text = normalize(json.get("name").getAsString()).replace(' ', '+');
            for (int i = 0; i < count; i++) {
                JsonObject image = new JsonObject();
                image.addProperty("id", productId + "-img-new-" + System.currentTimeMillis() + "-" + i);
                image.addProperty("name", "image-" + (i + 1) + ".png");
                image.addProperty("url", IMAGE_URL + text + "+moi+" + (images.size() + 1));
                image.addProperty("type", "image/png");
                image.addProperty("isPrimary", false);
                images.add(image);
                if (markFirstAsPrimary && i == 0) {
                    markPrimary(json, image.get("id").getAsString());
                }
            }
        });
        finishEdit(updated, callback);
    }

    static void adminSetPrimaryImage(String productId, String imageId, RepositoryCallback<Void> callback) {
        finishEdit(editProduct(productId, json -> markPrimary(json, imageId)), callback);
    }

    static void adminDeleteImage(String productId, String imageId, RepositoryCallback<Void> callback) {
        Product updated = editProduct(productId, json -> {
            JsonArray images = json.getAsJsonArray("productResources");
            for (int i = 0; i < images.size(); i++) {
                if (images.get(i).getAsJsonObject().get("id").getAsString().equals(imageId)) {
                    images.remove(i);
                    return;
                }
            }
        });
        finishEdit(updated, callback);
    }

    // variantId = null: thêm biến thể mới vào sản phẩm request.productId
    static void adminSaveVariant(String variantId, AdminModels.VariantRequest request,
                                 RepositoryCallback<Void> callback) {
        String productId = request.productId;
        if (variantId != null) {
            Product owner = findProductByVariantId(variantId);
            productId = owner == null ? null : owner.getId();
        }
        Product updated = editProduct(productId, json -> {
            JsonArray variants = json.getAsJsonArray("variants");
            JsonObject variant = null;
            for (int i = 0; i < variants.size(); i++) {
                JsonObject v = variants.get(i).getAsJsonObject();
                if (v.get("id").getAsString().equals(variantId)) {
                    variant = v;
                }
            }
            if (variant == null) {
                variant = new JsonObject();
                variant.addProperty("id", json.get("id").getAsString() + "-v-new-" + System.currentTimeMillis());
                variants.add(variant);
            }
            variant.addProperty("color", request.color);
            variant.addProperty("size", request.size);
            variant.addProperty("stockQuantity", request.stockQuantity);
        });
        finishEdit(updated, callback);
    }

    static void adminDeleteVariant(String variantId, RepositoryCallback<Void> callback) {
        Product owner = findProductByVariantId(variantId);
        Product updated = owner == null ? null : editProduct(owner.getId(), json -> {
            JsonArray variants = json.getAsJsonArray("variants");
            for (int i = 0; i < variants.size(); i++) {
                if (variants.get(i).getAsJsonObject().get("id").getAsString().equals(variantId)) {
                    variants.remove(i);
                    return;
                }
            }
        });
        finishEdit(updated, callback);
    }

    // Sửa một sản phẩm qua JSON rồi thay vào danh sách. Trả về sản phẩm mới, hoặc null nếu không tìm thấy.
    private static Product editProduct(String productId, JsonEditor editor) {
        int index = indexOfProduct(productId);
        if (index < 0) {
            return null;
        }
        JsonObject json = GSON.toJsonTree(products().get(index)).getAsJsonObject();
        editor.edit(json);
        Product updated = GSON.fromJson(json, Product.class);
        products().set(index, updated);
        return updated;
    }

    private static void finishEdit(Product updated, RepositoryCallback<Void> callback) {
        if (updated == null) {
            error(callback, "Không tìm thấy dữ liệu.");
        } else {
            success(callback, null);
        }
    }

    private static int indexOfProduct(String productId) {
        List<Product> list = products();
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getId().equals(productId)) {
                return i;
            }
        }
        return -1;
    }

    // Đặt một ảnh làm ảnh chính (các ảnh khác bỏ chính) và dùng nó làm ảnh đại diện
    private static void markPrimary(JsonObject json, String imageId) {
        JsonArray images = json.getAsJsonArray("productResources");
        for (int i = 0; i < images.size(); i++) {
            JsonObject image = images.get(i).getAsJsonObject();
            boolean primary = image.get("id").getAsString().equals(imageId);
            image.addProperty("isPrimary", primary);
            if (primary) {
                json.addProperty("thumbnail", image.get("url").getAsString());
            }
        }
    }

    // Chép các trường khác null từ yêu cầu vào JSON sản phẩm
    private static void applyProductRequest(JsonObject json, AdminModels.ProductRequest request) {
        if (request.name != null) json.addProperty("name", request.name);
        if (request.description != null) json.addProperty("description", request.description);
        if (request.price != null) json.addProperty("price", request.price);
        if (request.brand != null) json.addProperty("brand", request.brand);
        if (request.newArrival != null) json.addProperty("newArrival", request.newArrival);
        if (request.slug != null) json.addProperty("slug", request.slug);
        if (request.categoryId != null) {
            for (Category category : categories()) {
                if (!category.getId().equals(request.categoryId)) {
                    continue;
                }
                json.addProperty("categoryId", category.getId());
                json.addProperty("categoryName", category.getName());
                for (Category.CategoryType type : category.getCategoryTypes()) {
                    if (type.id.equals(request.categoryTypeId)) {
                        json.addProperty("categoryTypeId", type.id);
                        json.addProperty("categoryTypeName", type.name);
                    }
                }
            }
        }
    }

    static void search(ProductFilter filter, int page, int size, RepositoryCallback<ProductPage> callback) {
        List<Product> result = new ArrayList<>();
        if (scenario != Scenario.EMPTY) {
            String key = normalize(filter.keyword);
            for (Product p : products()) {
                if (matches(p, filter, key)) {
                    result.add(p);
                }
            }
            sort(result, filter.sortBy, filter.sortDirection);
        }
        success(callback, toPage(result, page, size));
    }

    /** Kiểm tra một sản phẩm có thỏa các điều kiện lọc không. */
    private static boolean matches(Product p, ProductFilter filter, String normalizedKeyword) {
        if (filter.categoryId != null && !filter.categoryId.equals(p.getCategoryId())) {
            return false;
        }
        if (!normalizedKeyword.isEmpty()) {
            boolean found = normalize(p.getName()).contains(normalizedKeyword)
                    || normalize(p.getBrand()).contains(normalizedKeyword)
                    || normalize(p.getDescription()).contains(normalizedKeyword);
            if (!found) {
                return false;
            }
        }
        if (filter.brand != null && !filter.brand.isEmpty()
                && !normalize(p.getBrand()).equals(normalize(filter.brand))) {
            return false;
        }
        if (filter.minPrice != null && p.getPrice() < filter.minPrice) {
            return false;
        }
        if (filter.maxPrice != null && p.getPrice() > filter.maxPrice) {
            return false;
        }
        double rating = (p.getRating() == null) ? 0 : p.getRating();
        if (filter.minRating != null && rating < filter.minRating) {
            return false;
        }
        if (filter.onlyNew && !p.isNewArrival()) {
            return false;
        }
        return true;
    }

    // ---------------------------------------------------------------- Tra cứu cho MockStore

    /** Toàn bộ sản phẩm giả. */
    static List<Product> allProducts() {
        return products();
    }

    static Product findProduct(String id) {
        for (Product p : products()) {
            if (p.getId().equals(id)) {
                return p;
            }
        }
        return null;
    }

    /** Tìm sản phẩm chứa một biến thể (dùng khi thêm giỏ hàng, tạo đơn). */
    static Product findProductByVariantId(String variantId) {
        for (Product p : products()) {
            for (ProductVariant v : p.getVariants()) {
                if (v.getId().equals(variantId)) {
                    return p;
                }
            }
        }
        return null;
    }

    static ProductVariant findVariant(String variantId) {
        Product p = findProductByVariantId(variantId);
        if (p == null) {
            return null;
        }
        for (ProductVariant v : p.getVariants()) {
            if (v.getId().equals(variantId)) {
                return v;
            }
        }
        return null;
    }

    // ---------------------------------------------------------------- Tiện ích

    private static ProductPage toPage(List<Product> all, int page, int size) {
        int total = all.size();
        int from = Math.min(page * size, total);
        int to = Math.min(from + size, total);
        JsonObject json = new JsonObject();
        json.addProperty("totalItems", total);
        json.addProperty("totalPages", (int) Math.ceil(total / (double) size));
        json.addProperty("pageSize", size);
        json.addProperty("currentPage", page);
        json.addProperty("hasNext", to < total);
        json.addProperty("hasPrevious", page > 0);
        json.add("products", GSON.toJsonTree(all.subList(from, to)));
        return GSON.fromJson(json, ProductPage.class);
    }

    /** Sắp xếp theo tên, giá hoặc điểm đánh giá, tăng hoặc giảm dần. */
    private static void sort(List<Product> list, final String sortBy, String sortDirection) {
        Comparator<Product> comparator = new Comparator<Product>() {
            @Override
            public int compare(Product a, Product b) {
                if ("price".equals(sortBy)) {
                    return Double.compare(a.getPrice(), b.getPrice());
                }
                if ("rating".equals(sortBy)) {
                    double ra = (a.getRating() == null) ? 0 : a.getRating();
                    double rb = (b.getRating() == null) ? 0 : b.getRating();
                    return Double.compare(ra, rb);
                }
                return normalize(a.getName()).compareTo(normalize(b.getName()));
            }
        };
        Collections.sort(list, comparator);
        if ("desc".equals(sortDirection)) {
            Collections.reverse(list);
        }
    }

    /** Bỏ dấu tiếng Việt và chữ hoa để tìm kiếm giống backend ("ao" khớp "Áo"). */
    private static String normalize(String text) {
        if (text == null) {
            return "";
        }
        String s = Normalizer.normalize(text, Normalizer.Form.NFD).replaceAll("\\p{M}+", "");
        return s.replace('đ', 'd').replace('Đ', 'D').toLowerCase(Locale.ROOT).trim();
    }

    // ---------------------------------------------------------------- Dữ liệu giả

    private static synchronized List<Category> categories() {
        if (CATEGORIES.isEmpty()) {
            CATEGORIES.add(category("mock-c-men", "Thời trang nam", "MEN", "Áo thun", "Áo polo", "Áo sơ mi"));
            CATEGORIES.add(category("mock-c-women", "Thời trang nữ", "WOMEN", "Váy", "Đầm"));
            CATEGORIES.add(category("mock-c-acc", "Phụ kiện", "ACC", "Túi", "Giày", "Đồng hồ", "Kính"));
        }
        return CATEGORIES;
    }

    private static synchronized List<Product> products() {
        if (!PRODUCTS.isEmpty()) {
            return PRODUCTS;
        }
        Category men = categories().get(0);
        Category women = categories().get(1);
        Category acc = categories().get(2);
        String[] sizesTop = {"S", "M", "L", "XL"};
        String[] sizesShoes = {"38", "39", "40", "41", "42", "43"};
        String[] free = {"Free size"};

        // Thứ tự tham số: id, tên, mô tả, giá, thương hiệu, điểm, danh mục, loại, hàng mới,
        //                 số ảnh, các size, các màu, tồn kho cơ bản
        // Ảnh thật lấy từ kho ảnh mẫu DummyJSON (cần mạng để hiện). photos(thư mục, số ảnh)
        PRODUCTS.add(product("mock-p-01", "Áo thun basic cổ tròn", "Cotton 100%, form regular, thoáng mát.", 259000, "Routine", 4.5, men, "Áo thun", false, photos("mens-shirts/gigabyte-aorus-men-tshirt", 3), sizesTop, new String[]{"Trắng", "Đen"}, 12));
        PRODUCTS.add(product("mock-p-02", "Áo polo pique", "Áo polo vải cá sấu, cổ dệt bo.", 349000, "Routine", 4.2, men, "Áo polo", false, photos("mens-shirts/man-short-sleeve-shirt", 2), sizesTop, new String[]{"Xanh navy", "Trắng"}, 8));
        PRODUCTS.add(product("mock-p-03", "Áo sơ mi caro xanh đen", "Vải flannel mềm, họa tiết caro xanh đen.", 399000, "Levi's", 4.6, men, "Áo sơ mi", false, photos("mens-shirts/blue-&-black-check-shirt", 2), sizesTop, new String[]{"Xanh đen"}, 6));
        PRODUCTS.add(product("mock-p-04", "Áo sơ mi kẻ ô", "Sơ mi kẻ ô cổ điển, mặc thoáng.", 329000, "Coolmate", 4.0, men, "Áo sơ mi", false, photos("mens-shirts/man-plaid-shirt", 1), sizesTop, new String[]{"Đỏ", "Xanh"}, 5));
        PRODUCTS.add(product("mock-p-05", "Áo sơ mi oxford tay dài", "Sơ mi oxford dày dặn, ít nhăn, mặc đi làm hay đi chơi đều đẹp.", 459000, "Owen", 4.8, men, "Áo sơ mi", false, photos("mens-shirts/men-check-shirt", 3), sizesTop, new String[]{"Trắng", "Xanh nhạt", "Hồng"}, 10));
        PRODUCTS.add(product("mock-p-06", "Váy midi hoa nhí", "Váy xòe nhẹ, họa tiết hoa nhí vintage.", 520000, "Yody", 4.4, women, "Váy", false, photos("tops/girl-summer-dress", 2), sizesTop, new String[]{"Hoa vàng", "Hoa hồng"}, 7));
        PRODUCTS.add(product("mock-p-07", "Đầm xanh dáng xòe", "Đầm xòe nhẹ, cổ tròn, màu xanh dịu.", 690000, "Uniqlo", 4.7, women, "Đầm", true, photos("tops/blue-frock", 3), sizesTop, new String[]{"Xanh", "Xám", "Be"}, 9));
        PRODUCTS.add(product("mock-p-08", "Đầm suông tay lỡ", "Dáng suông thoải mái, chất đũi mát.", 380000, "Yody", 4.1, women, "Đầm", true, photos("tops/gray-dress", 1), sizesTop, new String[]{"Xám"}, 4));
        PRODUCTS.add(product("mock-p-09", "Túi xách tay nữ màu xanh", "Túi da tổng hợp, quai xách và dây đeo chéo.", 459000, "Coolmate", 4.3, acc, "Túi", false, photos("womens-bags/blue-women's-handbag", 2), free, new String[]{"Xanh"}, 20));
        // Hết hàng toàn bộ, chưa có đánh giá
        PRODUCTS.add(product("mock-p-10", "Túi da Heshe", "Túi da thật. Hiện đang hết hàng để test.", 1590000, "Heshe", null, acc, "Túi", false, photos("womens-bags/heshe-women's-leather-bag", 1), free, new String[]{"Nâu"}, 0));
        // Không có mô tả
        PRODUCTS.add(product("mock-p-11", "Túi xách đen", null, 399000, "Routine", 4.5, acc, "Túi", false, photos("womens-bags/women-handbag-black", 2), free, new String[]{"Đen"}, 15));
        // Tên rất dài, nhiều size
        PRODUCTS.add(product("mock-p-12", "Giày sneaker da trắng cổ thấp phối đế êm siêu nhẹ phiên bản giới hạn mùa hè", "Da thật, đế cao su non, êm chân khi đi bộ cả ngày.", 1290000, "Adidas", 4.9, acc, "Giày", true, photos("mens-shoes/sports-sneakers-off-white-red", 3), sizesShoes, new String[]{"Trắng", "Trắng kem"}, 3));
        PRODUCTS.add(product("mock-p-13", "Đồng hồ dây da nâu", "Mặt kính cường lực, dây da bò thật.", 1249000, "Owen", 3.9, acc, "Đồng hồ", false, photos("mens-watches/brown-leather-belt-watch", 2), free, new String[]{"Nâu", "Đen"}, 11));
        // Không có biến thể (không mua được), chưa có đánh giá
        PRODUCTS.add(product("mock-p-14", "Kính mát gọng tròn", "Chống tia UV400.", 320000, "Rayban", null, acc, "Kính", false, photos("sunglasses/classic-sun-glasses", 2), new String[0], new String[0], 0));
        return PRODUCTS;
    }

    // Đường dẫn ảnh sản phẩm thật: photos("mens-shirts/man-plaid-shirt", 2) → ảnh 1.webp, 2.webp
    private static String[] photos(String folder, int count) {
        String[] urls = new String[count];
        for (int i = 0; i < count; i++) {
            urls[i] = PHOTO_URL + folder + "/" + (i + 1) + ".webp";
        }
        return urls;
    }

    private static Category category(String id, String name, String code, String... typeNames) {
        JsonObject json = new JsonObject();
        json.addProperty("id", id);
        json.addProperty("name", name);
        json.addProperty("code", code);
        json.addProperty("description", name);
        JsonArray types = new JsonArray();
        for (String typeName : typeNames) {
            JsonObject type = new JsonObject();
            type.addProperty("id", id + "-" + typeName);
            type.addProperty("name", typeName);
            types.add(type);
        }
        json.add("categoryTypes", types);
        return GSON.fromJson(json, Category.class);
    }

    /**
     * Tạo một sản phẩm giả từ các thông tin cơ bản.
     * baseStock = 0: hết hàng toàn bộ; lớn hơn 0: tồn kho cơ bản (cứ 4 biến thể có 1 cái hết hàng để thử chip bị mờ).
     */
    private static Product product(String id, String name, String description, double price, String brand,
                                   Double rating, Category category, String typeName, boolean isNew,
                                   String[] imageUrls, String[] sizes, String[] colors, int baseStock) {
        JsonObject json = new JsonObject();
        json.addProperty("id", id);
        json.addProperty("name", name);
        json.addProperty("description", description);
        json.addProperty("price", price);
        json.addProperty("brand", brand);
        json.addProperty("rating", rating);
        json.addProperty("categoryId", category.getId());
        json.addProperty("categoryName", category.getName());
        json.addProperty("categoryTypeId", "mock-t-" + typeName.toLowerCase(Locale.ROOT).replace(' ', '-'));
        json.addProperty("categoryTypeName", typeName);
        json.addProperty("slug", id);
        json.addProperty("newArrival", isNew);

        // Ảnh đầu tiên là ảnh chính
        JsonArray resources = new JsonArray();
        for (int i = 0; i < imageUrls.length; i++) {
            JsonObject r = new JsonObject();
            r.addProperty("id", id + "-img-" + i);
            r.addProperty("name", id + "-" + i + ".webp");
            r.addProperty("url", imageUrls[i]);
            r.addProperty("type", "image/webp");
            r.addProperty("isPrimary", i == 0);
            resources.add(r);
        }
        json.add("productResources", resources);
        if (imageUrls.length > 0) {
            json.addProperty("thumbnail", imageUrls[0]);
        }

        // Mỗi cặp (size, màu) là một biến thể
        JsonArray variants = new JsonArray();
        int index = 0;
        for (String size : sizes) {
            for (String color : colors) {
                JsonObject v = new JsonObject();
                v.addProperty("id", id + "-v-" + index);
                v.addProperty("size", size);
                v.addProperty("color", color);
                int stock = 0;
                if (baseStock > 0 && index % 4 != 3) {
                    stock = baseStock + (index * 3) % 7;
                }
                v.addProperty("stockQuantity", stock);
                variants.add(v);
                index++;
            }
        }
        json.add("variants", variants);
        return GSON.fromJson(json, Product.class);
    }
}
