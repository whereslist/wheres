package com.wheres.api.accountSecurityDetail.boundary;

import com.wheres.api.shared.validation.annotation.ValidPinCode;

public record PinCodeRequestDTO(@ValidPinCode String pinCode) {

}
