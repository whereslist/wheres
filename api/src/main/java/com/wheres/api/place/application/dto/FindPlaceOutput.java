package com.wheres.api.place.application.dto;

import com.wheres.api.place.domain.entity.Place;

public record FindPlaceOutput(
        Place place,
        boolean isFollowing
) {}
