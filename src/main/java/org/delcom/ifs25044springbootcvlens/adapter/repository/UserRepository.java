package org.delcom.ifs25044springbootcvlens.adapter.repository;

import org.delcom.ifs25044springbootcvlens.domain.entity.User;
import org.delcom.ifs25044springbootcvlens.domain.repository.IUserRepository;
import java.util.Optional;

/** Implementasi in-memory IUserRepository (untuk unit test). */
public class UserRepository extends InMemoryRepository<User> implements IUserRepository {

    @Override
    protected void assignId(User entity, int id) {
        entity.setId(id);
    }

    @Override
    public Optional<User> findByUsername(String username) {
        return store.values().stream().filter(u -> u.getUsername().equalsIgnoreCase(username)).findFirst();
    }

    @Override
    public User update(User user) {
        store.put(user.getId(), user);
        return user;
    }
}
