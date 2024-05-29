import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { environment } from 'src/environments/environment';
import { StateResponse } from './state-response';
import { Observable } from 'rxjs';

@Injectable({ providedIn: 'root' })
export class StateService {
    private url = environment.BASE_URL;

    constructor(private httpClient: HttpClient) { }

    listByCountry(countryId: number): Observable<StateResponse[]> {
        return this.httpClient.get<StateResponse[]>(`${this.url}/public/states/by-country/${countryId}`);
    }

}