package com.business.backend.member;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record SignupRequest(
        @NotBlank String userId,
        @NotBlank String password,
        @NotBlank String userName,
        @NotBlank @Email String email,
        @NotBlank String role
) {
}
