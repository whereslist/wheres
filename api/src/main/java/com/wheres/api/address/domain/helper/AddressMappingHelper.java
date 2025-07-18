package com.wheres.api.address.domain.helper;

import com.wheres.api.addressLine.application.usecase.FindAddressLineByIdUseCase;
import com.wheres.api.addressLine.domain.entity.AddressLine;
import org.springframework.stereotype.Component;

@Component
public class AddressMappingHelper {
    private final FindAddressLineByIdUseCase findAddressLineByIdUseCase;

    public AddressMappingHelper(FindAddressLineByIdUseCase findAddressLineByIdUseCase) {
        this.findAddressLineByIdUseCase = findAddressLineByIdUseCase;
    }

    public AddressLine findAddressLineById(Long addressLineId) {
        return findAddressLineByIdUseCase.execute(addressLineId);
    }

}
