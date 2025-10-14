package com.wheres.api.upload.domain.gateway;

import com.wheres.api.upload.application.dto.FileInput;
import com.wheres.api.upload.application.dto.UploadContext;

import java.time.Duration;

public interface StorageGateway {

    /**
     * Saves a file to persistent storage.
     *
     * @param fileInput The file to be saved, in an agnostic format.
     * @param context   The upload context (e.g., owner ID, folder type).
     * @return The relative path/unique key of the saved file (e.g., "user-123/photos/random-name.jpg").
     */
    String uploadFile(FileInput fileInput, UploadContext context);

    /**
     * Deletes a file based on its relative path/key.
     *
     * @param filePath The path of the file to be deleted.
     */
    void deleteFile(String filePath);

    /**
     * Generates a temporary and secure access URL for a private file.
     *
     * @param filePath         The path of the file in storage.
     * @param validityDuration How long the URL will be valid.
     * @return A signed and temporary URL.
     */
    String generateTemporaryAccessUrl(String filePath, Duration validityDuration);
}