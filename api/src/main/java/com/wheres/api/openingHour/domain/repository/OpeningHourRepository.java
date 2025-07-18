package com.wheres.api.openingHour.domain.repository;

import com.wheres.api.openingHour.domain.entity.OpeningHour;

public interface OpeningHourRepository {
    OpeningHour save(OpeningHour openingHour);
}
