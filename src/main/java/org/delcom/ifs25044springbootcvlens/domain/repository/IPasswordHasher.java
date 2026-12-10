package org.delcom.ifs25044springbootcvlens.domain.repository;

/** Port hashing password (implementasi: BCrypt, ada di adapter/security). */
public interface IPasswordHasher {
    String hash(String raw);

    boolean matches(String raw, String hash);
}
