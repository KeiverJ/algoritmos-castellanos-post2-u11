package com.diseno.calidad.exception;

/**
 * Excepción que indica un fallo en la base de datos primaria.
 * Usada en el flujo de degradación controlada de {@code ProductCatalogService}.
 */
public class DatabaseException extends RuntimeException {

    /**
     * Crea una excepción de base de datos con el mensaje dado.
     *
     * @param message descripción del error
     */
    public DatabaseException(String message) {
        super(message);
    }
}
