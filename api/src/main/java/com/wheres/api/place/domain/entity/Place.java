package com.wheres.api.place.domain.entity;

import com.wheres.api.address.domain.entity.Address;
import com.wheres.api.addressLine.domain.entity.AddressLine;
import com.wheres.api.alias.domain.entity.Alias;
import com.wheres.api.category.domain.entity.Category;
import com.wheres.api.city.domain.entity.City;
import com.wheres.api.district.domain.entity.District;
import com.wheres.api.openingHour.domain.entity.ClosedDay;
import com.wheres.api.openingHour.domain.entity.OpeningHour;
import com.wheres.api.openingHour.domain.entity.WeeklyOpeningHours;
import com.wheres.api.place.domain.model.PlaceFilter;
import com.wheres.api.placeOwner.domain.entity.PlaceOwner;
import com.wheres.api.shared.feature.domain.entity.PhoneNumber;
import com.wheres.api.shared.feature.domain.entity.Profile;
import com.wheres.api.timezone.domain.entity.TimeZone;
import lombok.*;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Place {
    private Long id;
    private Profile profile;
    private Alias alias;
    private PlaceOwner placeOwner;
    private Address address = new Address();
    private PhoneNumber phoneNumber = new PhoneNumber();
    private Category category = new Category();
    private WeeklyOpeningHours weeklyOpeningHours = new WeeklyOpeningHours();
    private PlaceFilter placeFilter = new PlaceFilter();

    public String getDescription() {
        return this.profile.getDescription();
    }

    public void setDescription(String description) {
        this.profile.setDescription(description);
    }

    public String getName() {
        return this.profile.getName();
    }

    public void setName(String name) {
        this.profile.setName(name);
    }

    public String getPhotoUrl() {
        return this.profile.getPhotoUrl();
    }

    public void setPhotoUrl(String photoUrl) {
        this.profile.setPhotoUrl(photoUrl);
    }

    public String getAliasName() {
        return this.alias.getAliasName();
    }

    public void setAliasName(String aliasName) {
        this.alias.setAliasName(aliasName);
    }

    public Long getPlaceOwnerAccountId() {
        return this.placeOwner.getAccount().getId();
    }

    public Long getCategoryId() {
        return category.getId();
    }

    public String getCategoryName(Locale locale) {
        return category.getName(locale);
    }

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

    public Map<Integer, List<OpeningHour>> getOpeningHours() {
        return this.weeklyOpeningHours.groupByDay();
    }

    public void addOpeningHour(int dayOfWeek, OpeningHour openingHour) {
        this.weeklyOpeningHours.addOpeningHour(dayOfWeek, openingHour);
    }

    public void removeOpeningHour(int dayOfWeek, OpeningHour openingHour) {
        this.weeklyOpeningHours.removeOpeningHour(dayOfWeek, openingHour);
    }

    public void addClosedDay(ClosedDay closedDay) {
        this.weeklyOpeningHours.addClosedDay(closedDay);
    }
}
