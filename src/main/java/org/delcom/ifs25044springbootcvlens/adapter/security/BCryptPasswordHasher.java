package org.delcom.ifs25044springbootcvlens.adapter.security;

import org.delcom.ifs25044springbootcvlens.domain.repository.IPasswordHasher;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/** Hash password dengan BCrypt (salted dan adaptif). Jangan memakai SHA-256/MD5 untuk password. */
public class BCryptPasswordHasher implements IPasswordHasher {

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    @Override
    public String hash(String raw) {
        return encoder.encode(raw);
    }

    @Override
    public boolean matches(String raw, String hash) {
        return encoder.matches(raw, hash);
    }
}
