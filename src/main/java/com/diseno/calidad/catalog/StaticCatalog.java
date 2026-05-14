package com.diseno.calidad.catalog;

import com.diseno.calidad.model.Product;

import java.util.List;

/**
 * Contrato de acceso al catálogo estático de emergencia.
 * Actúa como última línea de defensa (fail-safe) cuando las fuentes
 * dinámicas no están disponibles.
 */
public interface StaticCatalog {

    /**
     * Obtiene los productos estáticos para una categoría.
     *
     * @param category categoría a consultar
     * @return lista de productos de emergencia, nunca {@code null}
     */
    List<Product> getProducts(String category);
}
