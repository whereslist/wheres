package com.wheres.api.place.domain.entity;

import com.wheres.api.address.domain.entity.Address;
import com.wheres.api.addressLine.domain.entity.AddressLine;
import com.wheres.api.category.domain.entity.Category;
import com.wheres.api.city.domain.entity.City;
import com.wheres.api.district.domain.entity.District;
import com.wheres.api.placeOwner.domain.entity.PlaceOwner;
import com.wheres.api.shared.domain.entity.BaseProfile;
import com.wheres.api.shared.domain.entity.PhoneNumber;
import com.wheres.api.shared.domain.entity.WeeklyOpeningHours;
import com.wheres.api.timezone.entity.TimeZone;
import lombok.*;

import java.util.Optional;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class Place extends BaseProfile {
    private PlaceOwner placeOwner;
    private Address address = new Address();
    private PhoneNumber phoneNumber = new PhoneNumber();
    private Category category = new Category();
    private WeeklyOpeningHours weeklyOpeningHours = new WeeklyOpeningHours();
    private PlaceFilter placeFilter = new PlaceFilter();

    public boolean isOpen() {
        return Optional.ofNullable(this.getAddress())
                .map(Address::getAddressLine)
                .map(AddressLine::getDistrict)
                .map(District::getCity)
                .map(City::getTimeZone)
                .map(TimeZone::getName)
                .map(timezoneName -> weeklyOpeningHours.isOpen(timezoneName))
                .orElse(false);
    }
}
