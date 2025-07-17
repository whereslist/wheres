package com.whereslist.api.openingHour.domain.repository;

import com.whereslist.api.openingHour.domain.entity.OpeningHour;

import java.util.Optional;

public interface OpeningHourRepository {
    OpeningHour save(OpeningHour openingHour);
}
