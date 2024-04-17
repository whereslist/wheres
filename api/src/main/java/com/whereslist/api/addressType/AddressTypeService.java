package com.whereslist.api.addressType;

import java.util.List;

import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;

import com.whereslist.api.shared.exception.RecordNotFoundException;

@Service
public final class AddressTypeService {
	private final AddressTypeRepository addressTypeRepository;

	public AddressTypeService(AddressTypeRepository addressTypeRepository) {
		this.addressTypeRepository = addressTypeRepository;
	}

	public AddressType findById(@NonNull Long id) {
		return addressTypeRepository.findById(id).orElseThrow(() -> new RecordNotFoundException(id));
	}

	public List<AddressType> list() {
		return addressTypeRepository.findAll();
	}

	public List<AddressType> listByLanguage(String languageCode) {
		return addressTypeRepository.findByLanguageCodeForTextTranslations(languageCode);
	}

}
