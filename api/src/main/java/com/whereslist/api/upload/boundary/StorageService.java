package com.whereslist.api.upload.boundary;

import org.springframework.web.multipart.MultipartFile;

public interface StorageService {

    String uploadFile(MultipartFile file);

    boolean isFileValid(MultipartFile file);

    String load(String filename);

}
