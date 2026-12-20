package com.company.platform.architecture;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Verifies that every Java @Entity table and @Column mapping exists in Prisma schema models.
 * Prevents schema drift between Prisma Migrate (DDL source of truth) and Hibernate (runtime ORM).
 */
class PrismaJpaSchemaConsistencyTest {

    private static final Path PRISMA_MODELS_DIR = Path.of("database", "prisma", "models");
    private static final Path JAVA_MAIN_DIR = Path.of("src", "main", "java", "com", "company", "platform");

    private static final Pattern MODEL_BLOCK = Pattern.compile("model\\s+(\\w+)\\s*\\{([^}]*)}", Pattern.DOTALL);
    private static final Pattern TABLE_MAP = Pattern.compile("@@map\\(\"([^\"]+)\"\\)");
    private static final Pattern FIELD_LINE = Pattern.compile("^\\s*(\\w+)\\s+[\\w?\\[\\]]+(.*)$", Pattern.MULTILINE);
    private static final Pattern COLUMN_MAP = Pattern.compile("@map\\(\"([^\"]+)\"\\)");

    @Test
    void everyJpaEntityMatchesPrismaTableAndColumns() throws Exception {
        Map<String, Set<String>> prismaTables = parsePrismaModels();
        assertThat(prismaTables).isNotEmpty();

        Set<Class<?>> entityClasses = findJpaEntityClasses();
        assertThat(entityClasses).isNotEmpty();

        for (Class<?> entityClass : entityClasses) {
            Entity entityAnnotation = entityClass.getAnnotation(Entity.class);
            if (entityAnnotation == null) {
                continue;
            }
            Table tableAnnotation = entityClass.getAnnotation(Table.class);
            assertThat(tableAnnotation)
                    .as("Entity %s must declare explicit @Table(name = ...)", entityClass.getSimpleName())
                    .isNotNull();

            String tableName = tableAnnotation.name();
            assertThat(prismaTables)
                    .as("Prisma schema must define table '%s' for entity %s", tableName, entityClass.getSimpleName())
                    .containsKey(tableName);

            Set<String> prismaColumns = prismaTables.get(tableName);
            for (Field field : entityClass.getDeclaredFields()) {
                Column col = field.getAnnotation(Column.class);
                if (col != null && !col.name().isBlank()) {
                    assertThat(prismaColumns)
                            .as("Prisma table '%s' must contain column '%s' mapped by %s.%s",
                                    tableName, col.name(), entityClass.getSimpleName(), field.getName())
                            .contains(col.name());
                }
            }
        }
    }

    private Map<String, Set<String>> parsePrismaModels() throws IOException {
        Map<String, Set<String>> tables = new HashMap<>();
        try (Stream<Path> files = Files.list(PRISMA_MODELS_DIR)) {
            for (Path file : files.filter(p -> p.toString().endsWith(".prisma")).toList()) {
                String content = Files.readString(file);
                Matcher modelMatcher = MODEL_BLOCK.matcher(content);
                while (modelMatcher.find()) {
                    String modelName = modelMatcher.group(1);
                    String body = modelMatcher.group(2);
                    Matcher tableMatcher = TABLE_MAP.matcher(body);
                    String tableName = tableMatcher.find() ? tableMatcher.group(1) : modelName;

                    Set<String> columns = new HashSet<>();
                    Matcher fieldMatcher = FIELD_LINE.matcher(body);
                    while (fieldMatcher.find()) {
                        String fieldName = fieldMatcher.group(1);
                        String rest = fieldMatcher.group(2);
                        if (fieldName.startsWith("@") || rest.contains("@relation")) {
                            continue;
                        }
                        Matcher colMatcher = COLUMN_MAP.matcher(rest);
                        columns.add(colMatcher.find() ? colMatcher.group(1) : fieldName);
                    }
                    tables.put(tableName, columns);
                }
            }
        }
        return tables;
    }

    private Set<Class<?>> findJpaEntityClasses() throws IOException, ClassNotFoundException {
        Set<Class<?>> classes = new HashSet<>();
        try (Stream<Path> walk = Files.walk(JAVA_MAIN_DIR)) {
            for (Path path : walk.filter(p -> p.toString().endsWith("Entity.java")).toList()) {
                String rel = Path.of("src", "main", "java").relativize(path).toString();
                String className = rel.replace(".java", "").replace('\\', '.').replace('/', '.');
                classes.add(Class.forName(className));
            }
        }
        return classes;
    }
}
