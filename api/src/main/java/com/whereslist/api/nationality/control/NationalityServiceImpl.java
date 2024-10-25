package com.whereslist.api.nationality.control;

import com.whereslist.api.nationality.boundary.NationalityResponseDTO;
import com.whereslist.api.nationality.boundary.NationalityService;
import com.whereslist.api.nationality.entity.Nationality;
import com.whereslist.api.shared.exception.RecordNotFoundException;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.List;

@Validated
@Service
public class NationalityServiceImpl implements NationalityService {

    private final NationalityRepository nationalityRepository;
    private final NationalityResponseMapper nationalityResponseMapper;

    public NationalityServiceImpl(NationalityRepository nationalityRepository,
                                  NationalityResponseMapper nationalityResponseMapper) {
        this.nationalityRepository = nationalityRepository;
        this.nationalityResponseMapper = nationalityResponseMapper;
    }

    @Override
    public Page<Nationality> listPageable(Pageable pageable) {
        return nationalityRepository.findAll(pageable);
    }

    @Override
    public List<NationalityResponseDTO> list() {
        return nationalityRepository.findAll().stream().map(nationalityResponseMapper::toDTO).toList();
    }

    @Override
    public List<NationalityResponseDTO> listByLanguage() {

        String lang = LocaleContextHolder.getLocale().getLanguage();
        String country = LocaleContextHolder.getLocale().getCountry();
        String localeFull = lang + "-" + country;

        if (localeFull.equals("en-US")) {
            return list();
        }

        return nationalityRepository.findByLanguageCodeForTextTranslations(localeFull).stream().map(nationalityResponseMapper::toDTO).toList();
    }

    @Override
    public Nationality findById(Long id) {
        return nationalityRepository.findById(id).orElseThrow(() -> new RecordNotFoundException(id));
    }

}