package com.diseno.calidad.model;

/**
 * Registro inmutable que representa un usuario del sistema.
 *
 * @param id    identificador único del usuario
 * @param email correo electrónico del usuario
 * @param name  nombre completo del usuario
 */
public record User(String id, String email, String name) {}
