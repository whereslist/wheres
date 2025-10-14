package com.wheres.api.shared.validation.validator;

import com.wheres.api.shared.validation.annotation.ValidImageFile;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;

public class ImageFileValidator implements ConstraintValidator<ValidImageFile, MultipartFile> {
    private static final Logger log = LoggerFactory.getLogger(ImageFileValidator.class);

    @Override
    public boolean isValid(MultipartFile file, ConstraintValidatorContext context) {

        if (file == null || file.isEmpty()) {
            return true;
        }

        String contentType = file.getContentType();
        if (contentType != null && !isSupportedContentType(contentType)) {
            return false;
        }

        return isImageFile(file);
    }

    private boolean isSupportedContentType(String contentType) {
        return contentType.equals("image/jpeg") || contentType.equals("image/webp") || contentType.equals("image/png");
    }

    private boolean isImageFile(MultipartFile file) {
        try (InputStream inputStream = file.getInputStream()) {
            byte[] header = new byte[12];
            int bytesRead = inputStream.read(header);

            // JPEG
            if (bytesRead >= 3 && header[0] == (byte) 0xFF && header[1] == (byte) 0xD8 && header[2] == (byte) 0xFF) {
                return true;
            }

            // PNG
            if (bytesRead >= 8 && header[0] == (byte) 0x89 && header[1] == (byte) 0x50 &&
                    header[2] == (byte) 0x4E && header[3] == (byte) 0x47) {
                return true;
            }

            // WebP
            if (bytesRead >= 12 && header[0] == (byte) 0x52 && header[1] == (byte) 0x49 &&
                    header[2] == (byte) 0x46 && header[3] == (byte) 0x46 &&
                    header[8] == (byte) 0x57 && header[9] == (byte) 0x45 &&
                    header[10] == (byte) 0x42 && header[11] == (byte) 0x50) {
                return true;
            }

            return false;
        } catch (IOException e) {
            log.error("Could not read the file header for validation: {}", file.getOriginalFilename(), e);
            return false;
        }
    }
}
