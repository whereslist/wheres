package com.whereslist.api.place.domain.entity;

import com.whereslist.api.address.domain.entity.Address;
import com.whereslist.api.addressLine.domain.entity.AddressLine;
import com.whereslist.api.category.domain.entity.Category;
import com.whereslist.api.city.domain.entity.City;
import com.whereslist.api.district.domain.entity.District;
import com.whereslist.api.placeOwner.domain.entity.PlaceOwner;
import com.whereslist.api.shared.domain.entity.BaseProfile;
import com.whereslist.api.shared.domain.entity.PhoneNumber;
import com.whereslist.api.shared.domain.entity.WeeklyOpeningHours;
import com.whereslist.api.timezone.entity.TimeZone;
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
