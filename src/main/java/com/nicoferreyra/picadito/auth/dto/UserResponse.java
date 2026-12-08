package com.nicoferreyra.picadito.auth.dto;

import com.nicoferreyra.picadito.auth.User;

public record UserResponse(Long id, String email, String name) {

    public static UserResponse from(User user) {
        return new UserResponse(user.getId(), user.getEmail(), user.getName());
    }
}
