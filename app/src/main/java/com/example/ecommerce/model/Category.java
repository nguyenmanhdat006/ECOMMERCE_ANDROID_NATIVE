package com.example.ecommerce.model;

import java.util.ArrayList;
import java.util.List;


public class Category {
    private String id;
    private String name;
    private String code;
    private String description;
    private List<CategoryType> categoryTypes;

    public String getId() { return id; }
    public String getName() { return name; }
    public String getCode() { return code; }
    public String getDescription() { return description; }

    public List<CategoryType> getCategoryTypes() {
        return categoryTypes == null ? new ArrayList<>() : categoryTypes;
    }


    public static class CategoryType {
        public String id;
        public String name;
        public String code;
        public String description;
    }
}
