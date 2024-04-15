package com.whereslist.api.categoryDivision;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import com.whereslist.api.CategorySection.Section;
import com.whereslist.api.CategorySection.SectionRepository;
import com.whereslist.api.shared.exception.RecordNotFoundException;

@Validated
@Service
public class DivisionService {
	private final DivisionRepository divisionRepository;
	private final SectionRepository sectionRepository;

	public DivisionService(DivisionRepository divisionRepository, SectionRepository sectionRepository) {
		this.divisionRepository = divisionRepository;
		this.sectionRepository = sectionRepository;
	}

	public Page<Division> listPageable(@NonNull Pageable pageable) {
		return divisionRepository.findAll(pageable);
	}

	public List<Division> list() {
		return divisionRepository.findAll();
	}

	public List<Division> listByLanguage(String languageCode) {
		return divisionRepository.findByTextTranslationsLanguageLanguageCode(languageCode);
	}

	public List<Division> listBySection(@NonNull Long sectionId) {
		Section section = sectionRepository.findById(sectionId)
				.orElseThrow(() -> new RecordNotFoundException(sectionId));
		return divisionRepository.findBySection(section);
	}

	public List<Division> listBySectionAndLanguage(@NonNull Long sectionId, String languageCode) {
		Section section = sectionRepository.findById(sectionId)
				.orElseThrow(() -> new RecordNotFoundException(sectionId));
		return divisionRepository.findBySectionAndTextTranslationsLanguageLanguageCode(section, languageCode);
	}

	public Optional<Division> findById(@NonNull Long id) {
		return divisionRepository.findById(id);
	}
}
