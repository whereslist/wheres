import {HttpClient} from "@angular/common/http";
import {NewAccountDto} from "./model/new-account.dto";
import {Observable} from "rxjs";
import {environment} from "src/environments/environment";
import {inject, Injectable} from "@angular/core";
import {UpdateAccountDetailsDto} from "./model/update-account-details.dto";
import {NewUsernameDto} from "./model/new-username.dto";
import {NewPasswordDto} from "./model/new-password.dto";
import {AccountDto} from "./model/account.dto";

@Injectable({providedIn: 'root'})
export class AccountService {

  private readonly url = environment.BASE_URL;
  private readonly http: HttpClient = inject(HttpClient);

  create(dto: NewAccountDto): Observable<NewAccountDto> {
    return this.http.post<NewAccountDto>(`${this.url}/public/accounts`, dto);
  }

  getAccount(): Observable<AccountDto> {
    return this.http.get<AccountDto>(`${this.url}/auth/accounts/me`);
  }

  patchAccountDetails(dto: UpdateAccountDetailsDto): Observable<UpdateAccountDetailsDto> {
    return this.http.patch<UpdateAccountDetailsDto>(`${this.url}/auth/accounts/me/details`, dto);
  }

  patchUsername(dto: NewUsernameDto): Observable<void> {
    return this.http.patch<void>(`${this.url}/auth/accounts/me/username`, dto);
  }

  patchPassword(dto: NewPasswordDto): Observable<void> {
    return this.http.patch<void>(`${this.url}/auth/accounts/me/password`, dto);
  }

  deleteAccount(): Observable<void> {
    return this.http.delete<void>(`${this.url}/auth/accounts/me`);
  }

}
