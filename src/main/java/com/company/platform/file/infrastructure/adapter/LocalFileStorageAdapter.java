package com.company.platform.file.infrastructure.adapter;

import com.company.platform.file.application.port.StorageProviderPort;
import com.company.platform.file.domain.model.StorageProvider;
import com.company.platform.shared.exception.BusinessRuleException;
import com.company.platform.shared.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

@Component
@ConditionalOnProperty(name = "app.storage.provider", havingValue = "LOCAL", matchIfMissing = true)
public class LocalFileStorageAdapter implements StorageProviderPort {

    private final Path rootDir;

    public LocalFileStorageAdapter(@Value("${app.storage.local-dir:./storage/uploads}") String localDir) {
        this.rootDir = Path.of(localDir).toAbsolutePath().normalize();
        try {
            Files.createDirectories(this.rootDir);
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to initialize local storage directory: " + this.rootDir, ex);
        }
    }

    @Override
    public StorageProvider provider() {
        return StorageProvider.LOCAL;
    }

    @Override
    public String bucketName() {
        return "local-disk";
    }

    @Override
    public void store(String storageKey, InputStream data, long sizeBytes, String contentType) {
        Path target = resolveSafe(storageKey);
        try {
            Files.createDirectories(target.getParent());
            Files.copy(data, target, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to store file on local disk", ex);
        }
    }

    @Override
    public byte[] load(String storageKey) {
        Path target = resolveSafe(storageKey);
        if (!Files.exists(target)) {
            throw new ResourceNotFoundException("StoredFile", storageKey);
        }
        try {
            return Files.readAllBytes(target);
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to read file from local disk", ex);
        }
    }

    @Override
    public void delete(String storageKey) {
        Path target = resolveSafe(storageKey);
        try {
            Files.deleteIfExists(target);
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to delete file from local disk", ex);
        }
    }

    private Path resolveSafe(String storageKey) {
        Path resolved = rootDir.resolve(storageKey).normalize();
        if (!resolved.startsWith(rootDir)) {
            throw new BusinessRuleException("INVALID_STORAGE_KEY", "Path traversal attempt rejected");
        }
        return resolved;
    }
}
