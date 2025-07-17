package com.whereslist.api.address.domain.helper;

import com.whereslist.api.addressLine.application.usecase.FindAddressLineByIdUseCase;
import com.whereslist.api.addressLine.domain.entity.AddressLine;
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
