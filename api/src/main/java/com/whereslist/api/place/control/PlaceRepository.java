package com.whereslist.api.place.control;

import com.whereslist.api.address.entity.Address;
import com.whereslist.api.category.entity.Category;
import com.whereslist.api.city.entity.City;
import com.whereslist.api.closedDays.entity.ClosedDay;
import com.whereslist.api.openingHour.entity.OpeningHour;
import com.whereslist.api.place.entity.Place;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PlaceRepository extends JpaRepository<Place, Long> {
    @Query("SELECT p FROM Place p WHERE p.alias.aliasName = :aliasName")
    Optional<Place> findByAliasName(@Param("aliasName") String aliasName);

    @Query("SELECT p FROM Place p WHERE p.id = :placeId AND p.placeOwner.account.id = :accountId")
    Optional<Place> findByIdAndPlaceOwner_Account_Id(@Param("placeId") Long placeId, @Param("accountId") Long accountId);

    @Query("SELECT p.address FROM Place p WHERE p.id = :placeId")
    Address findAddressByPlaceId(@Param("placeId") Long placeId);

    @Query("SELECT p.address.addressLine.district.city FROM Place p WHERE p.id = :placeId")
    Optional<City> findCityByPlaceId(@Param("placeId") Long placeId);

    @Query("SELECT p.category FROM Place p WHERE p.id = :placeId")
    Category findCategoryByPlaceId(@Param("placeId") Long placeId);

    @Query("SELECT p.photoUrl FROM Place p WHERE p.id = :placeId")
    String findPhotoUrlByPlaceId(@Param("placeId") Long placeId);

    @Query("SELECT cd FROM Place p JOIN p.information.weeklyClosedDays wcd JOIN wcd.closedDays cd WHERE p.id = :placeId AND cd.dayOfWeek = :dayOfWeek")
    Optional<ClosedDay> findClosedDayByPlaceIdAndDayOfWeek(@Param("placeId") Long placeId, @Param("dayOfWeek") int dayOfWeek);

    @Query("SELECT oh FROM Place p JOIN p.information.weeklyOpeningHours woh JOIN woh.openingHours oh WHERE p.id = :placeId AND oh.dayOfWeek = :dayOfWeek")
    Optional<OpeningHour> findOpeningHourByPlaceIdAndDayOfWeek(@Param("placeId") Long placeId, @Param("dayOfWeek") int dayOfWeek);

    @Query("SELECT oh FROM Place p JOIN p.information.weeklyOpeningHours.openingHours oh WHERE p.id = :placeId")
    List<OpeningHour> findOpeningHoursByPlaceId(@Param("placeId") Long placeId);

    @Query("SELECT cd FROM Place p JOIN p.information.weeklyClosedDays.closedDays cd WHERE p.id = :placeId")
    List<ClosedDay> findClosedDaysByPlaceId(@Param("placeId") Long placeId);

    @Query("SELECT p FROM Place p JOIN p.placeOwner po JOIN po.account a WHERE a.id = :accountId")
    List<Place> findAllByPlaceOwner_Account_Id(@Param("accountId") Long accountId);
}
