import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { environment } from 'src/environments/environment';
import { CountryResponse } from './country-response';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class CountryService {
  private url = environment.BASE_URL;

  constructor(private httpClient: HttpClient) { }

  list(): Observable<CountryResponse[]> {
    return this.httpClient.get<CountryResponse[]>(`${this.url}/public/countries`);
  }

}
