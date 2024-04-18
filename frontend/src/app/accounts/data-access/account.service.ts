import { HttpClient } from "@angular/common/http";
import { Account } from "./model/account";
import { Observable } from "rxjs";
import { environment } from "src/environments/environment";
import { Injectable } from "@angular/core";
import { AccountBasicInformation } from "./model/account-basic-information";
import { Username } from "src/app/core/data-access/model/username";
import { Password } from "src/app/core/data-access/model/password";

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

  findAccountSecurityDetailsByUsername(username: UserVerificationRequirement): Observable<any> {
    return this.httpClient.post(`${this.url}/public/accounts/find-security-detail`, username, { responseType: 'text' });
  }

  changePassword(password: Password): Observable<any> {
    return this.httpClient.post(`${this.url}/public/accounts/change-password`, password);
  }

  patchUsername(username: Username): Observable<void> {
    return this.httpClient.patch<void>(`${this.url}/auth/accounts/current/patch-username`, username);
  }

  patchPassword(password: Password): Observable<void> {
    return this.httpClient.patch<void>(`${this.url}/auth/accounts/current/patch-password`, password);
  }

  patchBasicInformation(record: AccountBasicInformation): Observable<AccountBasicInformation> {
    return this.httpClient.patch<AccountBasicInformation>(`${this.url}/auth/accounts/current/patch-basic-information`, record);
  }

  delete(): Observable<void> {
    return this.httpClient.delete<void>(`${this.url}/auth/accounts/current`);
  }

}