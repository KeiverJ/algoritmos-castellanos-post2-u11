package com.diseno.calidad.exception;

/**
 * Excepción de dominio para errores relacionados con operaciones de usuario.
 * Se utiliza como tipo {@code E} en {@code Result<User, UserException>}.
 */
public class UserException extends Exception {

    /**
     * Crea una excepción de usuario con el mensaje dado.
     *
     * @param message descripción del error
     */
    public UserException(String message) {
        super(message);
    }
}
