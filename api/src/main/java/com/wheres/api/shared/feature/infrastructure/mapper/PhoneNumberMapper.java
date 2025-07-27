package com.wheres.api.shared.feature.infrastructure.mapper;

import com.wheres.api.shared.feature.domain.entity.PhoneNumber;
import com.wheres.api.shared.feature.infrastructure.persistence.PhoneNumberEmbeddable;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface PhoneNumberMapper {

    PhoneNumber toDomain(PhoneNumberEmbeddable embeddable);

    PhoneNumberEmbeddable toEntity(PhoneNumber domain);
}
