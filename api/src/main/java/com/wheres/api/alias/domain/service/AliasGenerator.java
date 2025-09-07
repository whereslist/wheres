package com.wheres.api.alias.domain.service;

import org.springframework.stereotype.Component;

import java.text.Normalizer;
import java.util.UUID;

@Component
public class AliasGenerator {

    public String generateFromName(String name, String entityName) {
        if (name == null || name.isBlank()) {
            name = entityName;
        }

        String base = Normalizer.normalize(name, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase()
                .replaceAll("\\s+", "_")
                .replaceAll("[^a-z0-9_.]", "");

        if (base.isBlank()) {
            base = entityName;
        }

        String suffix = UUID.randomUUID().toString().replaceAll("[^a-zA-Z0-9]", "").substring(0, 6);
        int maxBaseLength = 23 - 1 - suffix.length();
        if (base.length() > maxBaseLength) {
            base = base.substring(0, maxBaseLength);
        }
        return base + "_" + suffix;
    }
}
