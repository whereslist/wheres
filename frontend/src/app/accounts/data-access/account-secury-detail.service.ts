import { HttpClient } from "@angular/common/http";
import {inject, Injectable} from "@angular/core";
import { Observable } from "rxjs";
import { AccountSecurityDetail } from "src/app/accounts/data-access/model/account-security-detail";
import { environment } from "src/environments/environment";

@Injectable({ providedIn: 'root' })
export class AccountSecurityDetailService {

    private readonly url = environment.BASE_URL;
    private readonly httpClient: HttpClient = inject(HttpClient);

    questionsValidation(record: AccountSecurityDetail): Observable<any> {
        return this.httpClient.post(`${this.url}/public/account-security-details/questions-validation`, record, { responseType: 'text' });
    }

    patchCountryIDNumber(record: string): Observable<void> {
        return this.httpClient.patch<void>(`${this.url}/auth/account-security-details/patch-country-id-number`, record);
    }

    patchDateOfBirth(record: string): Observable<void> {
        return this.httpClient.patch<void>(`${this.url}/auth/account-security-details/patch-date-of-birth`, record);
    }

    patchGender(record: string): Observable<void> {
        return this.httpClient.patch<void>(`${this.url}/auth/account-security-details/patch-gender`, record);
    }

    patchNationality(record: string): Observable<void> {
        return this.httpClient.patch<void>(`${this.url}/auth/account-security-details/patch-nationality`, record);
    }

    patchPinCode(record: string): Observable<void> {
        return this.httpClient.patch<void>(`${this.url}/auth/account-security-details/patch-pin-code`, record);
    }

}
