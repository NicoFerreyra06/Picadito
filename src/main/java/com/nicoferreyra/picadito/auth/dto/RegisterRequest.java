package com.nicoferreyra.picadito.auth.dto;

import com.nicoferreyra.picadito.common.MaxBytes;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.Locale;

public record RegisterRequest(
        @NotBlank @Size(max = 150) @Email String email,
        @NotBlank @Size(max = 50, min = 8) @MaxBytes(72) String password,
        @NotBlank @Size(max = 50) String name
) {
    public RegisterRequest {
        if (email != null){
            email = email.strip().toLowerCase(Locale.ROOT);
        }
    }
}
