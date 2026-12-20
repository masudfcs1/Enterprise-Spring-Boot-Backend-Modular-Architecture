package com.company.platform.file.application.port;

import com.company.platform.file.domain.model.StorageProvider;

import java.io.InputStream;

public interface StorageProviderPort {

    StorageProvider provider();

    String bucketName();

    void store(String storageKey, InputStream data, long sizeBytes, String contentType);

    byte[] load(String storageKey);

    void delete(String storageKey);
}
