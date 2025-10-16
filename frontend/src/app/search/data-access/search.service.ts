import {Injectable} from '@angular/core';
import {Observable} from "rxjs";
import { HttpClient, HttpParams } from "@angular/common/http";
import {environment} from "../../../environments/environment";
import {SearchGeneralResponseDto} from "./model/search-general-response.dto";

@Injectable({
  providedIn: 'root'
})
export class SearchService {
  private url = environment.BASE_URL;

  constructor(private httpClient: HttpClient) {
  }

  autoSuggestionSearch(partialString: string, page: number): Observable<SearchGeneralResponseDto> {

    const params = new HttpParams()
      .set('q', partialString)
      .set('p', page);

    return this.httpClient.get<SearchGeneralResponseDto>(`${this.url}/public/search`, { params });
  }

}
