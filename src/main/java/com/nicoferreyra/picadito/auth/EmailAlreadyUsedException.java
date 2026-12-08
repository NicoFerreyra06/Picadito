package com.nicoferreyra.picadito.auth;

public class EmailAlreadyUsedException extends RuntimeException {
    public EmailAlreadyUsedException(String email) {
        super("Ya existe un usuario con el email " + email);
    }
}
