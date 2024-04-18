import { HttpClient } from "@angular/common/http";
import { Injectable } from "@angular/core";
import { Observable } from "rxjs";
import { environment } from "src/environments/environment";

@Injectable({ providedIn: 'root' })
export class AccountSecurityDetailService {
    private url = environment.BASE_URL;

    constructor(private httpClient: HttpClient) { }

    patchCountryIDNumber(countryIDNumber: string): Observable<void> {
        return this.httpClient.patch<void>(`${this.url}/auth/account-security-details/patch-country-id-number`, countryIDNumber);
    }

    patchDateOfBirth(dateOfBirth: string): Observable<void> {
        return this.httpClient.patch<void>(`${this.url}/auth/account-security-details/patch-date-of-birth`, dateOfBirth);
    }

    patchGender(gender: string): Observable<void> {
        return this.httpClient.patch<void>(`${this.url}/auth/account-security-details/patch-gender`, gender);
    }

    patchNationality(nationalityId: string): Observable<void> {
        return this.httpClient.patch<void>(`${this.url}/auth/account-security-details/patch-nationality`, nationalityId);
    }

    patchPinCode(pinCode: string): Observable<void> {
        return this.httpClient.patch<void>(`${this.url}/auth/account-security-details/patch-pin-code`, pinCode);
    }



}