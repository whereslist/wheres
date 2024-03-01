import { HttpClient } from "@angular/common/http";
import { Observable } from "rxjs";
import { environment } from "src/environments/environment";
import { Injectable } from "@angular/core";
import { AccountSecurityDetail } from "./account-security-detail";
import { Password } from "./password";

@Injectable({ providedIn: 'root' })
export class AccountSecurityDetailService {
    private url = environment.BASE_URL;

    constructor(private httpClient: HttpClient) { }

    findSecurityDetailsByUsername(username: UserVerificationRequirement): Observable<any> {
        return this.httpClient.post(`${this.url}/public/account-security-details`, username, { responseType: 'text' });
    }

    questionsValidation(securityDetail: AccountSecurityDetail): Observable<any> {
        return this.httpClient.post(`${this.url}/public/account-security-details/questions-validation`, securityDetail, { responseType: 'text' });
    }

    changePassword(password: Password): Observable<any> {
        return this.httpClient.post(`${this.url}/public/account-security-details/change-password`, password);
    }

}