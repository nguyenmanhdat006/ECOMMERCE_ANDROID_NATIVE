package com.example.ecommerce.model;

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
}
