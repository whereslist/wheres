package com.wheres.api.upload.infrastructure.util;

import com.wheres.api.upload.application.port.FileNameGenerator;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class UuidFileNameGenerator implements FileNameGenerator {

    @Override
    public String generate(String originalFilename) {
        String extension = "";
        int i = originalFilename.lastIndexOf('.');
        if (i > 0) {
            extension = originalFilename.substring(i + 1);
        }
        return String.format("%s.%s", UUID.randomUUID().toString(), extension);
    }
}