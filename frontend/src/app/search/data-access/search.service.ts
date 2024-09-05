import {Injectable} from '@angular/core';
import {Observable, of} from "rxjs";
import {HttpClient, HttpParams} from "@angular/common/http";
import {environment} from "../../../environments/environment";
import {DocumentResponse} from "./model/document-response";

@Injectable({
  providedIn: 'root'
})
export class SearchService {
  private url = environment.BASE_URL;

  constructor(private httpClient: HttpClient) {
  }

  searchWithAutoSuggestion(partialString: string): Observable<DocumentResponse[]> {

    const params = new HttpParams()
      .set('query', partialString)
      .set('page', '1');

    return this.httpClient.get<DocumentResponse[]>(`${this.url}/public/search`, { params });
  }


}
