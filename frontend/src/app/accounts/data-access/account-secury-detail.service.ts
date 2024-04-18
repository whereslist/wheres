import { HttpClient } from "@angular/common/http";
import { Injectable } from "@angular/core";
import { Observable } from "rxjs";
import { AccountSecurityDetail } from "src/app/accounts/data-access/model/account-security-detail";
import { environment } from "src/environments/environment";

@Injectable({ providedIn: 'root' })
export class AccountSecurityDetailService {
    private url = environment.BASE_URL;

    constructor(private httpClient: HttpClient) { }

    questionsValidation(data: AccountSecurityDetail): Observable<any> {
        return this.httpClient.post(`${this.url}/public/account-security-details/questions-validation`, data, { responseType: 'text' });
    }

    patchCountryIDNumber(data: string): Observable<void> {
        return this.httpClient.patch<void>(`${this.url}/auth/account-security-details/patch-country-id-number`, data);
    }

    patchDateOfBirth(data: string): Observable<void> {
        return this.httpClient.patch<void>(`${this.url}/auth/account-security-details/patch-date-of-birth`, data);
    }

    patchGender(data: string): Observable<void> {
        return this.httpClient.patch<void>(`${this.url}/auth/account-security-details/patch-gender`, data);
    }

    patchNationality(data: string): Observable<void> {
        return this.httpClient.patch<void>(`${this.url}/auth/account-security-details/patch-nationality`, data);
    }

    patchPinCode(data: string): Observable<void> {
        return this.httpClient.patch<void>(`${this.url}/auth/account-security-details/patch-pin-code`, data);
    }

}