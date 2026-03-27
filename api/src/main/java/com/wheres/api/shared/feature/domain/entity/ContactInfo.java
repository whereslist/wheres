package com.wheres.api.shared.feature.domain.entity;

import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ContactInfo {

    @Builder.Default
    private List<String> phones = new ArrayList<>();

    @Builder.Default
    private List<String> emails = new ArrayList<>();

    public boolean hasPhone() {
        return phones != null && !phones.isEmpty();
    }

    public boolean hasEmail() {
        return emails != null && !emails.isEmpty();
    }

    public boolean hasAny() {
        return hasPhone() || hasEmail();
    }
}
