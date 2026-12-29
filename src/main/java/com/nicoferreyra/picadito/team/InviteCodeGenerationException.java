package com.nicoferreyra.picadito.team;

public class InviteCodeGenerationException extends RuntimeException {
    public InviteCodeGenerationException() {
        super("No se pudo generar un codigo de invitacion unico");
    }
}
