import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from 'src/environments/environment';
import { DistrictResponse } from './district-response';

@Injectable({ providedIn: 'root' })
export class DistrictService {
    private url = environment.BASE_URL;

    constructor(private httpClient: HttpClient) { }

    listByCity(cityId: number): Observable<DistrictResponse[]> {
        return this.httpClient.get<DistrictResponse[]>(`${this.url}/public/districts/by-city/${cityId}`);
    }

}