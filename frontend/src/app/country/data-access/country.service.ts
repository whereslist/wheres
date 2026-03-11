import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { environment } from 'src/environments/environment';
import { CountryResponseDto } from './model/country-response.dto';
import { Observable, map } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class CountryService {
  private url = environment.BASE_URL;
  private readonly devLocationCountryCodes = new Set(['BRA', 'USA']);

  constructor(private httpClient: HttpClient) { }

  list(): Observable<CountryResponseDto[]> {
    return this.httpClient.get<CountryResponseDto[]>(`${this.url}/public/countries`);
  }

  listSupportedForLocation(): Observable<CountryResponseDto[]> {
    return this.list().pipe(
      map(countries => {
        if (environment.production) {
          return countries;
        }
        return countries.filter(country => this.devLocationCountryCodes.has(country.countryCode));
      })
    );
  }

}
