package org.delcom.ifs25044springbootcvlens.adapter.security;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class BCryptPasswordHasherTest {

    private final BCryptPasswordHasher hasher = new BCryptPasswordHasher();

    @Test
    void hashesWithSaltAndVerifies() {
        String h1 = hasher.hash("rahasia123");
        String h2 = hasher.hash("rahasia123");
        assertThat(h1).startsWith("$2").hasSize(60).isNotEqualTo(h2); // salt acak
        assertThat(hasher.matches("rahasia123", h1)).isTrue();
        assertThat(hasher.matches("salah", h1)).isFalse();
    }
}
