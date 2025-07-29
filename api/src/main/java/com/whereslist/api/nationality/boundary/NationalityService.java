package com.whereslist.api.nationality.boundary;

import com.whereslist.api.nationality.entity.Nationality;

import java.util.List;

public interface NationalityService {

    List<NationalityResponseDTO> list();

    List<NationalityResponseDTO> listByLanguage();

    Nationality findById(Long id);

}
