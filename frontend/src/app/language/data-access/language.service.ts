import {HttpClient, HttpParams} from '@angular/common/http';
import {inject, Injectable} from '@angular/core';
import {environment} from 'src/environments/environment';
import {Observable} from "rxjs";
import {LanguageResponse} from "./language-response";

@Injectable({providedIn: 'root'})
export class LanguageService {

  private url = environment.BASE_URL;
  private httpClient: HttpClient = inject(HttpClient);

  listByLanguage(): Observable<LanguageResponse[]> {
    return this.httpClient.get<LanguageResponse[]>(`${this.url}/public/languages`);
  }

  changeLanguage(lang: string) {
    const params = new HttpParams().set('lang', lang);
    return this.httpClient.post(`${this.url}/public/languages/change-language`, null, { params });
  }

}
