package com.diseno.calidad.repository;

import com.diseno.calidad.model.User;

import java.util.Optional;

/**
 * Contrato de persistencia para la entidad {@link User}.
 * Abstrae el acceso a datos para permitir diferentes implementaciones
 * (en memoria, base de datos, etc.).
 */
public interface UserRepository {

    /**
     * Busca un usuario por su identificador único.
     *
     * @param userId identificador del usuario
     * @return {@link Optional} con el usuario si existe, vacío en caso contrario
     */
    Optional<User> findById(String userId);

    /**
     * Verifica si ya existe un usuario con el email dado.
     *
     * @param email correo electrónico a verificar
     * @return {@code true} si el email ya está registrado
     */
    boolean existsByEmail(String email);

    /**
     * Persiste un usuario en el almacenamiento.
     *
     * @param user usuario a guardar
     */
    void save(User user);
}
