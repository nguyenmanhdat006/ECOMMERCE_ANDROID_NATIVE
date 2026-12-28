package com.example.ecommerce.model;





public class AuthModels {


    public static class LoginRequest {
        public String userName;
        public String password;

        public LoginRequest(String userName, String password) {
            this.userName = userName;
            this.password = password;
        }
    }


    public static class LoginResponse {
        public String token;
        public User user;
    }


    public static class RegisterRequest {
        public String email;
        public String password;
        public String firstName;
        public String lastName;
        public String phoneNumber;
    }

    public static class ProfileRequest {
        public String firstName;
        public String lastName;
        public String phoneNumber;
    }


    public static class VerifyRequest {
        public String userName;
        public String code;

        public VerifyRequest(String userName, String code) {
            this.userName = userName;
            this.code = code;
        }
    }


    public static class ApiMessage {
        public int code;
        public String message;
    }
}
