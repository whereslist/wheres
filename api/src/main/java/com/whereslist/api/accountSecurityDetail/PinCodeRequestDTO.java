package com.whereslist.api.accountSecurityDetail;

import com.whereslist.api.shared.validation.annotation.ValidPinCode;

public record PinCodeRequestDTO(@ValidPinCode String pinCode) {

}
