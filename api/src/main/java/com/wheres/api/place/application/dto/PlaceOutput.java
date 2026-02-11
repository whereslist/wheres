package com.wheres.api.place.application.dto;

import com.wheres.api.place.domain.entity.Place;

public record PlaceOutput(
        Place place,
        boolean isFollowing,
        boolean isFavorite
) {}
