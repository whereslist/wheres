import {inject, Injectable} from "@angular/core";
import {environment} from "../../../environments/environment";
import {HttpClient} from "@angular/common/http";
import {Observable} from "rxjs";
import {AccountPreferenceDto} from "./model/account-preference.dto";
import {UpdateAccountPreferenceDto} from "./model/update-account-preference.dto";

@Injectable({providedIn: 'root'})
export class AccountPreferenceService {

  private readonly url = environment.BASE_URL;
  private readonly http: HttpClient = inject(HttpClient);

  getPreferences(): Observable<AccountPreferenceDto> {
    return this.http.get<AccountPreferenceDto>(`${this.url}/auth/accounts/me/preferences`);
  }

  updatePreferences(dto: UpdateAccountPreferenceDto): Observable<void> {
    return this.http.put<void>(`${this.url}/auth/accounts/me/preferences`, dto);
  }

}
