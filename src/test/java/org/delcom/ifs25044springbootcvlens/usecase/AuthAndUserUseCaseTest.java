package org.delcom.ifs25044springbootcvlens.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.delcom.ifs25044springbootcvlens.adapter.repository.UserRepository;
import org.delcom.ifs25044springbootcvlens.domain.entity.Role;
import org.delcom.ifs25044springbootcvlens.domain.entity.User;
import org.delcom.ifs25044springbootcvlens.domain.exception.EntityNotFoundException;
import org.delcom.ifs25044springbootcvlens.domain.exception.ValidationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class AuthAndUserUseCaseTest {

    private UserRepository users;
    private AuthUseCase auth;
    private UserUseCase userUseCase;

    @BeforeEach
    void setUp() {
        users = new UserRepository();
        auth = new AuthUseCase(users, new FakeHasher());
        userUseCase = new UserUseCase(users, new FakeHasher());
    }

    @Test
    void textsValidation() throws Exception {
        assertThat(Texts.required("  abc ", "X", 5)).isEqualTo("abc");
        assertThatThrownBy(() -> Texts.required(null, "X", 5)).hasMessage("X wajib diisi");
        assertThatThrownBy(() -> Texts.required("  ", "X", 5)).isInstanceOf(ValidationException.class);
        assertThatThrownBy(() -> Texts.required("abcdef", "X", 5)).hasMessage("X maksimal 5 karakter");
        assertThat(Texts.optional(null, "X", 5)).isEmpty();
        assertThat(Texts.optional(" a ", "X", 5)).isEqualTo("a");
        assertThatThrownBy(() -> Texts.optional("abcdef", "X", 5)).isInstanceOf(ValidationException.class);
    }

    @Test
    void registerCreatesUserWithHashedPassword() throws Exception {
        User u = auth.register("  Budi ", "rahasia123", " Budi Santoso ");
        assertThat(u.getId()).isNotNull();
        assertThat(u.getUsername()).isEqualTo("budi");
        assertThat(u.getFullName()).isEqualTo("Budi Santoso");
        assertThat(u.getRole()).isEqualTo(Role.USER);
        assertThat(u.getPasswordHash()).isEqualTo("#rahasia123");
    }

    @Test
    void registerRejectsInvalidInput() {
        assertThatThrownBy(() -> auth.register(" ", "rahasia123", "Nama")).hasMessageContaining("Username wajib");
        assertThatThrownBy(() -> auth.register("budi", "rahasia123", " ")).hasMessageContaining("Nama lengkap wajib");
        assertThatThrownBy(() -> auth.register("bu", "rahasia123", "Nama")).hasMessageContaining("minimal 3");
        assertThatThrownBy(() -> auth.register("budi", null, "Nama")).hasMessageContaining("Password minimal 8");
        assertThatThrownBy(() -> auth.register("budi", "1234567", "Nama")).hasMessageContaining("Password minimal 8");
    }

    @Test
    void registerRejectsDuplicateUsername() throws Exception {
        auth.register("budi", "rahasia123", "Budi");
        assertThatThrownBy(() -> auth.register("BUDI", "rahasia123", "Lain"))
                .hasMessage("Username sudah digunakan");
    }

    @Test
    void loginSucceedsOnlyWithCorrectCredentials() throws Exception {
        User registered = auth.register("budi", "rahasia123", "Budi");
        assertThat(auth.login(" BUDI ", "rahasia123")).isSameAs(registered);
        assertThatThrownBy(() -> auth.login(" ", "x")).hasMessageContaining("Username wajib");
        assertThatThrownBy(() -> auth.login("budi", null)).hasMessage("Password wajib diisi");
        assertThatThrownBy(() -> auth.login("budi", "")).hasMessage("Password wajib diisi");
        assertThatThrownBy(() -> auth.login("budi", "salah")).hasMessage("Username atau password salah");
        assertThatThrownBy(() -> auth.login("tidakada", "rahasia123")).hasMessage("Username atau password salah");
    }

    @Test
    void ensureRootAdminIsIdempotent() {
        User first = auth.ensureRootAdmin(" Admin ", "root-pass");
        User second = auth.ensureRootAdmin("admin", "lain");
        assertThat(first.getRole()).isEqualTo(Role.ADMIN);
        assertThat(first.getUsername()).isEqualTo("admin");
        assertThat(second).isSameAs(first);
        assertThat(users.findAll()).hasSize(1);
    }

    @Test
    void userUseCaseReadsAndUpdates() throws Exception {
        User u = auth.register("budi", "rahasia123", "Budi");
        assertThat(userUseCase.listUsers()).containsExactly(u);
        assertThat(userUseCase.getUser(u.getId())).isSameAs(u);
        assertThatThrownBy(() -> userUseCase.getUser(99)).isInstanceOf(EntityNotFoundException.class);

        userUseCase.updateProfile(u.getId(), " Budi Baru ", null);
        assertThat(u.getFullName()).isEqualTo("Budi Baru");
        assertThat(u.getPasswordHash()).isEqualTo("#rahasia123");
        userUseCase.updateProfile(u.getId(), "Budi Baru", "");
        assertThat(u.getPasswordHash()).isEqualTo("#rahasia123");
        userUseCase.updateProfile(u.getId(), "Budi Baru", "passwordbaru");
        assertThat(u.getPasswordHash()).isEqualTo("#passwordbaru");

        assertThatThrownBy(() -> userUseCase.updateProfile(u.getId(), " ", null))
                .hasMessageContaining("Nama lengkap wajib");
        assertThatThrownBy(() -> userUseCase.updateProfile(u.getId(), "Budi", "pendek"))
                .hasMessageContaining("Password minimal 8");
        assertThatThrownBy(() -> userUseCase.updateProfile(99, "Budi", null))
                .isInstanceOf(EntityNotFoundException.class);

        userUseCase.updatePhoto(u.getId(), "foto.png");
        assertThat(u.getPhotoPath()).isEqualTo("foto.png");
        assertThatThrownBy(() -> userUseCase.updatePhoto(99, "x.png")).isInstanceOf(EntityNotFoundException.class);
    }
}
