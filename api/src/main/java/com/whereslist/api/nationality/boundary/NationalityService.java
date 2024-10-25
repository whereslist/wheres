package com.whereslist.api.nationality.boundary;

import com.whereslist.api.nationality.entity.Nationality;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface NationalityService {

    Page<Nationality> listPageable(Pageable pageable);

    List<NationalityResponseDTO> list();

    List<NationalityResponseDTO> listByLanguage();

    Nationality findById(Long id);

}
