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
     * @return The PersonDocument ready to be indexed.
     */
    @Mapping(source = "id", target = "id")
    @Mapping(source = "profile.name", target = "name")
    @Mapping(source = "profile.description", target = "description")
    @Mapping(source = "profile.photoUrl", target = "photoUrl")
    @Mapping(source = "alias.aliasName", target = "aliasName")
    PersonDocument toDocument(Person person);

    List<PersonDocument> toDocument(Iterable<Person> people);

}
