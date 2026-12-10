package org.delcom.ifs25044springbootcvlens.adapter.storage;

import org.delcom.ifs25044springbootcvlens.domain.exception.DomainException;
import org.delcom.ifs25044springbootcvlens.domain.exception.ValidationException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

/** Menyimpan upload ke UPLOAD_DIR dengan nama UUID. Mengembalikan nama file (path relatif). */
public class FileStorage {

    private static final Set<String> ALLOWED = Set.of("png", "jpg", "jpeg", "gif", "webp");

    private final Path root;

    public FileStorage(String uploadDir) {
        this.root = Path.of(uploadDir).toAbsolutePath().normalize();
    }

    public Path root() {
        return root;
    }

    public String store(String originalName, byte[] data) throws DomainException {
        if (data == null || data.length == 0) {
            throw new ValidationException("File kosong");
        }
        String name = UUID.randomUUID() + "." + extensionOf(originalName);
        try {
            Files.createDirectories(root);
            Files.write(root.resolve(name), data);
        } catch (IOException e) {
            throw new DomainException("Gagal menyimpan file", e);
        }
        return name;
    }

    private static String extensionOf(String originalName) throws ValidationException {
        String name = originalName == null ? "" : originalName;
        int dot = name.lastIndexOf('.');
        String ext = dot < 0 ? "" : name.substring(dot + 1).toLowerCase(Locale.ROOT);
        if (!ALLOWED.contains(ext)) {
            throw new ValidationException("Format file tidak didukung (gunakan PNG, JPG, GIF, atau WEBP)");
        }
        return ext;
    }
}
