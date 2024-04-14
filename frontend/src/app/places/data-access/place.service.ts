import { environment } from "src/environments/environment";

import { Injectable } from '@angular/core';
import { HttpClient } from "@angular/common/http";
import { Observable } from "rxjs";
import { Place } from "./place";

@Injectable({
  providedIn: 'root'
})
export class PlaceService {
  private url = environment.BASE_URL;

  constructor(private httpClient: HttpClient) { }

  create(record: Place): Observable<Place> {
    return this.httpClient.post<Place>(`${this.url}/auth/places`, record);
  }

}
