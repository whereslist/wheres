package com.whereslist.api.addressType;

import java.util.List;

import org.springframework.stereotype.Service;

@Service
public final class AddressTypeService {
	private final AddressTypeRepository addressTypeRepository;

	public AddressTypeService(AddressTypeRepository addressTypeRepository) {
		this.addressTypeRepository = addressTypeRepository;
	}

	public List<AddressType> list() {
		return addressTypeRepository.findAll();
	}

	public List<AddressType> listByLanguage(String languageCode) {
		return addressTypeRepository.findByLanguageCodeForTextTranslations(languageCode);
	}

}
