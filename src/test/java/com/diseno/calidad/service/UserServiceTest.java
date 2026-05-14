package com.diseno.calidad.service;

import com.diseno.calidad.exception.UserException;
import com.diseno.calidad.model.User;
import com.diseno.calidad.repository.UserRepository;
import com.diseno.calidad.result.Result;
import com.diseno.calidad.validation.EmailValidator;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Pruebas unitarias para {@link UserService}.
 * Cubre casos de éxito y fracaso para findById y register.
 */
@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository repository;

    @Mock
    private EmailValidator emailValidator;

    private UserService service;

    @BeforeEach
    void setUp() {
        service = new UserService(repository, emailValidator);
    }

    @Nested
    @DisplayName("findById")
    class FindByIdTests {

        @Test
        @DisplayName("Retorna Ok con usuario cuando el ID existe")
        void retornaOkCuandoUsuarioExiste() {
            User user = new User("u1", "keiver@test.com", "Keiver");
            when(repository.findById("u1")).thenReturn(Optional.of(user));

            Result<User, UserException> result = service.findById("u1");

            assertThat(result.isOk()).isTrue();
            assertThat(result.getOrThrow()).isEqualTo(user);
            verify(repository).findById("u1");
        }

        @Test
        @DisplayName("Retorna Err cuando el ID es null")
        void retornaErrCuandoIdNull() {
            Result<User, UserException> result = service.findById(null);

            assertThat(result.isErr()).isTrue();
            verifyNoInteractions(repository);
        }

        @Test
        @DisplayName("Retorna Err cuando el ID está en blanco")
        void retornaErrCuandoIdBlanco() {
            Result<User, UserException> result = service.findById("   ");

            assertThat(result.isErr()).isTrue();
            verifyNoInteractions(repository);
        }

        @Test
        @DisplayName("Retorna Err cuando el usuario no existe")
        void retornaErrCuandoUsuarioNoExiste() {
            when(repository.findById("inexistente")).thenReturn(Optional.empty());

            Result<User, UserException> result = service.findById("inexistente");

            assertThat(result.isErr()).isTrue();
        }
    }

    @Nested
    @DisplayName("register")
    class RegisterTests {

        @Test
        @DisplayName("Retorna Ok con usuario creado cuando datos son válidos")
        void retornaOkCuandoRegistroExitoso() {
            when(emailValidator.isValid("nuevo@test.com")).thenReturn(true);
            when(repository.existsByEmail("nuevo@test.com")).thenReturn(false);

            Result<User, UserException> result = service.register("nuevo@test.com", "Nuevo Usuario");

            assertThat(result.isOk()).isTrue();
            User user = result.getOrThrow();
            assertThat(user.email()).isEqualTo("nuevo@test.com");
            assertThat(user.name()).isEqualTo("Nuevo Usuario");
            assertThat(user.id()).isNotBlank();
            verify(repository).save(any(User.class));
        }

        @Test
        @DisplayName("Retorna Err cuando el email es inválido")
        void retornaErrCuandoEmailInvalido() {
            when(emailValidator.isValid("no-es-email")).thenReturn(false);

            Result<User, UserException> result = service.register("no-es-email", "Test");

            assertThat(result.isErr()).isTrue();
            verify(repository, never()).save(any());
        }

        @Test
        @DisplayName("Retorna Err cuando el email ya está registrado")
        void retornaErrCuandoEmailYaRegistrado() {
            when(emailValidator.isValid("existente@test.com")).thenReturn(true);
            when(repository.existsByEmail("existente@test.com")).thenReturn(true);

            Result<User, UserException> result = service.register("existente@test.com", "Duplicado");

            assertThat(result.isErr()).isTrue();
            verify(repository, never()).save(any());
        }
    }

    @Nested
    @DisplayName("Constructor")
    class ConstructorTests {

        @Test
        @DisplayName("Lanza NullPointerException si repository es null")
        void lanzaExcepcionSiRepositoryNull() {
            assertThatThrownBy(() -> new UserService(null, emailValidator))
                    .isInstanceOf(NullPointerException.class);
        }

        @Test
        @DisplayName("Lanza NullPointerException si emailValidator es null")
        void lanzaExcepcionSiValidatorNull() {
            assertThatThrownBy(() -> new UserService(repository, null))
                    .isInstanceOf(NullPointerException.class);
        }
    }
}
