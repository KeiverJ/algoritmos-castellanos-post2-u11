package com.diseno.calidad.model;

/**
 * Registro inmutable que representa un producto del catálogo.
 *
 * @param id    identificador único del producto
 * @param name  nombre del producto
 * @param price precio del producto
 */
public record Product(String id, String name, double price) {}
