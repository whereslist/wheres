package com.wheres.api.person.domain.entity;

import com.wheres.api.alias.domain.entity.Alias;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Person {
    private Long id;
    private String name;
    private String aliasName;
    private String photoUrl;
    private String description;
    private LocalDate createdAt;
    private LocalDate expiresAt;
    private Alias alias;
}