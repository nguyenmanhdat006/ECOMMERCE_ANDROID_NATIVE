package com.example.ecommerce.model;




public class Address {
    public String id;
    public String name;
    public String street;
    public String city;
    public String state;
    public String zipCode;
    public String phoneNumber;


    public String getFullLine() {
        return street + ", " + state + ", " + city;
    }


    public String getDisplayName() {
        if (name == null || name.trim().isEmpty()) {
            return "Địa chỉ";
        }
        return name;
    }


    public String toShippingText() {
        return getDisplayName() + " - " + phoneNumber + " - " + getFullLine();
    }
}
