package org.delcom.ifs25044springbootcvlens.domain.repository;

import org.delcom.ifs25044springbootcvlens.domain.entity.User;
import java.util.Optional;

public interface IUserRepository extends IRepository<User, Integer> {
    Optional<User> findByUsername(String username);

    User update(User user);
}
