package com.example.ecommerce.model;




public class ProductFilter {
    public String keyword;
    public String categoryId;
    public String brand;
    public Double minPrice;
    public Double maxPrice;
    public Double minRating;
    public boolean onlyNew;
    public String sortBy = "name";
    public String sortDirection = "asc";


    public int countActive() {
        int activeFilterCount = 0;
        if (brand != null && !brand.isEmpty()) activeFilterCount++;
        if (minPrice != null) activeFilterCount++;
        if (maxPrice != null) activeFilterCount++;
        if (minRating != null) activeFilterCount++;
        if (onlyNew) activeFilterCount++;
        return activeFilterCount;
    }


    public void clearAdvanced() {
        brand = null;
        minPrice = null;
        maxPrice = null;
        minRating = null;
        onlyNew = false;
    }
}
