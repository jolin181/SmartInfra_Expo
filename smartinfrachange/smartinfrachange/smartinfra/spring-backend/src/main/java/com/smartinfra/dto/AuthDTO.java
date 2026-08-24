package com.smartinfra.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

public class AuthDTO {

    @Data
    public static class RegisterRequest {
        @Email(message = "email: Must be a valid email")
        @NotBlank(message = "email: Required")
        private String email;

        @Size(min = 6, message = "password: Must be at least 6 characters")
        @NotBlank(message = "password: Required")
        private String password;

        @NotBlank(message = "fullName: Required")
        private String fullName;
    }

    @Data
    public static class LoginRequest {
        @Email(message = "email: Must be a valid email")
        @NotBlank(message = "email: Required")
        private String email;

        @NotBlank(message = "password: Required")
        private String password;
    }

    @Data
    public static class CreateOfficialRequest {
        @Email(message = "email: Must be a valid email")
        @NotBlank(message = "email: Required")
        private String email;

        @Size(min = 6, message = "password: Must be at least 6 characters")
        @NotBlank(message = "password: Required")
        private String password;

        @NotBlank(message = "fullName: Required")
        private String fullName;
    }

    @Data
    public static class ProfileResponse {
        private String id;
        private String email;
        private String fullName;
        private String role;
    }

    @Data
    public static class LoginResponse {
        private String token;
        private ProfileResponse user;
    }

    @Data
    public static class CreateOfficialResponse {
        private ProfileResponse user;
    }
}
