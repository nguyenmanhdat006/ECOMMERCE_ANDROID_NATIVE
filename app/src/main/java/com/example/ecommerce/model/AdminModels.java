package com.example.ecommerce.model;

import java.util.List;

// Dữ liệu gửi lên backend ở các màn quản trị.
public class AdminModels {

    // POST, PUT /api/products. Trường null sẽ không được gửi (khi sửa: giữ nguyên giá trị cũ).
    public static class ProductRequest {
        public String name;
        public String description;
        public Double price;
        public String brand;
        public Boolean newArrival;
        public String categoryId;
        public String categoryTypeId;
        public String slug; // bắt buộc khi thêm mới, ví dụ "ao-thun-basic"
    }

    // POST, PUT /api/category
    public static class CategoryRequest {
        public String name;
        public String code;
        public String description;
        public List<Category.CategoryType> categoryTypes;
    }

    // POST, PUT /api/category-types
    public static class CategoryTypeRequest {
        public String categoryId;
        public String name;
        public String code;
        public String description;
    }

    // POST, PUT /api/admin/users
    public static class UserRequest {
        public String firstName;
        public String lastName;
        public String email;
        public String phoneNumber;
        public String role;
        public boolean enabled;
    }

    // POST, PUT /api/product-variants
    public static class VariantRequest {
        public String productId;
        public String color;
        public String size;
        public Integer stockQuantity;
    }

    // PATCH /api/orders/{id}/status và PATCH /api/orders/{id}/payment-status
    public static class StatusRequest {
        public String status;

        public StatusRequest(String status) {
            this.status = status;
        }
    }
}
