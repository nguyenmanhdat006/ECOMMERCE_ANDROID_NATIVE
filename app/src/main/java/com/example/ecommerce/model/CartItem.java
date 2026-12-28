package com.example.ecommerce.model;




public class CartItem {
    public String id;
    public Product product;
    public ProductVariant productVariant;
    public int quantity;
    public String userId;


    public String getVariantText() {
        if (productVariant == null) {
            return "";
        }
        return productVariant.getSize() + ", " + productVariant.getColor();
    }


    public String getVariantLabel() {
        if (productVariant == null) {
            return "";
        }
        String cVal = productVariant.getColor();
        String sVal = productVariant.getSize();
        boolean isColorPresent = cVal != null && !cVal.isEmpty();
        boolean isSizePresent = sVal != null && !sVal.isEmpty();
        if (isColorPresent && isSizePresent) {
            return cVal + ", " + sVal;
        }
        return isColorPresent ? cVal : (isSizePresent ? sVal : "");
    }


    public double getLineTotal() {
        return product.getPrice() * quantity;
    }


    public static class Request {
        public String productVariantId;
        public int quantity;

        public Request(String productVariantId, int quantity) {
            this.productVariantId = productVariantId;
            this.quantity = quantity;
        }
    }
}
