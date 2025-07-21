package com.wheres.api.upload;

import org.springframework.web.multipart.MultipartFile;

public interface StorageService {

    String uploadFile(MultipartFile file);

    boolean isInvalidFile(MultipartFile file);

    String load(String filename);

    void deleteFile(String filename);
}
