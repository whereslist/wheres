import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { environment } from 'src/environments/environment';
import { AddressLineRequest } from './model/address-line-request';
import { Observable } from 'rxjs';
import { PostalCodeRequest } from './model/posta-codel-request';

@Injectable({ providedIn: 'root' })
export class AddressLineService {
    private url = environment.BASE_URL;

    constructor(private httpClient: HttpClient) { }

    findByPostalCodeAndCountryId(record: PostalCodeRequest): Observable<AddressLineRequest> {
        return this.httpClient.post<AddressLineRequest>(`${this.url}/public/address-lines/by-postal-code-and-country`, record);
    }

}