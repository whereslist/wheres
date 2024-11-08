package com.whereslist.api.upload.control;

import com.whereslist.api.shared.util.FileUtil;
import com.whereslist.api.upload.boundary.StorageService;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Objects;

@Validated
@Service
@Profile("dev")
public class LocalStorageServiceImpl implements StorageService {

    private final Path rootLocation = Paths.get("local/uploads");

    public LocalStorageServiceImpl() {
        init();
    }

    @Override
    public String uploadFile(MultipartFile file) {
        System.out.println(file.getOriginalFilename());
        try {
            String generatedFileName = FileUtil.generateFileName(Objects.requireNonNull(file.getOriginalFilename()));
            System.out.println(generatedFileName);
            Path destinationFilePath = rootLocation.resolve(generatedFileName);

            Files.createDirectories(destinationFilePath.getParent());

            Files.copy(file.getInputStream(), destinationFilePath);

            return destinationFilePath.toString();
        } catch (Exception e) {
            throw new IllegalArgumentException("Failed to store file");
        }
    }

    private void init() {
        try {
            Files.createDirectories(this.rootLocation);
        } catch (IOException e) {
            throw new IllegalStateException("Could not initialize storage");
        }
    }
}
