import {HttpClient} from "@angular/common/http";
import {inject, Injectable} from "@angular/core";
import {Observable} from "rxjs";
import {environment} from "../../../environments/environment";
import {UpdateAccountSecurityDetailsDto} from "./model/update-account-security-details.dto";

@Injectable({providedIn: 'root'})
export class AccountSecurityDetailService {

  private readonly url = environment.BASE_URL;
  private readonly http: HttpClient = inject(HttpClient);

  patchAccountSecurityDetails(dto: UpdateAccountSecurityDetailsDto): Observable<void> {
    return this.http.patch<void>(`${this.url}/auth/accounts/me/securities`, dto);
  }

}
