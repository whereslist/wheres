package com.whereslist.api.district.boundary;

import com.whereslist.api.district.entity.District;

import java.util.List;

public interface DistrictService {

    List<District> listByCity(Long cityId);
}
