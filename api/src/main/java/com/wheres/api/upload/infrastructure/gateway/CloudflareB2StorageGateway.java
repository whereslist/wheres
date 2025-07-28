package com.wheres.api.upload.infrastructure.gateway;

import com.wheres.api.upload.application.dto.FileInput;
import com.wheres.api.upload.application.dto.UploadContext;
import com.wheres.api.upload.application.port.FileNameGenerator;
import com.wheres.api.upload.domain.gateway.StorageGateway;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;

import java.nio.file.Paths;
import java.time.Duration;

@Component
@Profile("prod")
public class CloudflareB2StorageGateway implements StorageGateway {

    private final S3Client s3Client;
    private final S3Presigner s3Presigner;
    private final FileNameGenerator fileNameGenerator;

    @Value("${aws.s3.b2.bucket-name}")
    private String bucketName;

    public CloudflareB2StorageGateway(S3Client s3Client, S3Presigner s3Presigner, FileNameGenerator fileNameGenerator) {
        this.s3Client = s3Client;
        this.s3Presigner = s3Presigner;
        this.fileNameGenerator = fileNameGenerator;
    }

    @Override
    public String uploadFile(FileInput fileInput, UploadContext context) {
        try {
            String generatedFileName = fileNameGenerator.generate(fileInput.originalFilename());
            String filePath = Paths.get(context.ownerId(), context.typeFolder(), generatedFileName).toString();

            PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                    .bucket(bucketName)
                    .key(filePath)
                    .contentType(fileInput.contentType())
                    .build();

            s3Client.putObject(putObjectRequest, RequestBody.fromInputStream(fileInput.content(), -1));

            return filePath;
        } catch (Exception e) {
            // Adicionar log
            throw new RuntimeException("Failed to upload the file to B2.", e);
        }
    }

    @Override
    public void deleteFile(String filePath) {
        try {
            DeleteObjectRequest deleteObjectRequest = DeleteObjectRequest.builder()
                    .bucket(bucketName)
                    .key(filePath)
                    .build();
            s3Client.deleteObject(deleteObjectRequest);
        } catch (Exception e) {
            // Adicionar log
            throw new RuntimeException("Failed to delete the file from B2.", e);
        }
    }

    @Override
    public String generateTemporaryAccessUrl(String filePath, Duration validityDuration) {
        if (filePath == null || filePath.isBlank()) {
            return null;
        }
        try {
            GetObjectRequest getObjectRequest = GetObjectRequest.builder()
                    .bucket(bucketName)
                    .key(filePath)
                    .build();

            GetObjectPresignRequest presignRequest = GetObjectPresignRequest.builder()
                    .signatureDuration(validityDuration)
                    .getObjectRequest(getObjectRequest)
                    .build();

            return s3Presigner.presignGetObject(presignRequest).url().toString();
        } catch (Exception e) {
            // Adicionar log
            throw new RuntimeException("Failed to generate signed URL for the file.", e);
        }
    }
}