package com.wheres.api.sender.domain.model;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class EmailMessage {
    private final String to;
    private final String toName;
    private final String from;
    private final String fromName;
    private final String subject;
    private final String body;
}