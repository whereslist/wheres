import { HttpClient } from "@angular/common/http";
import { Injectable } from "@angular/core";
import { Observable } from "rxjs";
import { environment } from "src/environments/environment";

@Injectable({ providedIn: 'root' })
export class NationalityService {
    private url = environment.BASE_URL;

    constructor(private httpClient: HttpClient) { }

    list(): Observable<any> {
        return this.httpClient.get<any>(`${this.url}/public/nationalities`);
    }
}