package com.wheres.api.upload.application.port;

public interface FileNameGenerator {
    String generate(String originalFilename);
}