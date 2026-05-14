package com.diseno.calidad.catalog;

import com.diseno.calidad.model.Product;

import java.util.List;

/**
 * Contrato de acceso a la caché de productos (ej. Redis).
 */
public interface ProductCache {

    /**
     * Obtiene los productos cacheados para una categoría.
     *
     * @param category categoría a consultar
     * @return lista de productos cacheados, puede ser {@code null} o vacía
     */
    List<Product> get(String category);
}
