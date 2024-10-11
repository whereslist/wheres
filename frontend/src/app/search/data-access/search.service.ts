import {Injectable} from '@angular/core';
import {Observable} from "rxjs";
import { HttpClient, HttpParams } from "@angular/common/http";
import {environment} from "../../../environments/environment";
import {SearchResponse} from "./model/search-response";

@Injectable({
  providedIn: 'root'
})
export class SearchService {
  private url = environment.BASE_URL;

  constructor(private httpClient: HttpClient) {
  }

  autoSuggestionSearch(partialString: string, page: number): Observable<SearchResponse> {

    const params = new HttpParams()
      .set('q', partialString)
      .set('p', page);

    return this.httpClient.get<SearchResponse>(`${this.url}/public/search`, { params });
  }

}
