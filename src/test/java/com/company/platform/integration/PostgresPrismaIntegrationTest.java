package com.company.platform.integration;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * End-to-end verification that Prisma Migrate SQL produces a PostgreSQL schema
 * that passes Hibernate {@code ddl-auto=validate} cleanly.
 */
@SpringBootTest
@Testcontainers(disabledWithoutDocker = true)
@ActiveProfiles("test")
class PostgresPrismaIntegrationTest {

    @Container
    static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:16-alpine")
            .withDatabaseName("enterprise_platform_test")
            .withUsername("test_user")
            .withPassword("test_pass");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) throws Exception {
        applyPrismaMigrations(POSTGRES.getJdbcUrl(), POSTGRES.getUsername(), POSTGRES.getPassword());

        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "validate");
        registry.add("spring.cache.type", () -> "simple");
        registry.add("spring.autoconfigure.exclude", () -> "org.springframework.boot.autoconfigure.amqp.RabbitAutoConfiguration");
        registry.add("app.security.jwt.secret", () -> "bG9jYWwtZGV2LW9ubHktc2VjcmV0LWtleS1jaGFuZ2UtYmVmb3JlLXByb2QtMTIzNDU2Nzg5MA==");
    }

    private static void applyPrismaMigrations(String jdbcUrl, String user, String pass) throws Exception {
        Path initSql = Path.of("database", "prisma", "migrations", "20261220000000_init", "migration.sql");
        Path seedSql = Path.of("database", "prisma", "migrations", "20261220000001_seed_rbac", "migration.sql");
        try (Connection conn = DriverManager.getConnection(jdbcUrl, user, pass);
             Statement stmt = conn.createStatement()) {
            stmt.execute(Files.readString(initSql));
            stmt.execute(Files.readString(seedSql));
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to read Prisma migration SQL files", ex);
        }
    }

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void prismaSchemaAndSeededRbacMatchHibernateEntities() {
        Integer roleCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM roles", Integer.class);
        Integer permissionCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM permissions", Integer.class);
        assertThat(roleCount).isGreaterThanOrEqualTo(3);
        assertThat(permissionCount).isGreaterThanOrEqualTo(11);
    }
}
