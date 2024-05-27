import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { environment } from 'src/environments/environment';
import { PlaceRequest } from './place-request';
import { Observable } from 'rxjs';

@Injectable({ providedIn: 'root' })
export class PlaceService {
    private url = environment.BASE_URL;

    constructor(private httpClient: HttpClient) { }

    create(record: PlaceRequest): Observable<PlaceRequest> {
        return this.httpClient.post<PlaceRequest>(`${this.url}/auth/places`, record);
    }

}