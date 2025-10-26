import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { environment } from 'src/environments/environment';
import { RegionResponseDto } from './model/region-response.dto';
import { Observable } from 'rxjs';

@Injectable({ providedIn: 'root' })
export class RegionService {
    private url = environment.BASE_URL;

    constructor(private httpClient: HttpClient) { }

    listByCountry(countryCode: string): Observable<RegionResponseDto[]> {
        return this.httpClient.get<RegionResponseDto[]>(`${this.url}/public/regions/by-country/${countryCode}`);
    }

}
