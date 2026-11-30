package com.pranith.cardcraft.storage;

import com.pranith.cardcraft.exception.ApiExceptions.StorageException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;
import java.util.UUID;

/**
 * Stores images on local disk and serves them from /uploads/**.
 * Default for development; active when app.storage.provider=local (or unset).
 */
@Service
@ConditionalOnProperty(name = "app.storage.provider", havingValue = "local", matchIfMissing = true)
public class LocalStorageService implements StorageService {

    private static final Map<String, String> EXTENSIONS = Map.of(
            "image/png", ".png",
            "image/jpeg", ".jpg",
            "image/webp", ".webp");

    private final Path directory;
    private final String publicApiUrl;

    public LocalStorageService(@Value("${app.storage.local-dir}") String localDir,
                               @Value("${app.public-api-url}") String publicApiUrl) {
        this.directory = Paths.get(localDir).toAbsolutePath().normalize();
        this.publicApiUrl = publicApiUrl;
    }

    @Override
    public String storeImage(MultipartFile file) {
        // The file name is generated here; the client-supplied name is never used (no path traversal).
        String extension = EXTENSIONS.getOrDefault(file.getContentType(), ".img");
        String filename = UUID.randomUUID() + extension;
        try {
            Files.createDirectories(directory);
            Files.write(directory.resolve(filename), file.getBytes());
        } catch (IOException ex) {
            throw new StorageException("Local file write failed", ex);
        }
        return publicApiUrl + "/uploads/" + filename;
    }

    public Path getDirectory() {
        return directory;
    }
}
