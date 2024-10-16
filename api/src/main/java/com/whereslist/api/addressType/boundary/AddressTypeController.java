package com.whereslist.api.addressType.boundary;

import com.whereslist.api.addressType.AddressTypeService;
import com.whereslist.api.addressType.control.AddressTypeResponseMapper;
import jakarta.validation.constraints.NotNull;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/public/address-types")
public final class AddressTypeController {
    private final AddressTypeService addressTypeService;
    private final AddressTypeResponseMapper addressTypeResponseMapper;

    public AddressTypeController(AddressTypeService addressTypeService,
                                 AddressTypeResponseMapper addressTypeResponseMapper) {
        this.addressTypeService = addressTypeService;
        this.addressTypeResponseMapper = addressTypeResponseMapper;
    }

    @GetMapping
    public @ResponseBody List<AddressTypeResponseDTO> list() {
        return addressTypeService.list().stream().map(addressTypeResponseMapper::toDTO).toList();
    }

    @GetMapping("/lang/{languageCode}")
    public @ResponseBody List<AddressTypeResponseDTO> listByLanguage(@PathVariable @NotNull String languageCode,
                                                                     @RequestParam(value = "lang", required = false) String langParam) {
        if (langParam != null) {
            throw new IllegalArgumentException("Request was not well informed.");
        }
        return addressTypeService.listByLanguage(languageCode).stream().map(addressTypeResponseMapper::toDTO).toList();
    }

}
