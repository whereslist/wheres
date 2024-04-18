package com.whereslist.api.nationality;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import com.whereslist.api.shared.exception.RecordNotFoundException;

@Validated
@Service
public class NationalityService {
	private final NationalityRepository nationalityRepository;

	public NationalityService(NationalityRepository nationalityRepository) {
		this.nationalityRepository = nationalityRepository;
	}

	public Page<Nationality> listPageable(@NonNull Pageable pageable) {
		return nationalityRepository.findAll(pageable);
	}

	public List<Nationality> list() {
		return nationalityRepository.findAll();
	}

	public List<Nationality> listByLanguage(String languageCode) {
		return nationalityRepository.findByLanguageCodeForTextTranslations(languageCode);
	}

	public Nationality findById(@NonNull Long id) {
		return nationalityRepository.findById(id).orElseThrow(() -> new RecordNotFoundException(id));
	}

}
