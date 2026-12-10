package org.delcom.ifs25044springbootcvlens.usecase;

import org.delcom.ifs25044springbootcvlens.domain.entity.Role;
import org.delcom.ifs25044springbootcvlens.domain.entity.User;
import org.delcom.ifs25044springbootcvlens.domain.exception.ValidationException;
import org.delcom.ifs25044springbootcvlens.domain.repository.IPasswordHasher;
import org.delcom.ifs25044springbootcvlens.domain.repository.IUserRepository;

/** Registrasi, login, dan seed admin. Tidak mengenal UI. */
public class AuthUseCase {

    static final int MIN_PASSWORD = 8;

    private final IUserRepository userRepository;
    private final IPasswordHasher hasher;

    public AuthUseCase(IUserRepository userRepository, IPasswordHasher hasher) {
        this.userRepository = userRepository;
        this.hasher = hasher;
    }

    public User register(String username, String password, String fullName) throws ValidationException {
        String uname = Texts.required(username, "Username", 100).toLowerCase();
        String name = Texts.required(fullName, "Nama lengkap", 200);
        if (uname.length() < 3) {
            throw new ValidationException("Username minimal 3 karakter");
        }
        if (password == null || password.length() < MIN_PASSWORD) {
            throw new ValidationException("Password minimal " + MIN_PASSWORD + " karakter");
        }
        if (userRepository.findByUsername(uname).isPresent()) {
            throw new ValidationException("Username sudah digunakan");
        }
        return userRepository.add(new User(null, uname, hasher.hash(password), name, Role.USER, null));
    }

    public User login(String username, String password) throws ValidationException {
        String uname = Texts.required(username, "Username", 100).toLowerCase();
        if (password == null || password.isEmpty()) {
            throw new ValidationException("Password wajib diisi");
        }
        return userRepository.findByUsername(uname)
                .filter(u -> hasher.matches(password, u.getPasswordHash()))
                .orElseThrow(() -> new ValidationException("Username atau password salah"));
    }

    /** Membuat admin dari ROOT_* bila belum ada; bila sudah ada dikembalikan apa adanya. */
    public User ensureRootAdmin(String username, String password) {
        String uname = username.trim().toLowerCase();
        return userRepository.findByUsername(uname).orElseGet(() ->
                userRepository.add(new User(null, uname, hasher.hash(password),
                        "Administrator", Role.ADMIN, null)));
    }
}
