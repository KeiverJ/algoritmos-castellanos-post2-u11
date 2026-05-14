package com.diseno.calidad.service;

import com.diseno.calidad.catalog.ProductCache;
import com.diseno.calidad.catalog.ProductDatabase;
import com.diseno.calidad.catalog.StaticCatalog;
import com.diseno.calidad.exception.CacheException;
import com.diseno.calidad.exception.DatabaseException;
import com.diseno.calidad.model.Product;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Pruebas unitarias para {@link ProductCatalogService}.
 * Cubre los tres caminos de degradación controlada.
 */
@ExtendWith(MockitoExtension.class)
class ProductCatalogServiceTest {

    private static final List<Product> DB_PRODUCTS = List.of(
            new Product("p1", "Laptop", 999.0),
            new Product("p2", "Mouse", 29.0)
    );

    private static final List<Product> CACHED_PRODUCTS = List.of(
            new Product("p1", "Laptop", 999.0)
    );

    private static final List<Product> STATIC_PRODUCTS = List.of(
            new Product("p99", "Producto genérico", 0.0)
    );

    @Mock
    private ProductDatabase primaryDb;

    @Mock
    private ProductCache cache;

    @Mock
    private StaticCatalog fallback;

    private ProductCatalogService service;

    @BeforeEach
    void setUp() {
        service = new ProductCatalogService(primaryDb, cache, fallback);
    }

    @Nested
    @DisplayName("Nivel 1: Base de datos primaria")
    class Nivel1Tests {

        @Test
        @DisplayName("Retorna productos de la DB primaria cuando está disponible")
        void retornaProductosDePrimaria() {
            when(primaryDb.findByCategory("electronics")).thenReturn(DB_PRODUCTS);

            List<Product> result = service.listProducts("electronics");

            assertThat(result).isEqualTo(DB_PRODUCTS);
            verify(primaryDb).findByCategory("electronics");
            verifyNoInteractions(cache, fallback);
        }
    }

    @Nested
    @DisplayName("Nivel 2: Caché (fallback)")
    class Nivel2Tests {

        @Test
        @DisplayName("Usa caché cuando la DB primaria falla")
        void usaCacheCuandoPrimariaFalla() {
            when(primaryDb.findByCategory("electronics"))
                    .thenThrow(new DatabaseException("Connection timeout"));
            when(cache.get("electronics")).thenReturn(CACHED_PRODUCTS);

            List<Product> result = service.listProducts("electronics");

            assertThat(result).hasSize(1);
            assertThat(result.get(0).id()).isEqualTo("p1");
            verify(primaryDb).findByCategory("electronics");
            verify(cache).get("electronics");
            verifyNoInteractions(fallback);
        }
    }

    @Nested
    @DisplayName("Nivel 3: Catálogo estático (fail-safe)")
    class Nivel3Tests {

        @Test
        @DisplayName("Usa catálogo estático cuando DB y caché fallan")
        void usaEstaticoCuandoAmbosNivelesFallan() {
            when(primaryDb.findByCategory(any()))
                    .thenThrow(new DatabaseException("Down"));
            when(cache.get(any()))
                    .thenThrow(new CacheException("Redis down"));
            when(fallback.getProducts("electronics")).thenReturn(STATIC_PRODUCTS);

            List<Product> result = service.listProducts("electronics");

            assertThat(result).isEqualTo(STATIC_PRODUCTS);
            verify(fallback).getProducts("electronics");
        }

        @Test
        @DisplayName("Usa catálogo estático cuando DB falla y caché está vacío")
        void usaEstaticoCuandoCacheVacio() {
            when(primaryDb.findByCategory("electronics"))
                    .thenThrow(new DatabaseException("DB timeout"));
            when(cache.get("electronics")).thenReturn(Collections.emptyList());
            when(fallback.getProducts("electronics")).thenReturn(STATIC_PRODUCTS);

            List<Product> result = service.listProducts("electronics");

            assertThat(result).isEqualTo(STATIC_PRODUCTS);
            verify(cache).get("electronics");
            verify(fallback).getProducts("electronics");
        }

        @Test
        @DisplayName("Usa catálogo estático cuando DB falla y caché retorna null")
        void usaEstaticoCuandoCacheRetornaNull() {
            when(primaryDb.findByCategory("electronics"))
                    .thenThrow(new DatabaseException("DB error"));
            when(cache.get("electronics")).thenReturn(null);
            when(fallback.getProducts("electronics")).thenReturn(STATIC_PRODUCTS);

            List<Product> result = service.listProducts("electronics");

            assertThat(result).isEqualTo(STATIC_PRODUCTS);
        }
    }

    @Nested
    @DisplayName("Constructor")
    class ConstructorTests {

        @Test
        @DisplayName("Lanza NullPointerException si primaryDb es null")
        void lanzaExcepcionSiDbNull() {
            assertThatThrownBy(() -> new ProductCatalogService(null, cache, fallback))
                    .isInstanceOf(NullPointerException.class);
        }

        @Test
        @DisplayName("Lanza NullPointerException si cache es null")
        void lanzaExcepcionSiCacheNull() {
            assertThatThrownBy(() -> new ProductCatalogService(primaryDb, null, fallback))
                    .isInstanceOf(NullPointerException.class);
        }

        @Test
        @DisplayName("Lanza NullPointerException si fallback es null")
        void lanzaExcepcionSiFallbackNull() {
            assertThatThrownBy(() -> new ProductCatalogService(primaryDb, cache, null))
                    .isInstanceOf(NullPointerException.class);
        }
    }
}
