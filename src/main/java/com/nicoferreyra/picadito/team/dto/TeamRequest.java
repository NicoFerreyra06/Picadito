package com.nicoferreyra.picadito.team.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record TeamRequest(@NotBlank @Size(max = 124) String name) {
    public TeamRequest {
        if (name != null) {
            name = name.strip();
        }
    }
}
