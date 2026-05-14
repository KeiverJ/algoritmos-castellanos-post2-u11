package com.diseno.calidad.service;

import com.diseno.calidad.exception.UserException;
import com.diseno.calidad.model.User;
import com.diseno.calidad.repository.UserRepository;
import com.diseno.calidad.result.Result;
import com.diseno.calidad.validation.EmailValidator;

import java.util.Objects;
import java.util.UUID;

/**
 * Servicio de dominio para operaciones de usuario.
 *
 * <p>Utiliza {@link Result}{@code <T, E>} en lugar de excepciones para
 * comunicar errores al llamador, haciendo explícito en la firma del método
 * que la operación puede fallar.</p>
 */
public class UserService {

    private final UserRepository repository;
    private final EmailValidator emailValidator;

    /**
     * Crea una instancia de {@code UserService} con sus dependencias inyectadas.
     *
     * @param repository     repositorio de usuarios, no nulo
     * @param emailValidator validador de correos, no nulo
     * @throws NullPointerException si alguna dependencia es {@code null}
     */
    public UserService(UserRepository repository, EmailValidator emailValidator) {
        this.repository = Objects.requireNonNull(repository, "repository no puede ser null");
        this.emailValidator = Objects.requireNonNull(emailValidator, "emailValidator no puede ser null");
    }

    /**
     * Busca un usuario por su identificador.
     *
     * <p>Retorna {@link Result.Err} si el ID es inválido o el usuario no existe,
     * sin lanzar excepciones para flujo de control.</p>
     *
     * @param userId identificador del usuario a buscar
     * @return {@code Result.Ok(User)} si se encuentra, {@code Result.Err(UserException)} en caso contrario
     */
    public Result<User, UserException> findById(String userId) {
        if (userId == null || userId.isBlank()) {
            return Result.err(new UserException("userId inválido: " + userId));
        }

        return repository.findById(userId)
                .map(Result::<User, UserException>ok)
                .orElse(Result.err(new UserException("Usuario no encontrado: " + userId)));
    }

    /**
     * Registra un nuevo usuario en el sistema.
     *
     * <p>Valida que el email tenga formato correcto y no esté previamente
     * registrado. Retorna {@link Result.Err} con la causa si alguna
     * validación falla.</p>
     *
     * @param email correo electrónico del nuevo usuario
     * @param name  nombre completo del nuevo usuario
     * @return {@code Result.Ok(User)} si el registro es exitoso, {@code Result.Err(UserException)} si falla
     */
    public Result<User, UserException> register(String email, String name) {
        if (!emailValidator.isValid(email)) {
            return Result.err(new UserException("Email inválido: " + email));
        }

        if (repository.existsByEmail(email)) {
            return Result.err(new UserException("Email ya registrado: " + email));
        }

        User user = new User(UUID.randomUUID().toString(), email, name);
        repository.save(user);
        return Result.ok(user);
    }
}
