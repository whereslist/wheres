package com.wheres.api.review.infrastructure.mapper;

import com.wheres.api.person.infrastructure.mapper.PersonMapper;
import com.wheres.api.review.domain.entity.Review;
import com.wheres.api.review.infrastructure.persistence.ReviewEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(
        componentModel = "spring",
        uses = {PersonMapper.class}
)
public interface ReviewMapper {

    @Mapping(target = "person", source = "personEntity")
    Review toDomain(ReviewEntity reviewEntity);

    @Mapping(target = "personEntity", source = "person")
    ReviewEntity toEntity(Review review);
}
