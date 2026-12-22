package com.nicoferreyra.picadito.auth;

public class UserNotFoundException extends RuntimeException {
    public UserNotFoundException() { super("Usuario no encontrado");
    }
}
