import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { environment } from 'src/environments/environment';
import { PlaceRequest } from './place-request';
import { Observable } from 'rxjs';
import { PlaceResponse } from './place-response';
import { CategoryResponse } from 'src/app/core/data-access/model/category-response';

@Injectable({ providedIn: 'root' })
export class PlaceService {
    private url = environment.BASE_URL;

    constructor(private httpClient: HttpClient) { }

    getPlacesByPlaceOwner(): Observable<any> {
        return this.httpClient.get<any>(`${this.url}/auth/places/current`)
    }

    getCategoryByPlaceId(placeId: string): Observable<CategoryResponse> {
        return this.httpClient.get<CategoryResponse>(`${this.url}/auth/places/${placeId}/category`);
    }

    findByAliasName(aliasName: string): Observable<any> {
        return this.httpClient.get<any>(`${this.url}/public/places/by-alias/${aliasName}`);
    }

    findById(placeId: string): Observable<PlaceResponse> {
        return this.httpClient.get<PlaceResponse>(`${this.url}/public/places/${placeId}`);
    }

    create(record: PlaceRequest): Observable<PlaceRequest> {
        return this.httpClient.post<PlaceRequest>(`${this.url}/auth/places`, record);
    }

}
