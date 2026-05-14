package com.diseno.calidad.exception;

/**
 * Excepción que indica un fallo en la capa de caché.
 * Usada en el flujo de degradación controlada de {@code ProductCatalogService}.
 */
public class CacheException extends RuntimeException {

    /**
     * Crea una excepción de caché con el mensaje dado.
     *
     * @param message descripción del error
     */
    public CacheException(String message) {
        super(message);
    }
}
