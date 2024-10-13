import {HttpClient} from '@angular/common/http';
import {inject, Injectable} from '@angular/core';

import {Observable} from 'rxjs';
import {environment} from 'src/environments/environment';
import {LoginRequest} from "./model/login-request";

@Injectable({ providedIn: 'root' })
export class AuthService {

  private readonly url = environment.BASE_URL;
  private readonly httpClient: HttpClient = inject(HttpClient);

  getUsername(): Observable<string> {
    return this.httpClient.get<string>(`${this.url}/auth/authentication/current-username`);
  }

  isAuth(): Observable<boolean> {
    return this.httpClient.get<boolean>(`${this.url}/public/authentication/is-auth`);
  }

  isAccountSecurityDetail(): Observable<boolean> {
    return this.httpClient.get<boolean>(`${this.url}/public/authentication/is-account-security-detail`);
  }

  isValidSession(): Observable<boolean> {
    return this.httpClient.get<boolean>(`${this.url}/public/authentication/is-valid-session`);
  }

  login(record: LoginRequest): Observable<LoginRequest> {
    return this.httpClient.post<LoginRequest>(`${this.url}/public/authentication/login`, record);
  }

  logout(): Observable<any> {
    return this.httpClient.post(`${this.url}/auth/authentication/logout`, {});
  }

}
