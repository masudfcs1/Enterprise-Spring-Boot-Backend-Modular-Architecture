package com.company.platform.unit;

import com.company.platform.file.infrastructure.adapter.LocalFileStorageAdapter;
import com.company.platform.shared.exception.BusinessRuleException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class LocalFileStorageAdapterTest {

    @TempDir
    Path tempDir;

    @Test
    void storesLoadsAndDeletesFile() {
        LocalFileStorageAdapter adapter = new LocalFileStorageAdapter(tempDir.toString());
        byte[] payload = "enterprise modular monolith".getBytes(StandardCharsets.UTF_8);

        adapter.store("org/demo/file.txt", new ByteArrayInputStream(payload), payload.length, "text/plain");
        assertThat(adapter.load("org/demo/file.txt")).isEqualTo(payload);

        adapter.delete("org/demo/file.txt");
    }

    @Test
    void rejectsPathTraversalAttempt() {
        LocalFileStorageAdapter adapter = new LocalFileStorageAdapter(tempDir.toString());
        assertThatThrownBy(() -> adapter.store("../../etc/passwd", new ByteArrayInputStream(new byte[]{1}), 1, "text/plain"))
                .isInstanceOf(BusinessRuleException.class);
    }
}
