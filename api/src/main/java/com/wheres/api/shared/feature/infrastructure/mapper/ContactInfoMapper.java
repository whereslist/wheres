package com.wheres.api.shared.feature.infrastructure.mapper;

import com.wheres.api.shared.feature.domain.entity.ContactInfo;
import com.wheres.api.shared.feature.infrastructure.persistence.ContactEmailEntity;
import com.wheres.api.shared.feature.infrastructure.persistence.ContactInfoEntity;
import com.wheres.api.shared.feature.infrastructure.persistence.ContactPhoneEntity;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ContactInfoMapper {

    default ContactInfo toDomain(ContactInfoEntity entity) {
        if (entity == null) return new ContactInfo();
        return ContactInfo.builder()
                .phones(entity.getPhones() != null
                        ? entity.getPhones().stream().map(ContactPhoneEntity::getPhone).toList()
                        : List.of())
                .emails(entity.getEmails() != null
                        ? entity.getEmails().stream().map(ContactEmailEntity::getEmail).toList()
                        : List.of())
                .build();
    }

    default ContactInfoEntity toEntity(ContactInfo domain) {
        if (domain == null) return null;
        if (!domain.hasAny()) return null;
        ContactInfoEntity entity = new ContactInfoEntity();
        entity.setPhoneValues(domain.getPhones());
        entity.setEmailValues(domain.getEmails());
        return entity;
    }
}
