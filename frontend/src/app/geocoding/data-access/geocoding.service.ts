import {Injectable} from "@angular/core";
import {environment} from "../../../environments/environment";
import {HttpClient} from "@angular/common/http";
import {Observable} from "rxjs";
import {GeocodingSuggestionDto} from "./model/geocoding-suggestion.dto";

@Injectable({providedIn: 'root'})
export class GeocodingService {
  private url = environment.BASE_URL;

  constructor(private httpClient: HttpClient) {
  }

  forwardGeocoding(q: string, countryCode?: string, regionCode?: string, language?: string, types?: string): Observable<GeocodingSuggestionDto[]> {
    const params: any = {q};
    if (countryCode) params.countryCode = countryCode;
    if (regionCode) params.regionCode = regionCode;
    if (language) params.language = language;
    if (types) params.types = types;
    return this.httpClient.get<GeocodingSuggestionDto[]>(`${this.url}/public/geocoding/forward`, {params});
  }

  reverseGeocoding(longitude: number, latitude: number, country?: string, language?: string, types?: string): Observable<GeocodingSuggestionDto[]> {
    const params: any = {longitude, latitude};
    if (country) params.country = country;
    if (language) params.language = language;
    if (types) params.types = types;
    return this.httpClient.get<GeocodingSuggestionDto[]>(`${this.url}/public/geocoding/reverse`, {params});
  }

}
