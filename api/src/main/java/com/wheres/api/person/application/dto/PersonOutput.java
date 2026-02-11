package com.wheres.api.person.application.dto;

import com.wheres.api.person.domain.entity.Person;

public record PersonOutput(
        Person person,
        boolean isFollowing,
        boolean isFavorite
) {
}
