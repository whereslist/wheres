import {Injectable} from '@angular/core';
import {AddressRequest} from './model/address-request';
import {HttpClient} from '@angular/common/http';
import {Observable} from 'rxjs';
import {environment} from 'src/environments/environment';
import {GeocodingSuggestionDto} from "./model/geocoding-suggestion.dto";

@Injectable({providedIn: 'root'})
export class AddressService {
  private url = environment.BASE_URL;

  constructor(private httpClient: HttpClient) {
  }

  create(record: AddressRequest): Observable<AddressRequest> {
    return this.httpClient.post<AddressRequest>(`${this.url}/auth/addresses`, record);
  }

  search(q: string, country?: string, language?: string, types?: string): Observable<GeocodingSuggestionDto[]> {
    const params: any = {q};
    if (country) params.country = country;
    if (language) params.language = language;
    if (types) params.types = types;
    return this.httpClient.get<GeocodingSuggestionDto[]>(`${this.url}/public/geocoding/search`, {params});
  }

}
