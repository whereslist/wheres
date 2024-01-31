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

  isAuthenticated(): Observable<boolean> {
    return this.httpClient.post<boolean>(`${this.url}/public/accounts/check-session`, null);
  }

  login(record: Partial<Login>): Observable<Login> {
    return this.httpClient.post<Login>(`${this.url}/public/accounts/login`, record);
  }
}