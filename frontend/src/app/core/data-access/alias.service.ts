import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';

import { Observable } from 'rxjs';

import { Router } from '@angular/router';
import { environment } from 'src/environments/environment';

@Injectable({ providedIn: 'root' })
export class AliasService {
    private url = environment.BASE_URL;

    constructor(private router: Router, private httpClient: HttpClient) { }

    isAliasNameExists(aliasName: string): Observable<boolean> {
        return this.httpClient.get<boolean>(`${this.url}/public/aliases/${aliasName}`);
    }

    getAliasType(aliasName: string): Observable<string> {
        return this.httpClient.get(`${this.url}/public/aliases/${aliasName}/type`, { responseType: 'text' });
    }

}