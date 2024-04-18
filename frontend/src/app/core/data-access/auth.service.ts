import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';

import { Observable } from 'rxjs';

import { Router } from '@angular/router';
import { Login } from './model/login';
import { environment } from 'src/environments/environment';
import { Username } from './model/username';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private url = environment.BASE_URL;

  constructor(private router: Router, private httpClient: HttpClient) { }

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

  login(record: Login): Observable<Login> {
    return this.httpClient.post<Login>(`${this.url}/public/authentication/login`, record);
  }

  logout(): Observable<any> {
    return this.httpClient.post(`${this.url}/auth/authentication/logout`, {});
  }

}