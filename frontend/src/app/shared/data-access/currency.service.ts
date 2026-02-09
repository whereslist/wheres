import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from 'src/environments/environment';
import { CurrencyDto } from './currency.model';

@Injectable({
  providedIn: 'root'
})
export class CurrencyService {
  private url = environment.BASE_URL;

  constructor(private httpClient: HttpClient) { }

  getCurrencies(): Observable<CurrencyDto[]> {
    const browserLanguage = navigator.language || 'en-US';
    const headers = new HttpHeaders().set('Accept-Language', browserLanguage);

    return this.httpClient.get<CurrencyDto[]>(`${this.url}/public/currencies`, { headers });
  }
}
