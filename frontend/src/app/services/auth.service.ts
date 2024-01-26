import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Login } from '../models/login';
import { Observable, first, tap } from 'rxjs';
import { environment } from '../environments/environment';
import { Router } from '@angular/router';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private url = environment.BASE_URL;

  constructor(private router: Router, private httpClient: HttpClient) { }

  isAuthenticated(): Observable<boolean> {
    return this.httpClient.post<boolean>(`${this.url}/public/accounts/check-session`, null, { withCredentials: true });
  }

  login(record: Partial<Login>): Observable<Login> {
    return this.httpClient.post<Login>(`${this.url}/public/accounts/login`, record, { withCredentials: true });
  }
}