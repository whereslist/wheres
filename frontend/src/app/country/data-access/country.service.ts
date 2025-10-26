import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { environment } from 'src/environments/environment';
import { CountryResponseDto } from './model/country-response.dto';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class CountryService {
  private url = environment.BASE_URL;

  constructor(private httpClient: HttpClient) { }

  list(): Observable<CountryResponseDto[]> {
    return this.httpClient.get<CountryResponseDto[]>(`${this.url}/public/countries`);
  }

}
