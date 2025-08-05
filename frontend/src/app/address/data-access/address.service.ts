import { Injectable } from '@angular/core';
import { AddressRequest } from './model/address-request';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from 'src/environments/environment';

@Injectable({ providedIn: 'root' })
export class AddressService {
    private url = environment.BASE_URL;

    constructor(private httpClient: HttpClient) { }

    create(record: AddressRequest): Observable<AddressRequest> {
        return this.httpClient.post<AddressRequest>(`${this.url}/auth/addresses`, record);
    }

}