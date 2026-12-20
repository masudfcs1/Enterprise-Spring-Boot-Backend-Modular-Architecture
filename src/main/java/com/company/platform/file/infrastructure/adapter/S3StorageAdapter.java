package com.company.platform.file.infrastructure.adapter;

import com.company.platform.file.application.port.StorageProviderPort;
import com.company.platform.file.domain.model.StorageProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.io.InputStream;

/**
 * AWS S3 integration-ready adapter activated when app.storage.provider=S3.
 * Wire software.amazon.awssdk:s3 S3Client when enabling S3 in staging/production.
 */
@Component
@ConditionalOnProperty(name = "app.storage.provider", havingValue = "S3")
public class S3StorageAdapter implements StorageProviderPort {

    private final String bucketName;

    public S3StorageAdapter(@Value("${app.storage.s3.bucket:}") String bucketName) {
        this.bucketName = bucketName;
    }

    @Override
    public StorageProvider provider() {
        return StorageProvider.S3;
    }

    @Override
    public String bucketName() {
        return bucketName;
    }

    @Override
    public void store(String storageKey, InputStream data, long sizeBytes, String contentType) {
        throw new UnsupportedOperationException("Add AWS SDK v2 S3Client dependency and credentials to activate S3 storage.");
    }

    @Override
    public byte[] load(String storageKey) {
        throw new UnsupportedOperationException("Add AWS SDK v2 S3Client dependency and credentials to activate S3 storage.");
    }

    @Override
    public void delete(String storageKey) {
        throw new UnsupportedOperationException("Add AWS SDK v2 S3Client dependency and credentials to activate S3 storage.");
    }
}
