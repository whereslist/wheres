import { HttpClient } from "@angular/common/http";
import { Account } from "./account";
import { Observable } from "rxjs";
import { environment } from "src/environments/environment";
import { Injectable } from "@angular/core";
import { AccountBasicInformation } from "./account-basic-information";
import { Username } from "src/app/core/data-access/username";
import { Password } from "src/app/core/data-access/password";
import { AccountSecurityDetail } from "src/app/core/data-access/account-security-detail";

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

  patchBasicInformation(record: AccountBasicInformation): Observable<AccountBasicInformation> {
    return this.httpClient.patch<AccountBasicInformation>(`${this.url}/auth/accounts/current/patch-basic-information`, record);
  }

  patchUsername(username: Username): Observable<void> {
    return this.httpClient.patch<void>(`${this.url}/auth/accounts/current/patch-username`, username);
  }

  patchPassword(password: Password): Observable<void> {
    return this.httpClient.patch<void>(`${this.url}/auth/accounts/current/patch-password`, password);
  }


}