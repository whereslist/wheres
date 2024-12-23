package com.whereslist.api.shared.validation.validator;

import com.whereslist.api.shared.validation.annotation.ValidImageFile;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;

public class ImageFileValidator implements ConstraintValidator<ValidImageFile, MultipartFile> {

    @Override
    public boolean isValid(MultipartFile file, ConstraintValidatorContext context) {

        if (file == null || file.isEmpty()) {
            return true;
        }

        String contentType = file.getContentType();
        if (contentType != null && !contentType.equals("image/jpeg") && !contentType.equals("image/png")) {
            return false;
        }

        return isImageFile(file);
    }

    private boolean isImageFile(MultipartFile file) {
        try (InputStream inputStream = file.getInputStream()) {
            byte[] header = new byte[8];
            int bytesRead = inputStream.read(header);

            if (bytesRead >= 3 && header[0] == (byte) 0xFF && header[1] == (byte) 0xD8 && header[2] == (byte) 0xFF) {
                return true;
            }

            if (bytesRead >= 8 && header[0] == (byte) 0x89 && header[1] == (byte) 0x50 &&
                    header[2] == (byte) 0x4E && header[3] == (byte) 0x47 &&
                    header[4] == (byte) 0x0D && header[5] == (byte) 0x0A &&
                    header[6] == (byte) 0x1A && header[7] == (byte) 0x0A) {
                return true;
            }

            return false;
        } catch (IOException e) {
            return false;
        }
    }
}
