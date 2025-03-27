package com.whereslist.api.shared.util;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;
import java.util.function.Supplier;

public class ResponseEntityUtil {

    public static <T> ResponseEntity<T> createResponse(Supplier<T> supplier) {
        return ResponseEntity.ok(
                Optional.ofNullable(supplier.get())
                        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND))
        );
    }
}