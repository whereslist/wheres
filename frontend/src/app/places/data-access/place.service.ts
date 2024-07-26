import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { environment } from 'src/environments/environment';
import { PlaceRequest } from './place-request';
import { Observable } from 'rxjs';

@Injectable({ providedIn: 'root' })
export class PlaceService {
    private url = environment.BASE_URL;

    constructor(private httpClient: HttpClient) { }

    getPlacesByPlaceOwner(): Observable<any>{
        return this.httpClient.get<any>(`${this.url}/auth/places/current`)
    }

    findByAliasName(aliasName: string): Observable<any> {
        return this.httpClient.get<any>(`${this.url}/public/places/by-alias/${aliasName}`);
    }

    create(record: PlaceRequest): Observable<PlaceRequest> {
        return this.httpClient.post<PlaceRequest>(`${this.url}/auth/places`, record);
    }

}