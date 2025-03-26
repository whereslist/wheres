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

    @Query("SELECT p " +
            "FROM Place p " +
            "WHERE p.alias.aliasName = :aliasName"
    )
    Optional<Place> findByAliasName(@Param("aliasName") String aliasName);

    @Query("SELECT p " +
            "FROM Place p " +
            "WHERE p.id = :placeId " +
            "AND p.placeOwner.account.id = :accountId"
    )
    Optional<Place> findByIdAndPlaceOwner_Account_Id(@Param("placeId") Long placeId, @Param("accountId") Long accountId);

    @Query("SELECT p FROM Place p JOIN p.placeOwner po JOIN po.account a WHERE a.id = :accountId")
    List<Place> findAllByPlaceOwner_Account_Id(@Param("accountId") Long accountId);
}
