import {NationalityResponse} from "../../../core/data-access/model/nationality-response";

export interface AccountSecurityDetail {
    countryIDNumber: string;
    dateOfBirth: string;
    nationality: NationalityResponse;
    gender: string;
    pinCode: string;
}

