package com.whereslist.api.postalCode.boundary;

import com.whereslist.api.postalCode.entity.PostalCode;

public interface PostalCodeService {

    PostalCode findByCodeAndCountryIdOrCreate(PostalCodeRequestDTO postalCodeRequestDTO);

}
