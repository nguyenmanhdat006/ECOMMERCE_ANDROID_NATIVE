package com.example.ecommerce.model;




public class Review {
    public String id;
    public int rating;
    public String comment;
    public String createdAt;
    public String updatedAt;
    public Reviewer user;

    public transient String orderItemId;


    public static class Reviewer {
        public String id;
        public String firstName;
        public String lastName;
        public String avatar;

        public String getFullName() {
            String surname = (lastName == null) ? "" : lastName;
            String givenName = (firstName == null) ? "" : firstName;
            return (surname + " " + givenName).trim();
        }
    }


    public static class Request {
        public String productId;
        public String orderItemId;
        public int rating;
        public String comment;
    }
}
