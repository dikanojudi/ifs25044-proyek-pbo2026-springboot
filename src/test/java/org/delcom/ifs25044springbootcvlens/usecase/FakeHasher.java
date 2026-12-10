package org.delcom.ifs25044springbootcvlens.usecase;

import org.delcom.ifs25044springbootcvlens.domain.repository.IPasswordHasher;

/** Hasher sederhana untuk unit test use case (BCrypt diuji terpisah di adapter). */
class FakeHasher implements IPasswordHasher {
    @Override
    public String hash(String raw) {
        return "#" + raw;
    }

    @Override
    public boolean matches(String raw, String hash) {
        return hash(raw).equals(hash);
    }
}
