import {HttpClient} from "@angular/common/http";
import {AccountRequest} from "./model/account-request";
import {Observable} from "rxjs";
import {environment} from "src/environments/environment";
import {inject, Injectable} from "@angular/core";
import {AccountBasicInformation} from "./model/account-basic-information";
import {UsernameRequest} from "../../core/data-access/model/username-request";
import {PasswordRequest} from "../../core/data-access/model/password-request";
import {UserAccountResponse} from "./model/user-account-response";

@Injectable({providedIn: 'root'})
export class AccountService {

  private readonly url = environment.BASE_URL;
  private readonly httpClient: HttpClient = inject(HttpClient);

  getAccountDetails(): Observable<any> {
    return this.httpClient.get<any>(`${this.url}/auth/accounts/current`);
  }

  getUserAccount(): Observable<UserAccountResponse> {
    return this.httpClient.get<UserAccountResponse>(`${this.url}/auth/accounts/current-user`);
  }

  isUsernameExists(username: string): Observable<boolean> {
    return this.httpClient.get<boolean>(`${this.url}/public/accounts/${username}`);
  }

  create(record: AccountRequest): Observable<AccountRequest> {
    return this.httpClient.post<AccountRequest>(`${this.url}/public/accounts`, record);
  }

  findAccountSecurityDetailsByUsername(username: string): Observable<any> {
    return this.httpClient.post<{
      redirectUrl: string
    }>(`${this.url}/public/accounts/find-security-detail`, {username});
  }

  changePassword(record: PasswordRequest): Observable<any> {
    return this.httpClient.post(`${this.url}/public/accounts/change-password`, record);
  }

  patchUsername(record: UsernameRequest): Observable<void> {
    return this.httpClient.patch<void>(`${this.url}/auth/accounts/current/patch-username`, {username: record});
  }

  patchPassword(record: PasswordRequest): Observable<void> {
    return this.httpClient.patch<void>(`${this.url}/auth/accounts/current/patch-password`, {password: record});
  }

  patchBasicInformation(record: AccountBasicInformation): Observable<AccountBasicInformation> {
    return this.httpClient.patch<AccountBasicInformation>(`${this.url}/auth/accounts/current/patch-basic-information`, record);
  }

  delete(): Observable<void> {
    return this.httpClient.delete<void>(`${this.url}/auth/accounts/current`);
  }

}
