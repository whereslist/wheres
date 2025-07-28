package com.wheres.api.upload.application.dto;

import java.io.InputStream;

public record FileInput(
        InputStream content,
        String originalFilename,
        String contentType
) {
}