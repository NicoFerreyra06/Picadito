package com.nicoferreyra.picadito.auth.dto;

import com.nicoferreyra.picadito.common.MaxBytes;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.Locale;

public record LoginRequest(
        @NotBlank @Size(max = 150) String email,
        @NotBlank @MaxBytes(72) String password
) {
    public LoginRequest {
        if (email != null) {
            email = email.strip().toLowerCase(Locale.ROOT);
        }
    }
}
