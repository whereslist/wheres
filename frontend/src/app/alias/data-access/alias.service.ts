import {HttpClient} from '@angular/common/http';
import {inject, Injectable} from '@angular/core';

import {Observable} from 'rxjs';
import {environment} from '../../../environments/environment';
import {AliasDto} from "./model/alias.dto";

@Injectable({providedIn: 'root'})
export class AliasService {

  private url = environment.BASE_URL;
  private http: HttpClient = inject(HttpClient);

  findAliasByName(aliasName: string): Observable<AliasDto> {
    return this.http.get<AliasDto>(`${this.url}/public/aliases/${aliasName}`);
  }

  checkAvailability(name: string): Observable<{ available: boolean }> {
    return this.http.get<{ available: boolean }>(`${this.url}/public/aliases/check-availability`, {
      params: {name}
    });
  }

}
