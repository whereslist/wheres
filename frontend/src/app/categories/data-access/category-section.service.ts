import {Injectable} from "@angular/core";
import {environment} from "../../../environments/environment";
import {HttpClient} from "@angular/common/http";
import {Observable} from "rxjs";
import {CategoryDivisionResponse} from "../model/category-division-response";

@Injectable({providedIn: 'root'})
export class CategoryDivisionService {
  private url = environment.BASE_URL;

  constructor(private httpClient: HttpClient) { }

  list(): Observable<CategoryDivisionResponse[]>{
    return this.httpClient.get<any>(`${this.url}/public/category-divisions`);
  }

}
