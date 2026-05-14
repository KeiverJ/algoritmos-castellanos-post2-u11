package com.diseno.calidad.catalog;

import com.diseno.calidad.model.Product;

import java.util.List;

/**
 * Contrato de acceso a la base de datos primaria de productos.
 */
public interface ProductDatabase {

    /**
     * Busca productos por categoría en la base de datos primaria.
     *
     * @param category categoría a consultar
     * @return lista de productos encontrados
     */
    List<Product> findByCategory(String category);
}
