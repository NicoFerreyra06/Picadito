package com.nicoferreyra.picadito.auth;

public class TokenInvalidException extends RuntimeException {
    public TokenInvalidException() {
        super("Token invalido");
    }
}
