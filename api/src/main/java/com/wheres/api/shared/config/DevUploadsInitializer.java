package com.wheres.api.shared.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.*;
import java.util.Comparator;
import java.util.UUID;

@Component
@Profile("dev")
@Order(0)
public class DevUploadsInitializer implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(DevUploadsInitializer.class);

    private final Path uploadsRoot = Paths.get("local/uploads");
    private final Path seedsRoot = Paths.get("local/seeds");

    @Override
    public void run(String... args) {
        try {
            logger.info("DevUploadsInitializer: ensuring uploads from seeds (uploadsRoot={} , seedsRoot={})", uploadsRoot, seedsRoot);

            // Ensure uploads root exists
            Files.createDirectories(uploadsRoot);

            // Remove stale UUID directories from previous runs.
            // With H2 create-drop, all entity IDs change on every restart, so UUID-named
            // subdirectories are always obsolete. Alias-named directories (e.g. "fred",
            // "bitterend") are kept because they serve as the seed staging area.
            if (Files.exists(uploadsRoot)) {
                try (DirectoryStream<Path> entityTypes = Files.newDirectoryStream(uploadsRoot)) {
                    for (Path entityTypeDir : entityTypes) {
                        if (!Files.isDirectory(entityTypeDir)) continue;
                        try (DirectoryStream<Path> entries = Files.newDirectoryStream(entityTypeDir)) {
                            for (Path entry : entries) {
                                if (!Files.isDirectory(entry)) continue;
                                if (isUUID(entry.getFileName().toString())) {
                                    deleteRecursively(entry);
                                    logger.debug("  Removed stale UUID dir {}", entry);
                                }
                            }
                        }
                    }
                }
                logger.info("  Stale UUID directories cleaned up");
            }

            // If seeds exist, copy them into uploads only when missing
            if (Files.exists(seedsRoot)) {
                logger.info("  Copying missing seed files into uploads from {}", seedsRoot);
                Files.walk(seedsRoot).forEach(source -> {
                    try {
                        Path relative = seedsRoot.relativize(source);
                        Path target = uploadsRoot.resolve(relative);
                        if (Files.isDirectory(source)) {
                            Files.createDirectories(target);
                        } else {
                            if (!Files.exists(target)) {
                                Files.copy(source, target);
                                logger.debug("  Copied seed {} -> {}", source, target);
                            } else {
                                logger.trace("  Skipping existing upload {}", target);
                            }
                        }
                    } catch (IOException e) {
                        logger.warn("  Failed to copy seed file {}: {}", source, e.getMessage());
                    }
                });
            } else {
                logger.info("  No seeds folder found at {} — uploads left as-is", seedsRoot);
            }

            logger.info("DevUploadsInitializer completed (uploads ensured)");
        } catch (Exception e) {
            logger.error("DevUploadsInitializer failed: {}", e.getMessage(), e);
        }
    }

    private static boolean isUUID(String name) {
        try {
            UUID.fromString(name);
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    private static void deleteRecursively(Path path) throws IOException {
        Files.walk(path)
                .sorted(Comparator.reverseOrder())
                .forEach(p -> {
                    try { Files.delete(p); } catch (IOException ignored) {}
                });
    }
}
