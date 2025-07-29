package com.whereslist.api.nationality.control;

import com.whereslist.api.nationality.boundary.NationalityResponseDTO;
import com.whereslist.api.nationality.boundary.NationalityService;
import com.whereslist.api.nationality.entity.Nationality;
import com.whereslist.api.shared.exception.RecordNotFoundException;
import com.whereslist.api.shared.util.LocaleUtil;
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
    public List<NationalityResponseDTO> list() {
        return nationalityRepository.findAll().stream().map(nationalityResponseMapper::toDTO).toList();
    }

    @Override
    public List<NationalityResponseDTO> listByLanguage() {

        String localeFull = LocaleUtil.getLocaleFull();
        String defaultLocale = LocaleUtil.DEFAULT_LOCALE;

        if (localeFull.equals(defaultLocale)) {
            return list();
        }

        return nationalityRepository.findByLanguageCodeForTextTranslations(localeFull).stream()
                .map(nationalityResponseMapper::toDTO).toList();
    }

    @Override
    public Nationality findById(Long id) {
        return nationalityRepository.findById(id).orElseThrow(() -> new RecordNotFoundException(id));
    }

}