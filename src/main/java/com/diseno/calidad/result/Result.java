package com.diseno.calidad.result;

import java.util.function.Function;

/**
 * Tipo suma {@code Result<T, E>} que representa el resultado de una operación
 * que puede ser exitosa ({@link Ok}) o fallida ({@link Err}).
 *
 * <p>Implementado con sealed interface de Java 17+ para garantizar que solo
 * existan dos variantes posibles y permitir pattern matching exhaustivo con
 * switch expressions.</p>
 *
 * @param <T> tipo del valor en caso de éxito
 * @param <E> tipo del error, debe extender {@link Throwable}
 */
public sealed interface Result<T, E extends Throwable> permits Result.Ok, Result.Err {

    /**
     * Variante de éxito que contiene el valor resultante.
     *
     * @param value valor exitoso
     * @param <T>   tipo del valor
     * @param <E>   tipo del error
     */
    record Ok<T, E extends Throwable>(T value) implements Result<T, E> {}

    /**
     * Variante de error que contiene la causa del fallo.
     *
     * @param error causa del fallo
     * @param <T>   tipo del valor
     * @param <E>   tipo del error
     */
    record Err<T, E extends Throwable>(E error) implements Result<T, E> {}

    /**
     * Fábrica para crear un resultado exitoso.
     *
     * @param value valor exitoso
     * @param <T>   tipo del valor
     * @param <E>   tipo del error
     * @return instancia {@link Ok} con el valor proporcionado
     */
    static <T, E extends Throwable> Result<T, E> ok(T value) {
        return new Ok<>(value);
    }

    /**
     * Fábrica para crear un resultado fallido.
     *
     * @param error causa del fallo
     * @param <T>   tipo del valor
     * @param <E>   tipo del error
     * @return instancia {@link Err} con el error proporcionado
     */
    static <T, E extends Throwable> Result<T, E> err(E error) {
        return new Err<>(error);
    }

    /**
     * Indica si el resultado es exitoso.
     *
     * @return {@code true} si es {@link Ok}, {@code false} si es {@link Err}
     */
    default boolean isOk() {
        return this instanceof Ok;
    }

    /**
     * Indica si el resultado es fallido.
     *
     * @return {@code true} si es {@link Err}, {@code false} si es {@link Ok}
     */
    default boolean isErr() {
        return this instanceof Err;
    }

    /**
     * Extrae el valor exitoso o lanza una {@link RuntimeException} si es error.
     *
     * @return valor contenido en {@link Ok}
     * @throws RuntimeException si el resultado es {@link Err}
     */
    @SuppressWarnings("unchecked")
    default T getOrThrow() {
        return switch (this) {
            case Ok ok -> (T) ok.value();
            case Err err -> throw new RuntimeException((Throwable) err.error());
        };
    }

    /**
     * Transforma el valor exitoso aplicando la función dada. Si es error,
     * propaga el error sin modificar.
     *
     * @param fn  función de transformación
     * @param <U> tipo del nuevo valor
     * @return nuevo {@code Result} con el valor transformado o el error original
     */
    @SuppressWarnings("unchecked")
    default <U> Result<U, E> map(Function<T, U> fn) {
        return switch (this) {
            case Ok ok -> Result.ok(fn.apply((T) ok.value()));
            case Err err -> Result.err((E) err.error());
        };
    }

    /**
     * Encadena una operación que retorna {@code Result}. Permite composición
     * monádica de operaciones que pueden fallar.
     *
     * @param fn  función que retorna un nuevo {@code Result}
     * @param <U> tipo del nuevo valor
     * @return resultado de aplicar la función o el error original
     */
    @SuppressWarnings("unchecked")
    default <U> Result<U, E> flatMap(Function<T, Result<U, E>> fn) {
        return switch (this) {
            case Ok ok -> fn.apply((T) ok.value());
            case Err err -> Result.err((E) err.error());
        };
    }
}
