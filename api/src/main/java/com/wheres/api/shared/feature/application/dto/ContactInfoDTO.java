package com.wheres.api.shared.feature.application.dto;

import java.util.List;

public record ContactInfoDTO(
        List<String> phones,
        List<String> emails
) {}
