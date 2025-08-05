import {HttpClient, HttpParams} from '@angular/common/http';
import {inject, Injectable} from '@angular/core';
import {environment} from 'src/environments/environment';
import {Observable} from "rxjs";
import {LanguageDto} from "./model/language.dto";
import {UpdateLanguageRequestDto} from "./model/update-language-request.dto";

@Injectable({providedIn: 'root'})
export class LanguageService {

  private url = environment.BASE_URL;
  private http: HttpClient = inject(HttpClient);

  listByLanguage(): Observable<LanguageDto[]> {
    return this.http.get<LanguageDto[]>(`${this.url}/public/languages`);
  }

  selectLanguage(languageCode: string): Observable<void> {
    const payload: UpdateLanguageRequestDto = {languageCode};
    return this.http.put<void>(`${this.url}/public/languages/select`, payload);
  }


}
