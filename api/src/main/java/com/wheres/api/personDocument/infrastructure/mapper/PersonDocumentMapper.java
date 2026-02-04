package com.wheres.api.personDocument.infrastructure.mapper;

import com.wheres.api.person.domain.entity.Person;
import com.wheres.api.personDocument.domain.entity.PersonDocument;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface PersonDocumentMapper {

    /**
     * Converts the domain entity Person to its search document representation.
     *
     * @param person The domain entity Person.
     * @param followerCount The number of followers.
     * @param followingCount The number of accounts being followed.
     * @return The PersonDocument ready to be indexed.
     */
    @Mapping(source = "person.id", target = "id")
    @Mapping(source = "person.profile.name", target = "name")
    @Mapping(source = "person.profile.description", target = "description")
    @Mapping(source = "person.profile.photoUrl", target = "photoUrl")
    @Mapping(source = "person.alias.aliasName", target = "aliasName")
    @Mapping(source = "followerCount", target = "followerCount")
    @Mapping(source = "followingCount", target = "followingCount")
    PersonDocument toDocument(Person person, Long followerCount, Long followingCount);

}
