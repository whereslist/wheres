import {Injectable} from "@angular/core";
import {environment} from "../../../environments/environment";
import {HttpClient} from "@angular/common/http";
import {Observable} from "rxjs";
import {CategorySectionResponse} from "../model/category-section-response";

@Injectable({providedIn: 'root'})
export class CategorySectionService {
  private url = environment.BASE_URL;

  constructor(private httpClient: HttpClient) {
  }

  list(): Observable<CategorySectionResponse[]> {
    return this.httpClient.get<any>(`${this.url}/public/category-sections`);
  }

}
