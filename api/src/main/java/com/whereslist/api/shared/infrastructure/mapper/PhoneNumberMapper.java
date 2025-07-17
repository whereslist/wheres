package com.whereslist.api.shared.infrastructure.mapper;

import com.whereslist.api.shared.domain.entity.PhoneNumber;
import com.whereslist.api.shared.infrastructure.persistence.PhoneNumberEntity;
import org.springframework.stereotype.Component;

@Component
public class PhoneNumberMapper {
    public static PhoneNumber toDomain(PhoneNumberEntity entity) {
        if (entity == null) {
            return null;
        }
        var phoneNumber = new PhoneNumber();
        if (entity.getCountryCode() != null) {
            phoneNumber.setCountryCode(entity.getCountryCode());
        }
        if (entity.getNumber() != null) {
            phoneNumber.setNumber(entity.getNumber());
        }
        return phoneNumber;
    }

    public static PhoneNumberEntity toEntity(PhoneNumber phoneNumber) {
        if (phoneNumber == null) {
            return null;
        }
        var entity = new PhoneNumberEntity();
        if (phoneNumber.getCountryCode() != null) {
            entity.setCountryCode(phoneNumber.getCountryCode());
        }
        if (phoneNumber.getNumber() != null) {
            entity.setNumber(phoneNumber.getNumber());
        }
        return entity;
    }
}
