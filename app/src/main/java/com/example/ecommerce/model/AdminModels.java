package com.example.ecommerce.model;

import java.util.List;


public class AdminModels {


    public static class ProductRequest {
        public String name;
        public String description;
        public Double price;
        public String brand;
        public Boolean newArrival;
        public String categoryId;
        public String categoryTypeId;
        public String slug;
    }


    public static class CategoryRequest {
        public String name;
        public String code;
        public String description;
        public List<Category.CategoryType> categoryTypes;
    }


    public static class CategoryTypeRequest {
        public String categoryId;
        public String name;
        public String code;
        public String description;
    }


    public static class UserRequest {
        public String firstName;
        public String lastName;
        public String email;
        public String phoneNumber;
        public String role;
        public boolean enabled;
    }


    public static class VariantRequest {
        public String productId;
        public String color;
        public String size;
        public Integer stockQuantity;
    }


    public static class StatusRequest {
        public String status;

        public StatusRequest(String status) {
            this.status = status;
        }
    }
}
