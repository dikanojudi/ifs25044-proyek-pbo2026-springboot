package org.delcom.ifs25044springbootcvlens.adapter.storage;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.delcom.ifs25044springbootcvlens.domain.exception.DomainException;
import org.delcom.ifs25044springbootcvlens.domain.exception.ValidationException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class FileStorageTest {

    @Test
    void storesFileWithUuidNameAndLowercaseExtension(@TempDir Path dir) throws Exception {
        FileStorage storage = new FileStorage(dir.resolve("uploads").toString());
        String name = storage.store("Foto Saya.PNG", new byte[]{1, 2, 3});

        assertThat(name).matches("[0-9a-f-]{36}\\.png");
        assertThat(Files.readAllBytes(storage.root().resolve(name))).containsExactly(1, 2, 3);
        assertThat(storage.root()).isEqualTo(dir.resolve("uploads").toAbsolutePath().normalize());
    }

    @Test
    void rejectsInvalidInput(@TempDir Path dir) {
        FileStorage storage = new FileStorage(dir.toString());
        assertThatThrownBy(() -> storage.store("a.png", null)).isInstanceOf(ValidationException.class);
        assertThatThrownBy(() -> storage.store("a.png", new byte[0])).isInstanceOf(ValidationException.class);
        assertThatThrownBy(() -> storage.store(null, new byte[]{1})).hasMessageContaining("Format file");
        assertThatThrownBy(() -> storage.store("tanpa-ekstensi", new byte[]{1})).hasMessageContaining("Format file");
        assertThatThrownBy(() -> storage.store("virus.exe", new byte[]{1})).hasMessageContaining("Format file");
    }

    @Test
    void wrapsIoErrors(@TempDir Path dir) throws Exception {
        Path notADirectory = Files.writeString(dir.resolve("file.txt"), "x");
        FileStorage storage = new FileStorage(notADirectory.toString());
        assertThatThrownBy(() -> storage.store("a.png", new byte[]{1}))
                .isInstanceOf(DomainException.class).hasMessageContaining("Gagal menyimpan");
    }
}
