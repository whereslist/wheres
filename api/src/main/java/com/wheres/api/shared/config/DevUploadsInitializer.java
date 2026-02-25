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
            logger.info("DevUploadsInitializer: resetting uploads from seeds (uploadsRoot={} , seedsRoot={})", uploadsRoot, seedsRoot);

            // Delete uploads root completely if exists
            if (Files.exists(uploadsRoot)) {
                logger.info("  Deleting existing uploads folder: {}", uploadsRoot);
                Files.walk(uploadsRoot)
                        .sorted(Comparator.reverseOrder())
                        .forEach(path -> {
                            try {
                                Files.deleteIfExists(path);
                            } catch (IOException e) {
                                logger.warn("  Failed to delete {}: {}", path, e.getMessage());
                            }
                        });
            }

            // Recreate uploads root
            Files.createDirectories(uploadsRoot);

            // If seeds exist, copy them into uploads
            if (Files.exists(seedsRoot)) {
                logger.info("  Copying seeds into uploads from {}", seedsRoot);
                Files.walk(seedsRoot).forEach(source -> {
                    try {
                        Path relative = seedsRoot.relativize(source);
                        Path target = uploadsRoot.resolve(relative);
                        if (Files.isDirectory(source)) {
                            Files.createDirectories(target);
                        } else {
                            Files.copy(source, target, StandardCopyOption.REPLACE_EXISTING);
                        }
                    } catch (IOException e) {
                        logger.warn("  Failed to copy seed file {}: {}", source, e.getMessage());
                    }
                });
            } else {
                logger.info("  No seeds folder found at {} — uploads left empty", seedsRoot);
            }

            logger.info("DevUploadsInitializer completed");
        } catch (Exception e) {
            logger.error("DevUploadsInitializer failed: {}", e.getMessage(), e);
        }
    }
}
