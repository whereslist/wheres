package com.whereslist.api.addressType.control;

import com.whereslist.api.addressType.boundary.AddressTypeService;
import com.whereslist.api.addressType.entity.AddressType;
import com.whereslist.api.shared.exception.RecordNotFoundException;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.List;

@Validated
@Service
public class AddressTypeServiceImpl implements AddressTypeService {

    private final AddressTypeRepository addressTypeRepository;

    public AddressTypeServiceImpl(AddressTypeRepository addressTypeRepository) {
        this.addressTypeRepository = addressTypeRepository;
    }

    @Override
    public AddressType findById(@NonNull Long id) {
        return addressTypeRepository.findById(id).orElseThrow(() -> new RecordNotFoundException(id));
    }

    @Override
    public List<AddressType> list() {
        return addressTypeRepository.findAll();
    }

    @Override
    public List<AddressType> listByLanguage(String languageCode) {
        return addressTypeRepository.findByLanguageCodeForTextTranslations(languageCode);
    }

}