package com.whereslist.api.upload.control;

import com.whereslist.api.upload.boundary.StorageService;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Validated
@Service
@Profile("dev")
public class LocalStorageServiceImpl implements StorageService {

    private final Path rootLocation = Paths.get("local/uploads");

    @Override
    public String uploadFile(MultipartFile file) {
        try {
            Files.copy(file.getInputStream(), this.rootLocation.resolve(file.getOriginalFilename()));
            return rootLocation.resolve(file.getOriginalFilename()).toString();
        } catch (Exception e) {
            throw new IllegalArgumentException("Failed to store file");
        }
    }
}
