package com.diseno.calidad.service;

import com.diseno.calidad.catalog.ProductCache;
import com.diseno.calidad.catalog.ProductDatabase;
import com.diseno.calidad.catalog.StaticCatalog;
import com.diseno.calidad.exception.CacheException;
import com.diseno.calidad.exception.DatabaseException;
import com.diseno.calidad.model.Product;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Objects;

/**
 * Servicio de catálogo de productos con degradación controlada (graceful degradation).
 *
 * <p>Implementa una cadena de fallback con tres niveles:</p>
 * <ol>
 *   <li><strong>Nivel 1:</strong> base de datos primaria</li>
 *   <li><strong>Nivel 2:</strong> caché (ej. Redis)</li>
 *   <li><strong>Nivel 3:</strong> catálogo estático de emergencia (fail-safe)</li>
 * </ol>
 *
 * <p>Cada nivel de fallback registra un WARNING en el log para trazabilidad.</p>
 */
public class ProductCatalogService {

    private final ProductDatabase primaryDb;
    private final ProductCache cache;
    private final StaticCatalog fallback;
    private final Logger log = LoggerFactory.getLogger(getClass());

    /**
     * Crea una instancia del servicio con sus tres fuentes de datos inyectadas.
     *
     * @param primaryDb base de datos primaria, no nula
     * @param cache     caché de productos, no nula
     * @param fallback  catálogo estático de emergencia, no nulo
     * @throws NullPointerException si alguna dependencia es {@code null}
     */
    public ProductCatalogService(ProductDatabase primaryDb, ProductCache cache, StaticCatalog fallback) {
        this.primaryDb = Objects.requireNonNull(primaryDb, "primaryDb no puede ser null");
        this.cache = Objects.requireNonNull(cache, "cache no puede ser null");
        this.fallback = Objects.requireNonNull(fallback, "fallback no puede ser null");
    }

    /**
     * Lista los productos de una categoría con degradación controlada.
     *
     * <p>Intenta obtener datos de la fuente más fiable (DB primaria) y,
     * si falla, degrada progresivamente hacia fuentes menos actualizadas
     * pero más disponibles.</p>
     *
     * @param category categoría de productos a consultar
     * @return lista de productos obtenida de la fuente disponible de mayor prioridad
     */
    public List<Product> listProducts(String category) {
        // Nivel 1: base de datos primaria
        try {
            return primaryDb.findByCategory(category);
        } catch (DatabaseException e) {
            log.warn("DB primaria no disponible, usando caché. Motivo: {}", e.getMessage());
        }

        // Nivel 2: caché
        try {
            List<Product> cached = cache.get(category);
            if (cached != null && !cached.isEmpty()) {
                return cached;
            }
            log.warn("Caché vacío para categoría: {}", category);
        } catch (CacheException e) {
            log.warn("Caché no disponible. Motivo: {}", e.getMessage());
        }

        // Nivel 3: catálogo estático (fail-safe)
        log.warn("Usando catálogo estático de emergencia para categoría: {}", category);
        return fallback.getProducts(category);
    }
}
