package com.wheres.api.upload.infrastructure.gateway;

import com.wheres.api.upload.application.dto.FileInput;
import com.wheres.api.upload.application.dto.UploadContext;
import com.wheres.api.upload.application.port.FileNameGenerator;
import com.wheres.api.upload.domain.gateway.StorageGateway;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;

@Component
@Profile("dev")
public class LocalStorageGateway implements StorageGateway {

    private static final Logger log = LoggerFactory.getLogger(LocalStorageGateway.class);
    private final Path rootLocation = Paths.get("local/uploads");
    private final FileNameGenerator fileNameGenerator;

    @Value("${file.upload.base-url}")
    private String baseUrl;

    public LocalStorageGateway(FileNameGenerator fileNameGenerator) {
        this.fileNameGenerator = fileNameGenerator;
    }

    @Override
    public String uploadFile(FileInput fileInput, UploadContext context) {
        try {
            Path destinationFolder = rootLocation.resolve(
                    Paths.get(context.entityType(), context.entityId(), context.fileCategory())
            );

            Files.createDirectories(destinationFolder);

            String generatedFileName = fileNameGenerator.generate(fileInput.originalFilename());
            Files.copy(fileInput.content(), destinationFolder.resolve(generatedFileName));

            return Paths.get(context.entityType(), context.entityId(), context.fileCategory(), generatedFileName).toString();
        } catch (Exception e) {
            log.error("Failed to store file locally. Context: '{}', File: '{}'",
                    context, fileInput.originalFilename(), e);
            throw new IllegalArgumentException("Failed to store file");
        }
    }

    @Override
    public void deleteFile(String filePath) {
        try {
            Files.deleteIfExists(rootLocation.resolve(filePath));
        } catch (IOException e) {
            log.error("Failed to delete local file. Path: '{}'", filePath, e);
            throw new IllegalArgumentException("Failed to delete file");
        }
    }

    @Override
    public String generateTemporaryAccessUrl(String filePath, Duration validityDuration) {
        return baseUrl + filePath;
    }
}
