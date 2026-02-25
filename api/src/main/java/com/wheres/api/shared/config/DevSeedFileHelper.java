package com.wheres.api.shared.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

public final class DevSeedFileHelper {

    private static final Logger logger = LoggerFactory.getLogger(DevSeedFileHelper.class);
    private static final Path ROOT = Paths.get("local/uploads");

    private DevSeedFileHelper() {}

    /**
     * Move files from local/uploads/{entityType}/{aliasName}/{category} to
     * local/uploads/{entityType}/{entityId}/{category} and return list of relative paths
     * like "products/<id>/photos/img.jpg".
     */
    public static List<String> moveAliasFilesToId(String entityType, String aliasName, UUID entityId, String category) {
        List<String> result = new ArrayList<>();
        try {
            Path srcDir = ROOT.resolve(Paths.get(entityType, aliasName, category));
            if (!Files.exists(srcDir) || !Files.isDirectory(srcDir)) {
                return result;
            }

            Path targetDir = ROOT.resolve(Paths.get(entityType, entityId.toString(), category));
            Files.createDirectories(targetDir);

            // Collect files first to allow filtering and deterministic ordering
            List<Path> files = new ArrayList<>();
            try (DirectoryStream<Path> ds = Files.newDirectoryStream(srcDir)) {
                ds.forEach(p -> {
                    if (Files.isRegularFile(p)) files.add(p);
                });
            }

            // sort by filename to make ordering deterministic
            files.sort(Comparator.comparing(p -> p.getFileName().toString().toLowerCase()));

            for (Path source : files) {
                try {
                    String name = source.getFileName().toString();
                    String lower = name.toLowerCase();
                    // skip hidden/placeholder files like .README
                    if (name.startsWith(".")) continue;
                    // only accept common image extensions
                    if (!(lower.endsWith(".jpg") || lower.endsWith(".jpeg") || lower.endsWith(".png")
                            || lower.endsWith(".gif") || lower.endsWith(".webp") || lower.endsWith(".bmp")
                            || lower.endsWith(".svg") || lower.endsWith(".avif") || lower.endsWith(".tiff")
                            || lower.endsWith(".tif") || lower.endsWith(".heic"))) {
                        continue;
                    }

                    Path dest = targetDir.resolve(source.getFileName());
                    Files.copy(source, dest, StandardCopyOption.REPLACE_EXISTING);
                    String relative = Paths.get(entityType, entityId.toString(), category, name).toString();
                    // normalize to forward slashes
                    result.add(relative.replace("\\", "/"));
                } catch (IOException e) {
                    logger.warn("Failed to copy seed file {} -> {}: {}", source, targetDir, e.getMessage());
                }
            }
        } catch (Exception e) {
            logger.warn("Failed to move seed files for {}/{}: {}", entityType, aliasName, e.getMessage());
        }
        return result;
    }
}
