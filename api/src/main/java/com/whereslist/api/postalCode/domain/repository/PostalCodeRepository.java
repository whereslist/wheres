package com.whereslist.api.postalCode.domain.repository;

import com.whereslist.api.postalCode.domain.entity.PostalCode;

public interface PostalCodeRepository {
    PostalCode findPostalCodeOrSave(PostalCode postalCode);

}
