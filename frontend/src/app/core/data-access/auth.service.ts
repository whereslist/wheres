import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';

import { Observable } from 'rxjs';

import { Router } from '@angular/router';
import { Login } from './login';
import { environment } from 'src/environments/environment';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private url = environment.BASE_URL;

  constructor(private router: Router, private httpClient: HttpClient) { }

  isAuth(): Observable<boolean> {
    return this.httpClient.get<boolean>(`${this.url}/public/authentication/is-auth`);
  }

  isAccountSecurityDetail(): Observable<boolean> {
    return this.httpClient.get<boolean>(`${this.url}/public/authentication/is-account-security-detail`);
  }

  isValidSession(): Observable<boolean> {
    return this.httpClient.post<boolean>(`${this.url}/public/authentication/is-valid-session`, null);
  }

  login(record: Login): Observable<Login> {
    return this.httpClient.post<Login>(`${this.url}/public/authentication/login`, record);
  }

  logout(): Observable<any> {
    return this.httpClient.post(`${this.url}/auth/authentication/logout`, {});
  }

}