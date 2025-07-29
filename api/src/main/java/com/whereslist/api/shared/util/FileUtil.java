package com.whereslist.api.shared.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

public class FileUtil {

    public static String generateFileName(String originalFilename) {
        String extension = "";
        int i = originalFilename.lastIndexOf('.');
        if (i > 0) {
            extension = originalFilename.substring(i + 1);
        }
        String uniqueID = UUID.randomUUID().toString();
        String dateTimePath = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS"));
        return String.format("%s%s.%s", dateTimePath, uniqueID, extension);
    }

}
