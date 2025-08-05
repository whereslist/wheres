import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { environment } from 'src/environments/environment';
import { CityResponse } from './city-response';
import { Observable } from 'rxjs';

@Injectable({ providedIn: 'root' })
export class CityService {
    private url = environment.BASE_URL;

    constructor(private httpClient: HttpClient) { }

    listByState(stateId: number): Observable<CityResponse[]> {
        return this.httpClient.get<CityResponse[]>(`${this.url}/public/cities/by-state/${stateId}`);
    }

}