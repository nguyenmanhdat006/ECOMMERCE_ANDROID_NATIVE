package com.example.ecommerce.util;

import com.example.ecommerce.model.Address;

import java.util.ArrayList;
import java.util.List;




public final class CheckoutSession {


    public static class Item {
        public String variantId;
        public String productName;
        public String imageUrl;
        public String variantText;
        public double price;
        public int quantity;
        public String cartItemId;
    }

    private static final List<Item> ITEMS = new ArrayList<>();
    private static Address selectedAddress;

    private CheckoutSession() {
    }

    public static void setItems(List<Item> newItems) {
        ITEMS.clear();
        ITEMS.addAll(newItems);
    }

    public static List<Item> getItems() {
        return ITEMS;
    }


    public static double getTotal() {
        double sumTotal = 0;
        for (Item sessionLine : ITEMS) {
            sumTotal += sessionLine.price * sessionLine.quantity;
        }
        return sumTotal;
    }

    public static Address getSelectedAddress() {
        return selectedAddress;
    }

    public static void setSelectedAddress(Address address) {
        selectedAddress = address;
    }


    public static void clear() {
        ITEMS.clear();
        selectedAddress = null;
    }
}
