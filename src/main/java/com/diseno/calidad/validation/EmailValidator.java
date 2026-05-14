package com.diseno.calidad.validation;

/**
 * Contrato para validación de direcciones de correo electrónico.
 */
public interface EmailValidator {

    /**
     * Determina si el email proporcionado es válido.
     *
     * @param email dirección de correo a validar
     * @return {@code true} si el formato es válido
     */
    boolean isValid(String email);
}
