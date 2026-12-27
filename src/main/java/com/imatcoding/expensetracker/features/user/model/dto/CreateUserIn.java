package com.imatcoding.expensetracker.features.user.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateUserIn(
        @NotBlank(message = "Username required")
        @Size(max = 50, message = "Username max 50 characters")
        String username,

        @NotBlank(message = "Password required")
        @Size(min = 8, max = 72, message = "Password must be 8-72 characters")
        String password
) {
}
