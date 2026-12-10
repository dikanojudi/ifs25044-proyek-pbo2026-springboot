package org.delcom.ifs25044springbootcvlens.usecase;

import org.delcom.ifs25044springbootcvlens.domain.entity.User;
import org.delcom.ifs25044springbootcvlens.domain.exception.EntityNotFoundException;
import org.delcom.ifs25044springbootcvlens.domain.exception.ValidationException;
import org.delcom.ifs25044springbootcvlens.domain.repository.IPasswordHasher;
import org.delcom.ifs25044springbootcvlens.domain.repository.IUserRepository;
import java.util.List;

public class UserUseCase {

    private final IUserRepository userRepository;
    private final IPasswordHasher hasher;

    public UserUseCase(IUserRepository userRepository, IPasswordHasher hasher) {
        this.userRepository = userRepository;
        this.hasher = hasher;
    }

    public List<User> listUsers() {
        return userRepository.findAll();
    }

    public User getUser(Integer id) throws EntityNotFoundException {
        return userRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Pengguna", id));
    }

    /** newPassword kosong/null = password tidak diubah. */
    public User updateProfile(int userId, String fullName, String newPassword)
            throws ValidationException, EntityNotFoundException {
        String name = Texts.required(fullName, "Nama lengkap", 200);
        User user = getUser(userId);
        user.setFullName(name);
        if (newPassword != null && !newPassword.isEmpty()) {
            if (newPassword.length() < AuthUseCase.MIN_PASSWORD) {
                throw new ValidationException("Password minimal " + AuthUseCase.MIN_PASSWORD + " karakter");
            }
            user.setPasswordHash(hasher.hash(newPassword));
        }
        return userRepository.update(user);
    }

    public User updatePhoto(int userId, String photoPath) throws EntityNotFoundException {
        User user = getUser(userId);
        user.setPhotoPath(photoPath);
        return userRepository.update(user);
    }
}
