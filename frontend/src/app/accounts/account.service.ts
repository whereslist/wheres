import { HttpClient } from "@angular/common/http";
import { Account } from "./account";
import { Observable } from "rxjs";
import { environment } from "src/environments/environment";
import { Injectable } from "@angular/core";
import { Username } from "./username";
import { AccountSecurityDetail } from "./account-security-detail";
import { Password } from "./password";

@Injectable({ providedIn: 'root' })
export class AccountService {
  private url = environment.BASE_URL;

  constructor(private httpClient: HttpClient) { }

  getAccount(): Observable<any> {
    return this.httpClient.get<any>(`${this.url}/auth/accounts/current`);
  }

  isUsernameExists(username: string): Observable<boolean> {
    return this.httpClient.get<boolean>(`${this.url}/public/accounts/${username}`);
  }

  create(record: Account): Observable<Account> {
    return this.httpClient.post<Account>(`${this.url}/public/accounts`, record);
  }

  findSecurityDetailsByUsername(username: Username): Observable<any> {
    return this.httpClient.post(`${this.url}/public/account-security-details`, username, { responseType: 'text' });
  }

  questionsValidation(securityDetail: AccountSecurityDetail): Observable<any> {
    return this.httpClient.post(`${this.url}/public/account-security-details/questions-validation`, securityDetail, { responseType: 'text' });
  }

  changePassword(password: Password): Observable<any> {
    return this.httpClient.post(`${this.url}/public/account-security-details/change-password`, password);
  }

}