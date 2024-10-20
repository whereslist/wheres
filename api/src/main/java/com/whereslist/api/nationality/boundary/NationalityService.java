package com.whereslist.api.nationality.boundary;

import com.whereslist.api.nationality.entity.Nationality;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface NationalityService {

    Page<Nationality> listPageable(Pageable pageable);

    List<Nationality> list();

    List<Nationality> listByLanguage(String languageCode);

    Nationality findById(Long id);

}
