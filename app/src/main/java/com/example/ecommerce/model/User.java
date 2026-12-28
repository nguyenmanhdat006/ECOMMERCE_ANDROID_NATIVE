package com.example.ecommerce.model;




public class User {
    public String id;
    public String firstName;
    public String lastName;
    public String avatar;
    public String email;
    public String phoneNumber;
    public String role;
    public Boolean enabled;


    public String getFullName() {
        String uLastName = (lastName == null) ? "" : lastName;
        String uFirstName = (firstName == null) ? "" : firstName;
        String compositeName = (uLastName + " " + uFirstName).trim();
        return compositeName.isEmpty() ? email : compositeName;
    }


    public boolean isAdmin() {
        return "ADMIN".equalsIgnoreCase(role);
    }


    public boolean isShipper() {
        return "SHIPPER".equalsIgnoreCase(role);
    }
}
