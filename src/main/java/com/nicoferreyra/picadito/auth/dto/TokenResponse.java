package com.nicoferreyra.picadito.auth.dto;

public record TokenResponse(String accessToken, String refreshToken) {
}
