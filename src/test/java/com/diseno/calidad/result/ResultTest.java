package com.diseno.calidad.result;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

/**
 * Pruebas unitarias para la sealed interface {@link Result}.
 * Cubre todas las operaciones: isOk, isErr, getOrThrow, map y flatMap.
 */
class ResultTest {

    @Nested
    @DisplayName("Creación y verificación de estado")
    class EstadoTests {

        @Test
        @DisplayName("ok() crea un resultado exitoso con isOk=true e isErr=false")
        void okCreaResultadoExitoso() {
            Result<String, RuntimeException> result = Result.ok("valor");

            assertThat(result.isOk()).isTrue();
            assertThat(result.isErr()).isFalse();
        }

        @Test
        @DisplayName("err() crea un resultado fallido con isErr=true e isOk=false")
        void errCreaResultadoFallido() {
            Result<String, RuntimeException> result = Result.err(new RuntimeException("fallo"));

            assertThat(result.isErr()).isTrue();
            assertThat(result.isOk()).isFalse();
        }
    }

    @Nested
    @DisplayName("getOrThrow")
    class GetOrThrowTests {

        @Test
        @DisplayName("getOrThrow() retorna el valor cuando es Ok")
        void retornaValorCuandoOk() {
            Result<Integer, RuntimeException> result = Result.ok(42);

            assertThat(result.getOrThrow()).isEqualTo(42);
        }

        @Test
        @DisplayName("getOrThrow() lanza RuntimeException cuando es Err")
        void lanzaExcepcionCuandoErr() {
            Result<Integer, RuntimeException> result = Result.err(new RuntimeException("error test"));

            assertThatThrownBy(result::getOrThrow)
                    .isInstanceOf(RuntimeException.class)
                    .hasCauseInstanceOf(RuntimeException.class);
        }
    }

    @Nested
    @DisplayName("map")
    class MapTests {

        @Test
        @DisplayName("map() transforma el valor cuando es Ok")
        void transformaValorCuandoOk() {
            Result<String, RuntimeException> result = Result.ok("hola");

            Result<Integer, RuntimeException> mapped = result.map(String::length);

            assertThat(mapped.isOk()).isTrue();
            assertThat(mapped.getOrThrow()).isEqualTo(4);
        }

        @Test
        @DisplayName("map() propaga el error cuando es Err")
        void propagaErrorCuandoErr() {
            RuntimeException error = new RuntimeException("fallo original");
            Result<String, RuntimeException> result = Result.err(error);

            Result<Integer, RuntimeException> mapped = result.map(String::length);

            assertThat(mapped.isErr()).isTrue();
            assertThatThrownBy(mapped::getOrThrow)
                    .isInstanceOf(RuntimeException.class);
        }
    }

    @Nested
    @DisplayName("flatMap")
    class FlatMapTests {

        @Test
        @DisplayName("flatMap() encadena operación exitosa cuando es Ok")
        void encadenaOperacionExitosa() {
            Result<String, RuntimeException> result = Result.ok("42");

            Result<Integer, RuntimeException> flatMapped = result.flatMap(
                    s -> Result.ok(Integer.parseInt(s))
            );

            assertThat(flatMapped.isOk()).isTrue();
            assertThat(flatMapped.getOrThrow()).isEqualTo(42);
        }

        @Test
        @DisplayName("flatMap() propaga error de la función encadenada")
        void propagaErrorDeFuncionEncadenada() {
            Result<String, RuntimeException> result = Result.ok("no-es-numero");

            Result<Integer, RuntimeException> flatMapped = result.flatMap(
                    s -> Result.err(new RuntimeException("Formato inválido: " + s))
            );

            assertThat(flatMapped.isErr()).isTrue();
        }

        @Test
        @DisplayName("flatMap() propaga error original cuando es Err")
        void propagaErrorOriginalCuandoErr() {
            RuntimeException error = new RuntimeException("error previo");
            Result<String, RuntimeException> result = Result.err(error);

            Result<Integer, RuntimeException> flatMapped = result.flatMap(
                    s -> Result.ok(Integer.parseInt(s))
            );

            assertThat(flatMapped.isErr()).isTrue();
        }
    }
}
