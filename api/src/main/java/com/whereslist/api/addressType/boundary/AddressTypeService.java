package com.whereslist.api.addressType.boundary;

import com.whereslist.api.addressType.entity.AddressType;

import java.util.List;

public interface AddressTypeService {

    AddressType findById(Long id);

    List<AddressType> list();

    List<AddressType> listByLanguage(String languageCode);

}
